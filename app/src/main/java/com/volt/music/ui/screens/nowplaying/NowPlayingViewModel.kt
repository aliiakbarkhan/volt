package com.volt.music.ui.screens.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volt.music.data.repository.MusicRepository
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.Song
import com.volt.music.playback.PlaybackController
import com.volt.music.playback.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    val playlists: StateFlow<List<Playlist>> = repository.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun togglePlayPause() = playbackController.togglePlayPause()

    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)

    fun skipNext() = playbackController.skipNext()

    fun skipPrevious() = playbackController.skipPrevious()

    fun toggleShuffle() = playbackController.toggleShuffle()

    fun cycleRepeatMode() = playbackController.cycleRepeatMode()

    fun toggleLikeCurrent() {
        val songId = playbackState.value.currentSong?.id ?: return
        viewModelScope.launch { repository.toggleLiked(songId) }
    }

    fun toggleLike(songId: Long) {
        viewModelScope.launch { repository.toggleLiked(songId) }
    }

    fun playNext(song: Song) = playbackController.playNext(song)

    fun addToQueue(song: Song) = playbackController.addToQueue(song)

    fun jumpToQueueIndex(index: Int) = playbackController.jumpToQueueIndex(index)

    fun removeFromQueue(index: Int) = playbackController.removeFromQueue(index)

    fun moveQueueItem(fromIndex: Int, toIndex: Int) = playbackController.moveQueueItem(fromIndex, toIndex)

    fun clearError() = playbackController.clearError()

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }
    }

    fun createPlaylistAndAdd(name: String, songId: Long) {
        viewModelScope.launch {
            val id = repository.createPlaylist(name)
            repository.addSongToPlaylist(id, songId)
        }
    }
}
