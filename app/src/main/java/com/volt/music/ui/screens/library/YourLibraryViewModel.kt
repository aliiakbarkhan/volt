package com.volt.music.ui.screens.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volt.music.data.preferences.UserPreferencesRepository
import com.volt.music.data.repository.MusicRepository
import com.volt.music.domain.model.Album
import com.volt.music.domain.model.Artist
import com.volt.music.domain.model.MusicFolder
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.ScanState
import com.volt.music.domain.model.Song
import com.volt.music.domain.model.SortOrder
import com.volt.music.playback.PlaybackController
import com.volt.music.playback.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LibraryTab(val label: String) {
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    PLAYLISTS("Playlists"),
    LIKED("Liked Songs"),
    RECENTLY_ADDED("Recently Added")
}

data class YourLibraryUiState(
    val activeTab: LibraryTab = LibraryTab.SONGS,
    val sortOrder: SortOrder = SortOrder.RECENTLY_ADDED,
    val songs: List<Song> = emptyList(),
    val likedSongs: List<Song> = emptyList(),
    val recentlyAddedSongs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val selectedFolder: MusicFolder? = null,
    val scanState: ScanState = ScanState(),
    val showFormatBadges: Boolean = true
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class YourLibraryViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    private val _activeTab = MutableStateFlow(LibraryTab.SONGS)

    private val songsSortedFlow = preferencesRepository.settingsFlow
        .map { it.sortOrder }
        .flatMapLatest { sort -> repository.observeAllSongs(sort) }

    private val collectionsFlow = combine(
        songsSortedFlow,
        repository.observeLikedSongs(),
        repository.observeRecentlyAdded(50),
        repository.observeAlbums(),
        repository.observeArtists()
    ) { songs, liked, recent, albums, artists ->
        LibraryCollections(songs, liked, recent, albums, artists)
    }

    val uiState: StateFlow<YourLibraryUiState> = combine(
        _activeTab,
        collectionsFlow,
        repository.observePlaylists(),
        repository.observeSelectedFolder(),
        combine(repository.scanState, preferencesRepository.settingsFlow) { scan, settings -> scan to settings }
    ) { tab, collections, playlists, folder, (scan, settings) ->
        YourLibraryUiState(
            activeTab = tab,
            sortOrder = settings.sortOrder,
            songs = collections.songs,
            likedSongs = collections.liked,
            recentlyAddedSongs = collections.recent,
            albums = collections.albums,
            artists = collections.artists,
            playlists = playlists,
            selectedFolder = folder,
            scanState = scan,
            showFormatBadges = settings.showFormatBadges
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), YourLibraryUiState())

    fun selectTab(tab: LibraryTab) {
        _activeTab.value = tab
    }

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch { preferencesRepository.setSortOrder(order) }
    }

    fun selectFolder(uri: Uri) {
        viewModelScope.launch { repository.scanFolder(uri) }
    }

    fun rescanFolder() {
        viewModelScope.launch { repository.rescanSelectedFolder() }
    }

    fun removeFolder() {
        viewModelScope.launch {
            playbackController.clearPlayback()
            repository.removeSelectedFolder()
        }
    }

    fun clearScanError() = repository.clearScanError()

    fun playSong(song: Song, queue: List<Song>, sourceLabel: String) {
        playbackController.playSong(song, queue, sourceLabel)
    }

    fun toggleLike(songId: Long) {
        viewModelScope.launch { repository.toggleLiked(songId) }
    }

    fun playNext(song: Song) = playbackController.playNext(song)

    fun addToQueue(song: Song) = playbackController.addToQueue(song)

    fun createPlaylist(name: String) {
        viewModelScope.launch { repository.createPlaylist(name) }
    }

    fun renamePlaylist(playlistId: Long, newName: String) {
        viewModelScope.launch { repository.renamePlaylist(playlistId, newName) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }
    }

    fun createPlaylistAndAdd(name: String, songId: Long) {
        viewModelScope.launch {
            val id = repository.createPlaylist(name)
            repository.addSongToPlaylist(id, songId)
        }
    }

    private data class LibraryCollections(
        val songs: List<Song>,
        val liked: List<Song>,
        val recent: List<Song>,
        val albums: List<Album>,
        val artists: List<Artist>
    )
}
