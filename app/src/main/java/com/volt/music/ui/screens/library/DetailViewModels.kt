package com.volt.music.ui.screens.library

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volt.music.data.preferences.UserPreferencesRepository
import com.volt.music.data.repository.MusicRepository
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.Song
import com.volt.music.playback.PlaybackController
import com.volt.music.playback.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AlbumDetailUiState(
    val albumName: String = "",
    val artistName: String = "",
    val songs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val showFormatBadges: Boolean = true
) {
    val artworkPath: String? get() = songs.firstOrNull { it.artworkPath != null }?.artworkPath
    val totalDurationMs: Long get() = songs.sumOf { it.durationMs }
}

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val albumName: String = Uri.decode(savedStateHandle.get<String>("albumName").orEmpty())
    private val artistName: String = Uri.decode(savedStateHandle.get<String>("artistName").orEmpty())

    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    val uiState: StateFlow<AlbumDetailUiState> = combine(
        repository.observeSongsByAlbum(albumName, artistName),
        repository.observePlaylists(),
        preferencesRepository.settingsFlow
    ) { songs, playlists, settings ->
        AlbumDetailUiState(
            albumName = albumName,
            artistName = artistName,
            songs = songs,
            playlists = playlists,
            showFormatBadges = settings.showFormatBadges
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AlbumDetailUiState(albumName, artistName))

    fun playAll(shuffle: Boolean = false) {
        val songs = uiState.value.songs
        if (songs.isEmpty()) return
        viewModelScope.launch {
            repository.recordAlbumPlay(albumName, artistName, uiState.value.artworkPath)
        }
        playbackController.playQueue(
            songs = songs,
            startIndex = 0,
            sourceLabel = albumName,
            enableShuffle = shuffle
        )
    }

    fun playSong(song: Song) {
        val songs = uiState.value.songs
        viewModelScope.launch {
            repository.recordAlbumPlay(albumName, artistName, uiState.value.artworkPath)
        }
        playbackController.playSong(song, songs, albumName)
    }

    fun toggleLike(songId: Long) = viewModelScope.launch { repository.toggleLiked(songId) }
    fun playNext(song: Song) = playbackController.playNext(song)
    fun addToQueue(song: Song) = playbackController.addToQueue(song)
    fun addSongToPlaylist(playlistId: Long, songId: Long) =
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }
    fun createPlaylistAndAdd(name: String, songId: Long) = viewModelScope.launch {
        val id = repository.createPlaylist(name)
        repository.addSongToPlaylist(id, songId)
    }
}

data class ArtistDetailUiState(
    val artistName: String = "",
    val songs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val showFormatBadges: Boolean = true
) {
    val artworkPath: String? get() = songs.firstOrNull { it.artworkPath != null }?.artworkPath
    val albumCount: Int get() = songs.map { it.album }.distinct().size
}

@HiltViewModel
class ArtistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val artistName: String = Uri.decode(savedStateHandle.get<String>("artistName").orEmpty())
    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    val uiState: StateFlow<ArtistDetailUiState> = combine(
        repository.observeSongsByArtist(artistName),
        repository.observePlaylists(),
        preferencesRepository.settingsFlow
    ) { songs, playlists, settings ->
        ArtistDetailUiState(
            artistName = artistName,
            songs = songs,
            playlists = playlists,
            showFormatBadges = settings.showFormatBadges
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ArtistDetailUiState(artistName))

    fun playAll(shuffle: Boolean = false) {
        val songs = uiState.value.songs
        if (songs.isEmpty()) return
        playbackController.playQueue(songs, 0, artistName, enableShuffle = shuffle)
    }

    fun playSong(song: Song) = playbackController.playSong(song, uiState.value.songs, artistName)
    fun toggleLike(songId: Long) = viewModelScope.launch { repository.toggleLiked(songId) }
    fun playNext(song: Song) = playbackController.playNext(song)
    fun addToQueue(song: Song) = playbackController.addToQueue(song)
    fun addSongToPlaylist(playlistId: Long, songId: Long) =
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }
    fun createPlaylistAndAdd(name: String, songId: Long) = viewModelScope.launch {
        val id = repository.createPlaylist(name)
        repository.addSongToPlaylist(id, songId)
    }
}

data class PlaylistDetailUiState(
    val playlistId: Long = 0L,
    val name: String = "",
    val songs: List<Song> = emptyList(),
    val allLibrarySongs: List<Song> = emptyList(),
    val allPlaylists: List<Playlist> = emptyList(),
    val exists: Boolean = true,
    val showFormatBadges: Boolean = true
) {
    val artworkPath: String? get() = songs.firstOrNull { it.artworkPath != null }?.artworkPath
    val totalDurationMs: Long get() = songs.sumOf { it.durationMs }
}

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val playlistId: Long = savedStateHandle.get<Long>("playlistId") ?: 0L
    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    val uiState: StateFlow<PlaylistDetailUiState> = combine(
        repository.observePlaylistById(playlistId),
        repository.observePlaylistSongs(playlistId),
        repository.observeAllSongs(),
        repository.observePlaylists(),
        preferencesRepository.settingsFlow
    ) { playlistEntity, playlistSongs, allSongs, playlists, settings ->
        PlaylistDetailUiState(
            playlistId = playlistId,
            name = playlistEntity?.name ?: "",
            songs = playlistSongs,
            allLibrarySongs = allSongs,
            allPlaylists = playlists,
            exists = playlistEntity != null,
            showFormatBadges = settings.showFormatBadges
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlaylistDetailUiState(playlistId = playlistId))

    fun playAll(shuffle: Boolean = false) {
        val state = uiState.value
        if (state.songs.isEmpty()) return
        viewModelScope.launch {
            repository.recordPlaylistPlay(
                Playlist(state.playlistId, state.name, 0L, state.songs.size, state.artworkPath)
            )
        }
        playbackController.playQueue(state.songs, 0, state.name, enableShuffle = shuffle)
    }

    fun playSong(song: Song) {
        val state = uiState.value
        viewModelScope.launch {
            repository.recordPlaylistPlay(
                Playlist(state.playlistId, state.name, 0L, state.songs.size, state.artworkPath)
            )
        }
        playbackController.playSong(song, state.songs, state.name)
    }

    fun renamePlaylist(newName: String) {
        viewModelScope.launch { repository.renamePlaylist(playlistId, newName) }
    }

    fun deletePlaylist() {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun addSongToPlaylist(songId: Long) {
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }
    }

    fun addSongToOtherPlaylist(targetPlaylistId: Long, songId: Long) {
        viewModelScope.launch { repository.addSongToPlaylist(targetPlaylistId, songId) }
    }

    fun createPlaylistAndAdd(name: String, songId: Long) = viewModelScope.launch {
        val id = repository.createPlaylist(name)
        repository.addSongToPlaylist(id, songId)
    }

    fun removeSong(songId: Long) {
        viewModelScope.launch { repository.removeSongFromPlaylist(playlistId, songId) }
    }

    fun moveSong(fromIndex: Int, toIndex: Int) {
        val current = uiState.value.songs.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        viewModelScope.launch {
            repository.reorderPlaylistSongs(playlistId, current.map { it.id })
        }
    }

    fun toggleLike(songId: Long) = viewModelScope.launch { repository.toggleLiked(songId) }
    fun playNext(song: Song) = playbackController.playNext(song)
    fun addToQueue(song: Song) = playbackController.addToQueue(song)
}

@HiltViewModel
class LikedSongsViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    val uiState = combine(
        repository.observeLikedSongs(),
        repository.observePlaylists(),
        preferencesRepository.settingsFlow
    ) { liked, playlists, settings ->
        Triple(liked, playlists, settings.showFormatBadges)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        Triple(emptyList(), emptyList(), true)
    )

    fun playAll(shuffle: Boolean = false) {
        val songs = uiState.value.first
        if (songs.isEmpty()) return
        playbackController.playQueue(songs, 0, "Liked Songs", enableShuffle = shuffle)
    }

    fun playSong(song: Song) = playbackController.playSong(song, uiState.value.first, "Liked Songs")
    fun toggleLike(songId: Long) = viewModelScope.launch { repository.toggleLiked(songId) }
    fun playNext(song: Song) = playbackController.playNext(song)
    fun addToQueue(song: Song) = playbackController.addToQueue(song)
    fun addSongToPlaylist(playlistId: Long, songId: Long) =
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }
    fun createPlaylistAndAdd(name: String, songId: Long) = viewModelScope.launch {
        val id = repository.createPlaylist(name)
        repository.addSongToPlaylist(id, songId)
    }
}
