package com.volt.music.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.volt.music.data.preferences.UserPreferencesRepository
import com.volt.music.data.repository.MusicRepository
import com.volt.music.domain.model.RepeatMode
import com.volt.music.domain.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class PlaybackState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val sourceLabel: String = "Local Library",
    val errorMessage: String? = null
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val musicRepository: MusicRepository,
    private val preferencesRepository: UserPreferencesRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private var mediaController: MediaController? = null
    private var connectingJob: Job? = null
    private var positionTickerJob: Job? = null

    private var activeQueue: MutableList<Song> = mutableListOf()
    private var currentSourceLabel: String = "Local Library"
    private var isRestored = false

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playbackState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                startPositionTicker()
            } else {
                stopPositionTicker()
                persistSnapshot()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val controller = mediaController ?: return
            val index = controller.currentMediaItemIndex
            val matchedSong = activeQueue.getOrNull(index)
                ?: mediaItem?.mediaId?.toLongOrNull()?.let { id -> activeQueue.firstOrNull { it.id == id } }

            _playbackState.update {
                it.copy(
                    currentSong = matchedSong,
                    currentIndex = index,
                    positionMs = controller.currentPosition.coerceAtLeast(0L),
                    durationMs = controller.duration.takeIf { d -> d > 0L } ?: matchedSong?.durationMs ?: 0L,
                    errorMessage = null
                )
            }

            if (matchedSong != null) {
                scope.launch {
                    musicRepository.recordSongPlay(matchedSong)
                }
            }
            persistSnapshot()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val controller = mediaController ?: return
            val dur = controller.duration.takeIf { d -> d > 0L }
                ?: _playbackState.value.currentSong?.durationMs
                ?: 0L
            _playbackState.update {
                it.copy(
                    durationMs = dur,
                    positionMs = controller.currentPosition.coerceAtLeast(0L)
                )
            }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _playbackState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
            scope.launch { preferencesRepository.setShuffleEnabled(shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            val mapped = repeatMode.toVoltRepeatMode()
            _playbackState.update { it.copy(repeatMode = mapped) }
            scope.launch { preferencesRepository.setRepeatMode(mapped) }
        }

        override fun onPlayerError(error: PlaybackException) {
            val failedTitle = _playbackState.value.currentSong?.title ?: "audio file"
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    errorMessage = "Unable to play \"$failedTitle\". File may be moved or corrupted."
                )
            }
        }
    }

    init {
        scope.launch {
            ensureConnected()
            restoreLastSessionIfNeeded()
        }
        observeSongUpdates()
    }

    private fun observeSongUpdates() {
        scope.launch {
            musicRepository.observeAllSongs().collect { allSongs ->
                if (activeQueue.isEmpty()) return@collect
                val byId = allSongs.associateBy { it.id }
                var changed = false
                val updatedQueue = activeQueue.mapNotNull { queued ->
                    val fresh = byId[queued.id]
                    if (fresh != null) {
                        if (fresh != queued) changed = true
                        fresh
                    } else {
                        changed = true
                        null
                    }
                }
                if (changed) {
                    activeQueue = updatedQueue.toMutableList()
                    val currentId = _playbackState.value.currentSong?.id
                    val updatedCurrent = currentId?.let { byId[it] }
                    _playbackState.update { state ->
                        state.copy(
                            queue = activeQueue.toList(),
                            currentSong = updatedCurrent ?: state.currentSong?.let { byId[it.id] }
                        )
                    }
                }
            }
        }
    }

    private suspend fun ensureConnected(): MediaController? {
        mediaController?.let { if (it.isConnected) return it }
        connectingJob?.join()
        mediaController?.let { if (it.isConnected) return it }

        val job = scope.launch {
            runCatching {
                val token = SessionToken(context, ComponentName(context, VoltPlaybackService::class.java))
                val controller = MediaController.Builder(context, token).buildAsync().await()
                controller.addListener(playerListener)
                val settings = preferencesRepository.settingsFlow.first()
                controller.shuffleModeEnabled = settings.shuffleEnabled
                controller.repeatMode = settings.repeatMode.toPlayerRepeatMode()
                mediaController = controller
                _playbackState.update {
                    it.copy(
                        shuffleEnabled = settings.shuffleEnabled,
                        repeatMode = settings.repeatMode
                    )
                }
            }
        }
        connectingJob = job
        job.join()
        return mediaController
    }

    private suspend fun restoreLastSessionIfNeeded() {
        if (isRestored) return
        isRestored = true
        val controller = ensureConnected() ?: return
        if (controller.mediaItemCount > 0) {
            // Service is already active (e.g., Activity recreated while music playing in background).
            syncStateFromActiveController(controller)
            return
        }

        val restored = preferencesRepository.getRestoredPlaybackState()
        if (restored.queueSongIds.isEmpty()) return

        val allSongs = musicRepository.getAllSongsOnce().associateBy { it.id }
        val restoredQueue = restored.queueSongIds.mapNotNull { allSongs[it] }
        if (restoredQueue.isEmpty()) return

        val startIdx = restored.lastSongId?.let { id ->
            restoredQueue.indexOfFirst { it.id == id }
        }?.takeIf { it >= 0 } ?: 0

        activeQueue = restoredQueue.toMutableList()
        currentSourceLabel = restored.sourceLabel

        val mediaItems = restoredQueue.map { it.toMediaItem() }
        controller.setMediaItems(mediaItems, startIdx, restored.lastPositionMs)
        controller.prepare()
        controller.playWhenReady = false

        val currentSong = restoredQueue[startIdx]
        _playbackState.update {
            it.copy(
                currentSong = currentSong,
                queue = restoredQueue,
                currentIndex = startIdx,
                isPlaying = false,
                positionMs = restored.lastPositionMs.coerceAtMost(currentSong.durationMs),
                durationMs = currentSong.durationMs,
                sourceLabel = currentSourceLabel
            )
        }
    }

    private suspend fun syncStateFromActiveController(controller: MediaController) {
        val allSongs = musicRepository.getAllSongsOnce().associateBy { it.id }
        val items = (0 until controller.mediaItemCount).mapNotNull { idx ->
            controller.getMediaItemAt(idx).mediaId.toLongOrNull()?.let { allSongs[it] }
        }
        activeQueue = items.toMutableList()
        val idx = controller.currentMediaItemIndex
        val current = activeQueue.getOrNull(idx)
        _playbackState.update {
            it.copy(
                currentSong = current,
                queue = activeQueue.toList(),
                currentIndex = idx,
                isPlaying = controller.isPlaying,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = controller.duration.takeIf { d -> d > 0L } ?: current?.durationMs ?: 0L,
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = controller.repeatMode.toVoltRepeatMode()
            )
        }
        if (controller.isPlaying) startPositionTicker()
    }

    fun playSong(song: Song, queue: List<Song> = listOf(song), sourceLabel: String = "Local Library") {
        val index = queue.indexOfFirst { it.id == song.id }.takeIf { it >= 0 } ?: 0
        val effectiveQueue = if (queue.isEmpty()) listOf(song) else queue
        playQueue(effectiveQueue, startIndex = index, sourceLabel = sourceLabel)
    }

    fun playQueue(
        songs: List<Song>,
        startIndex: Int = 0,
        sourceLabel: String = "Local Library",
        enableShuffle: Boolean? = null
    ) {
        if (songs.isEmpty()) return
        scope.launch {
            val controller = ensureConnected() ?: return@launch
            val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
            activeQueue = songs.toMutableList()
            currentSourceLabel = sourceLabel

            if (enableShuffle != null) {
                controller.shuffleModeEnabled = enableShuffle
            }

            val mediaItems = songs.map { it.toMediaItem() }
            controller.setMediaItems(mediaItems, safeIndex, 0L)
            controller.prepare()
            controller.play()

            val current = songs[safeIndex]
            _playbackState.update {
                it.copy(
                    currentSong = current,
                    queue = activeQueue.toList(),
                    currentIndex = safeIndex,
                    isPlaying = true,
                    positionMs = 0L,
                    durationMs = current.durationMs,
                    sourceLabel = sourceLabel,
                    shuffleEnabled = controller.shuffleModeEnabled,
                    errorMessage = null
                )
            }
            musicRepository.recordSongPlay(current)
            persistSnapshot()
        }
    }

    fun playNext(song: Song) {
        scope.launch {
            val controller = ensureConnected() ?: return@launch
            if (activeQueue.isEmpty() || controller.mediaItemCount == 0) {
                playSong(song)
                return@launch
            }
            val insertIndex = (controller.currentMediaItemIndex + 1).coerceIn(0, activeQueue.size)
            activeQueue.add(insertIndex, song)
            controller.addMediaItem(insertIndex, song.toMediaItem())
            _playbackState.update { it.copy(queue = activeQueue.toList()) }
            persistSnapshot()
        }
    }

    fun addToQueue(song: Song) {
        scope.launch {
            val controller = ensureConnected() ?: return@launch
            if (activeQueue.isEmpty() || controller.mediaItemCount == 0) {
                playSong(song)
                return@launch
            }
            activeQueue.add(song)
            controller.addMediaItem(song.toMediaItem())
            _playbackState.update { it.copy(queue = activeQueue.toList()) }
            persistSnapshot()
        }
    }

    fun removeFromQueue(index: Int) {
        scope.launch {
            val controller = mediaController ?: return@launch
            if (index !in activeQueue.indices) return@launch
            if (activeQueue.size == 1) {
                clearPlayback()
                return@launch
            }
            activeQueue.removeAt(index)
            controller.removeMediaItem(index)
            val newIdx = controller.currentMediaItemIndex
            _playbackState.update {
                it.copy(
                    queue = activeQueue.toList(),
                    currentIndex = newIdx,
                    currentSong = activeQueue.getOrNull(newIdx)
                )
            }
            persistSnapshot()
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        scope.launch {
            val controller = mediaController ?: return@launch
            if (fromIndex !in activeQueue.indices || toIndex !in activeQueue.indices || fromIndex == toIndex) return@launch
            val moved = activeQueue.removeAt(fromIndex)
            activeQueue.add(toIndex, moved)
            controller.moveMediaItem(fromIndex, toIndex)
            val newIdx = controller.currentMediaItemIndex
            _playbackState.update {
                it.copy(
                    queue = activeQueue.toList(),
                    currentIndex = newIdx
                )
            }
            persistSnapshot()
        }
    }

    fun jumpToQueueIndex(index: Int) {
        scope.launch {
            val controller = ensureConnected() ?: return@launch
            if (index !in activeQueue.indices) return@launch
            controller.seekToDefaultPosition(index)
            controller.prepare()
            controller.play()
        }
    }

    fun togglePlayPause() {
        scope.launch {
            val controller = ensureConnected() ?: return@launch
            if (controller.mediaItemCount == 0 && activeQueue.isNotEmpty()) {
                val idx = _playbackState.value.currentIndex.coerceIn(0, activeQueue.lastIndex)
                playQueue(activeQueue.toList(), idx, currentSourceLabel)
                return@launch
            }
            if (controller.isPlaying) {
                controller.pause()
            } else {
                if (controller.playbackState == Player.STATE_IDLE) {
                    controller.prepare()
                }
                controller.play()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val clamped = positionMs.coerceIn(0L, _playbackState.value.durationMs.coerceAtLeast(0L))
        controller.seekTo(clamped)
        _playbackState.update { it.copy(positionMs = clamped) }
    }

    fun skipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        } else if (activeQueue.isNotEmpty()) {
            controller.seekToDefaultPosition(0)
        }
        if (!controller.isPlaying) {
            controller.play()
        }
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
            _playbackState.update { it.copy(positionMs = 0L) }
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
        }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val next = controller.repeatMode.toVoltRepeatMode().next()
        controller.repeatMode = next.toPlayerRepeatMode()
    }

    fun clearError() {
        _playbackState.update { it.copy(errorMessage = null) }
    }

    fun clearPlayback() {
        scope.launch {
            stopPositionTicker()
            mediaController?.apply {
                stop()
                clearMediaItems()
            }
            activeQueue.clear()
            _playbackState.value = PlaybackState(
                shuffleEnabled = _playbackState.value.shuffleEnabled,
                repeatMode = _playbackState.value.repeatMode
            )
            preferencesRepository.clearPlaybackState()
        }
    }

    private fun startPositionTicker() {
        if (positionTickerJob?.isActive == true) return
        positionTickerJob = scope.launch {
            var tickCount = 0
            while (isActive) {
                val controller = mediaController
                if (controller != null && controller.isPlaying) {
                    val pos = controller.currentPosition.coerceAtLeast(0L)
                    val dur = controller.duration.takeIf { d -> d > 0L }
                        ?: _playbackState.value.currentSong?.durationMs
                        ?: 0L
                    _playbackState.update { it.copy(positionMs = pos, durationMs = dur) }
                    tickCount++
                    if (tickCount % 20 == 0) {
                        persistSnapshot()
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    private fun persistSnapshot() {
        val state = _playbackState.value
        val songId = state.currentSong?.id
        val pos = state.positionMs
        val ids = activeQueue.map { it.id }
        val source = currentSourceLabel
        scope.launch(Dispatchers.IO) {
            preferencesRepository.saveLastPlayback(songId, pos, ids, source)
        }
    }

    private fun Song.toMediaItem(): MediaItem {
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setAlbumArtist(albumArtist)

        if (!artworkPath.isNullOrBlank()) {
            val file = File(artworkPath)
            if (file.exists()) {
                metadataBuilder.setArtworkUri(Uri.fromFile(file))
            }
        }

        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(Uri.parse(uri))
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    private fun RepeatMode.toPlayerRepeatMode(): Int = when (this) {
        RepeatMode.OFF -> Player.REPEAT_MODE_OFF
        RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        RepeatMode.ONE -> Player.REPEAT_MODE_ONE
    }

    private fun Int.toVoltRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }
}
