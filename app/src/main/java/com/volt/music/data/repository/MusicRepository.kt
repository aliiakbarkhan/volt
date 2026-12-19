package com.volt.music.data.repository

import android.net.Uri
import com.volt.music.data.local.dao.MusicFolderDao
import com.volt.music.data.local.dao.PlaylistDao
import com.volt.music.data.local.dao.RecentPlayDao
import com.volt.music.data.local.dao.SongDao
import com.volt.music.data.local.entity.PlaylistEntity
import com.volt.music.data.local.entity.PlaylistSongCrossRef
import com.volt.music.data.local.entity.RecentPlayEntity
import com.volt.music.data.scanner.MusicScanner
import com.volt.music.domain.model.Album
import com.volt.music.domain.model.Artist
import com.volt.music.domain.model.LibraryStats
import com.volt.music.domain.model.MusicFolder
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.ScanState
import com.volt.music.domain.model.Song
import com.volt.music.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class RecentItem(
    val itemType: String,
    val itemKey: String,
    val title: String,
    val subtitle: String,
    val artworkPath: String?,
    val playedAtMs: Long
)

@Singleton
class MusicRepository @Inject constructor(
    private val songDao: SongDao,
    private val playlistDao: PlaylistDao,
    private val recentPlayDao: RecentPlayDao,
    private val musicFolderDao: MusicFolderDao,
    private val scanner: MusicScanner
) {
    val scanState: StateFlow<ScanState> = scanner.scanState

    fun observeAllSongs(sortOrder: SortOrder = SortOrder.RECENTLY_ADDED): Flow<List<Song>> =
        songDao.observeAllSongs().map { entities ->
            val songs = entities.map { it.toDomain() }
            when (sortOrder) {
                SortOrder.RECENTLY_ADDED -> songs.sortedByDescending { it.dateAddedMs }
                SortOrder.NAME -> songs.sortedBy { it.title.lowercase() }
                SortOrder.ARTIST -> songs.sortedWith(compareBy({ it.artist.lowercase() }, { it.title.lowercase() }))
                SortOrder.ALBUM -> songs.sortedWith(compareBy({ it.album.lowercase() }, { it.trackNumber }, { it.title.lowercase() }))
                SortOrder.DURATION -> songs.sortedByDescending { it.durationMs }
            }
        }

    fun observeLikedSongs(): Flow<List<Song>> =
        songDao.observeLikedSongs().map { list -> list.map { it.toDomain() } }

    fun observeRecentlyAdded(limit: Int = 20): Flow<List<Song>> =
        songDao.observeRecentlyAdded(limit).map { list -> list.map { it.toDomain() } }

    fun observeRecentSongs(limit: Int = 15): Flow<List<Song>> =
        recentPlayDao.observeRecentSongs(limit).map { list -> list.map { it.toDomain() } }

    fun observeRecentItems(limit: Int = 16): Flow<List<RecentItem>> =
        recentPlayDao.observeRecentItems(limit).map { list ->
            list.map {
                RecentItem(
                    itemType = it.itemType,
                    itemKey = it.itemKey,
                    title = it.title,
                    subtitle = it.subtitle,
                    artworkPath = it.artworkPath,
                    playedAtMs = it.playedAtMs
                )
            }
        }

    fun observeAlbums(): Flow<List<Album>> =
        songDao.observeAllSongs().map { entities ->
            entities.groupBy { it.album to it.albumArtist }
                .map { (key, songs) ->
                    Album(
                        name = key.first,
                        artist = key.second,
                        trackCount = songs.size,
                        totalDurationMs = songs.sumOf { it.durationMs },
                        artworkPath = songs.firstOrNull { it.artworkPath != null }?.artworkPath
                    )
                }
                .sortedBy { it.name.lowercase() }
        }

    fun observeArtists(): Flow<List<Artist>> =
        songDao.observeAllSongs().map { entities ->
            entities.groupBy { it.artist }
                .map { (artistName, songs) ->
                    Artist(
                        name = artistName,
                        albumCount = songs.map { it.album }.distinct().size,
                        trackCount = songs.size,
                        artworkPath = songs.firstOrNull { it.artworkPath != null }?.artworkPath
                    )
                }
                .sortedBy { it.name.lowercase() }
        }

    fun observeSongsByAlbum(albumName: String, artistName: String): Flow<List<Song>> =
        songDao.observeSongsByAlbum(albumName, artistName).map { list -> list.map { it.toDomain() } }

    fun observeSongsByArtist(artistName: String): Flow<List<Song>> =
        songDao.observeSongsByArtist(artistName).map { list -> list.map { it.toDomain() } }

    fun observePlaylists(): Flow<List<Playlist>> =
        playlistDao.observePlaylists().map { rows ->
            rows.map {
                Playlist(
                    id = it.id,
                    name = it.name,
                    createdAtMs = it.createdAtMs,
                    trackCount = it.trackCount,
                    artworkPath = it.artworkPath
                )
            }
        }

    fun observePlaylistById(playlistId: Long): Flow<PlaylistEntity?> =
        playlistDao.observePlaylistById(playlistId)

    fun observePlaylistSongs(playlistId: Long): Flow<List<Song>> =
        playlistDao.observePlaylistSongs(playlistId).map { list -> list.map { it.toDomain() } }

    fun observeSelectedFolder(): Flow<MusicFolder?> =
        musicFolderDao.observeSelectedFolder().map { it?.toDomain() }

    fun observeLibraryStats(): Flow<LibraryStats> =
        songDao.observeAllSongs().map { entities ->
            LibraryStats(
                totalSongs = entities.size,
                totalAlbums = entities.map { it.album to it.albumArtist }.distinct().size,
                totalArtists = entities.map { it.artist }.distinct().size,
                totalSizeBytes = entities.sumOf { it.sizeBytes },
                totalDurationMs = entities.sumOf { it.durationMs }
            )
        }

    fun searchSongs(query: String): Flow<List<Song>> =
        songDao.searchSongs(query).map { list -> list.map { it.toDomain() } }

    fun searchPlaylists(query: String): Flow<List<Playlist>> =
        playlistDao.searchPlaylists(query).map { rows ->
            rows.map {
                Playlist(
                    id = it.id,
                    name = it.name,
                    createdAtMs = it.createdAtMs,
                    trackCount = it.trackCount,
                    artworkPath = it.artworkPath
                )
            }
        }

    suspend fun getSongById(songId: Long): Song? = songDao.getSongById(songId)?.toDomain()

    suspend fun getAllSongsOnce(): List<Song> = songDao.getAllSongsOnce().map { it.toDomain() }

    suspend fun setLiked(songId: Long, liked: Boolean) {
        songDao.setLiked(songId, liked)
    }

    suspend fun toggleLiked(songId: Long) {
        val current = songDao.getSongById(songId) ?: return
        songDao.setLiked(songId, !current.isLiked)
    }

    suspend fun createPlaylist(name: String): Long {
        val cleaned = name.trim().ifEmpty { "Untitled Playlist" }
        return playlistDao.insertPlaylist(
            PlaylistEntity(name = cleaned, createdAtMs = System.currentTimeMillis())
        )
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        val cleaned = newName.trim()
        if (cleaned.isNotEmpty()) {
            playlistDao.renamePlaylist(playlistId, cleaned)
        }
    }

    suspend fun deletePlaylist(playlistId: Long) {
        playlistDao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        val nextPos = playlistDao.getMaxPosition(playlistId) + 1
        playlistDao.insertPlaylistSong(
            PlaylistSongCrossRef(playlistId = playlistId, songId = songId, position = nextPos)
        )
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        playlistDao.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun reorderPlaylistSongs(playlistId: Long, orderedSongIds: List<Long>) {
        playlistDao.replacePlaylistOrder(playlistId, orderedSongIds)
    }

    suspend fun recordSongPlay(song: Song) {
        val now = System.currentTimeMillis()
        recentPlayDao.upsertRecent(
            RecentPlayEntity(
                idKey = "SONG:${song.id}",
                itemType = "SONG",
                itemKey = song.id.toString(),
                title = song.title,
                subtitle = song.artist,
                artworkPath = song.artworkPath,
                playedAtMs = now
            )
        )
    }

    suspend fun recordAlbumPlay(albumName: String, artistName: String, artworkPath: String?) {
        val key = "$albumName||$artistName"
        recentPlayDao.upsertRecent(
            RecentPlayEntity(
                idKey = "ALBUM:$key",
                itemType = "ALBUM",
                itemKey = key,
                title = albumName,
                subtitle = artistName,
                artworkPath = artworkPath,
                playedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordPlaylistPlay(playlist: Playlist) {
        recentPlayDao.upsertRecent(
            RecentPlayEntity(
                idKey = "PLAYLIST:${playlist.id}",
                itemType = "PLAYLIST",
                itemKey = playlist.id.toString(),
                title = playlist.name,
                subtitle = "Playlist · ${playlist.trackCount} tracks",
                artworkPath = playlist.artworkPath,
                playedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun scanFolder(treeUri: Uri): Result<Int> = scanner.scanFolder(treeUri)

    suspend fun rescanSelectedFolder(): Result<Int> {
        val folder = musicFolderDao.getSelectedFolderOnce()
            ?: return Result.failure(IllegalStateException("No music folder selected"))
        return scanner.scanFolder(Uri.parse(folder.treeUri))
    }

    fun clearScanError() = scanner.clearError()

    suspend fun removeSelectedFolder() {
        musicFolderDao.clearFolder()
        songDao.deleteAll()
        recentPlayDao.clearAll()
        scanner.clearArtworkCache()
    }

    suspend fun clearAllLibraryData() {
        musicFolderDao.clearFolder()
        playlistDao.deleteAllPlaylists()
        songDao.deleteAll()
        recentPlayDao.clearAll()
        scanner.clearArtworkCache()
    }
}
