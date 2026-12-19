package com.volt.music.data.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import com.volt.music.data.local.dao.MusicFolderDao
import com.volt.music.data.local.dao.SongDao
import com.volt.music.data.local.entity.MusicFolderEntity
import com.volt.music.data.local.entity.SongEntity
import com.volt.music.domain.model.ScanState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao,
    private val musicFolderDao: MusicFolderDao
) {
    private val _scanState = MutableStateFlow(ScanState())
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    private val artworkDir: File by lazy {
        File(context.filesDir, "artwork").apply { mkdirs() }
    }

    private data class DiscoveredAudioFile(
        val uri: Uri,
        val displayName: String,
        val mimeType: String,
        val sizeBytes: Long,
        val lastModifiedMs: Long,
        val folderPath: String
    )

    suspend fun scanFolder(treeUri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        if (_scanState.value.isScanning) {
            return@withContext Result.failure(IllegalStateException("Scan already in progress"))
        }

        val displayName = resolveFolderDisplayPath(treeUri)
        _scanState.value = ScanState(isScanning = true, currentFile = "Preparing scan...")

        try {
            val rootDoc = DocumentFile.fromTreeUri(context, treeUri)
            if (rootDoc == null || !rootDoc.exists() || !rootDoc.canRead()) {
                val msg = "Selected folder is inaccessible. Please re-select the music folder."
                _scanState.value = ScanState(isScanning = false, errorMessage = msg)
                return@withContext Result.failure(IllegalStateException(msg))
            }

            val existingFolder = musicFolderDao.getSelectedFolderOnce()
            if (existingFolder != null && existingFolder.treeUri != treeUri.toString()) {
                // Switching folders: clear old folder songs so library mirrors the newly selected folder.
                songDao.deleteAll()
            }

            musicFolderDao.upsertFolder(
                MusicFolderEntity(
                    treeUri = treeUri.toString(),
                    displayName = displayName,
                    lastScannedAtMs = existingFolder?.lastScannedAtMs,
                    trackCount = existingFolder?.trackCount ?: 0
                )
            )

            val existingByUri = songDao.getAllSongsOnce().associateBy { it.uri }
            val discovered = mutableListOf<DiscoveredAudioFile>()

            val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
            val rootLabel = rootDoc.name ?: "Music"
            traverseDirectory(
                treeUri = treeUri,
                parentDocId = rootDocId,
                currentFolderPath = rootLabel,
                visitedDocIds = HashSet(),
                output = discovered
            )

            val discoveredUris = HashSet<String>(discovered.size)
            val toInsert = mutableListOf<SongEntity>()
            val nowMs = System.currentTimeMillis()
            var scannedCount = 0
            var addedCount = 0

            for (file in discovered) {
                val uriStr = file.uri.toString()
                discoveredUris.add(uriStr)
                scannedCount++

                val existing = existingByUri[uriStr]
                val artworkStillValid = existing?.artworkPath?.let { File(it).exists() } ?: true
                if (existing != null &&
                    existing.lastModifiedMs == file.lastModifiedMs &&
                    existing.sizeBytes == file.sizeBytes &&
                    artworkStillValid
                ) {
                    if (scannedCount % 20 == 0 || scannedCount == discovered.size) {
                        _scanState.value = ScanState(
                            isScanning = true,
                            scannedCount = scannedCount,
                            addedCount = addedCount,
                            currentFile = file.displayName
                        )
                    }
                    continue
                }

                _scanState.value = ScanState(
                    isScanning = true,
                    scannedCount = scannedCount,
                    addedCount = addedCount,
                    currentFile = file.displayName
                )

                val extracted = extractMetadata(file, nowMs, existing)
                if (extracted != null) {
                    if (existing != null) {
                        songDao.updateSong(extracted)
                    } else {
                        toInsert.add(extracted)
                        addedCount++
                    }
                }

                if (toInsert.size >= 40) {
                    songDao.insertSongs(toInsert)
                    toInsert.clear()
                }
            }

            if (toInsert.isNotEmpty()) {
                songDao.insertSongs(toInsert)
                toInsert.clear()
            }

            val removedUris = existingByUri.keys.filter { it !in discoveredUris }
            if (removedUris.isNotEmpty()) {
                removedUris.chunked(200).forEach { chunk ->
                    songDao.deleteByUris(chunk)
                }
            }

            val totalCount = songDao.getSongCount()
            musicFolderDao.updateScanInfo(
                treeUri = treeUri.toString(),
                timestampMs = System.currentTimeMillis(),
                trackCount = totalCount
            )

            _scanState.value = ScanState(
                isScanning = false,
                scannedCount = scannedCount,
                addedCount = addedCount,
                currentFile = ""
            )
            Result.success(totalCount)
        } catch (e: SecurityException) {
            val msg = "Folder permission was revoked. Please select the music folder again."
            _scanState.value = ScanState(isScanning = false, errorMessage = msg)
            Result.failure(e)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Failed to scan music folder."
            _scanState.value = ScanState(isScanning = false, errorMessage = msg)
            Result.failure(e)
        }
    }

    fun clearError() {
        if (_scanState.value.errorMessage != null) {
            _scanState.value = _scanState.value.copy(errorMessage = null)
        }
    }

    fun clearArtworkCache() {
        artworkDir.listFiles()?.forEach { it.delete() }
    }

    private fun traverseDirectory(
        treeUri: Uri,
        parentDocId: String,
        currentFolderPath: String,
        visitedDocIds: MutableSet<String>,
        output: MutableList<DiscoveredAudioFile>
    ) {
        if (!visitedDocIds.add(parentDocId)) return

        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )

        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

            val subDirs = mutableListOf<Pair<String, String>>()

            while (cursor.moveToNext()) {
                val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""
                val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
                val lastMod = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L

                if (name.startsWith(".")) continue

                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    subDirs.add(docId to name)
                } else if (isSupportedAudio(name, mime) && size > 0L) {
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    output.add(
                        DiscoveredAudioFile(
                            uri = docUri,
                            displayName = name,
                            mimeType = mime,
                            sizeBytes = size,
                            lastModifiedMs = lastMod,
                            folderPath = currentFolderPath
                        )
                    )
                }
            }

            for ((subId, subName) in subDirs) {
                traverseDirectory(
                    treeUri = treeUri,
                    parentDocId = subId,
                    currentFolderPath = "$currentFolderPath / $subName",
                    visitedDocIds = visitedDocIds,
                    output = output
                )
            }
        }
    }

    private fun extractMetadata(
        file: DiscoveredAudioFile,
        nowMs: Long,
        existing: SongEntity?
    ): SongEntity? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, file.uri)

            val rawDuration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = rawDuration?.toLongOrNull() ?: 0L
            if (durationMs <= 0L) {
                return null
            }

            val fallbackTitle = file.displayName.substringBeforeLast('.').ifBlank { file.displayName }
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: fallbackTitle

            val rawAlbumArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: rawAlbumArtist
                ?: "Unknown Artist"

            val folderFallbackAlbum = file.folderPath.substringAfterLast(" / ").trim()
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: folderFallbackAlbum.takeIf { it.isNotEmpty() }
                ?: "Unknown Album"

            val albumArtist = rawAlbumArtist ?: artist

            val trackNumber = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
                ?.substringBefore('/')
                ?.trim()
                ?.toIntOrNull()
                ?: 0

            val bitrateKbps = (retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                ?.toIntOrNull() ?: 0) / 1000

            val sampleRateHz = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)
                    ?.toIntOrNull() ?: 0
            } else {
                0
            }

            val artworkPath = retriever.embeddedPicture?.let { bytes ->
                saveArtworkCached(bytes)
            } ?: existing?.artworkPath

            val formatLabel = resolveFormatLabel(file.displayName, file.mimeType)

            SongEntity(
                id = existing?.id ?: 0L,
                uri = file.uri.toString(),
                title = title,
                artist = artist,
                album = album,
                albumArtist = albumArtist,
                durationMs = durationMs,
                artworkPath = artworkPath,
                folderPath = file.folderPath,
                fileName = file.displayName,
                mimeType = file.mimeType.ifBlank { "audio/*" },
                formatLabel = formatLabel,
                bitrateKbps = bitrateKbps,
                sampleRateHz = sampleRateHz,
                sizeBytes = file.sizeBytes,
                dateAddedMs = existing?.dateAddedMs ?: nowMs,
                lastModifiedMs = file.lastModifiedMs,
                trackNumber = trackNumber,
                isLiked = existing?.isLiked ?: false
            )
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun saveArtworkCached(bytes: ByteArray): String? {
        return try {
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            val hash = digest.take(12).joinToString("") { "%02x".format(it) }
            val outFile = File(artworkDir, "$hash.jpg")
            if (outFile.exists() && outFile.length() > 0L) {
                return outFile.absolutePath
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (maxDim > 720) {
                var s = 1
                while (maxDim / (s * 2) >= 512) s *= 2
                s
            } else {
                1
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            bitmap.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private val SUPPORTED_EXTENSIONS = setOf(
            "mp3", "flac", "wav", "aac", "m4a", "ogg", "opus", "alac"
        )

        private val SUPPORTED_MIMES = setOf(
            "audio/mpeg",
            "audio/mp3",
            "audio/flac",
            "audio/x-flac",
            "audio/wav",
            "audio/x-wav",
            "audio/vnd.wave",
            "audio/aac",
            "audio/aac-adts",
            "audio/mp4",
            "audio/x-m4a",
            "audio/ogg",
            "application/ogg",
            "audio/opus",
            "audio/vorbis"
        )

        fun isSupportedAudio(fileName: String, mimeType: String): Boolean {
            val ext = fileName.substringAfterLast('.', "").lowercase()
            if (ext in SUPPORTED_EXTENSIONS) return true
            val normalizedMime = mimeType.lowercase().substringBefore(';').trim()
            return normalizedMime in SUPPORTED_MIMES ||
                (normalizedMime.startsWith("audio/") && !normalizedMime.contains("mpegurl"))
        }

        fun resolveFormatLabel(fileName: String, mimeType: String): String {
            val ext = fileName.substringAfterLast('.', "").uppercase()
            if (ext in setOf("MP3", "FLAC", "WAV", "AAC", "M4A", "OGG", "OPUS", "ALAC")) {
                return ext
            }
            return when {
                mimeType.contains("flac", ignoreCase = true) -> "FLAC"
                mimeType.contains("wav", ignoreCase = true) -> "WAV"
                mimeType.contains("aac", ignoreCase = true) || mimeType.contains("mp4", ignoreCase = true) -> "AAC"
                mimeType.contains("ogg", ignoreCase = true) -> "OGG"
                mimeType.contains("opus", ignoreCase = true) -> "OPUS"
                else -> "MP3"
            }
        }

        fun resolveFolderDisplayPath(treeUri: Uri): String {
            val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            if (!docId.isNullOrBlank()) {
                return when {
                    docId.startsWith("primary:") -> "/storage/emulated/0/" + docId.removePrefix("primary:")
                    docId.contains(':') -> "/storage/" + docId.replace(':', '/')
                    else -> docId
                }
            }
            return treeUri.lastPathSegment ?: "Selected folder"
        }
    }
}
