package com.volt.music.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volt.music.data.preferences.UserPreferencesRepository
import com.volt.music.data.repository.MusicRepository
import com.volt.music.domain.model.Album
import com.volt.music.domain.model.Artist
import com.volt.music.domain.model.MusicFolder
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.Song
import com.volt.music.playback.PlaybackController
import com.volt.music.playback.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SearchFilter(val label: String) {
    ALL("All"),
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    PLAYLISTS("Playlists")
}

data class SearchUiState(
    val query: String = "",
    val filter: SearchFilter = SearchFilter.ALL,
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val allSongs: List<Song> = emptyList(),
    val allPlaylists: List<Playlist> = emptyList(),
    val selectedFolder: MusicFolder? = null,
    val showFormatBadges: Boolean = true
) {
    val totalResultCount: Int
        get() = when (filter) {
            SearchFilter.ALL -> songs.size + albums.size + artists.size + playlists.size
            SearchFilter.SONGS -> songs.size
            SearchFilter.ALBUMS -> albums.size
            SearchFilter.ARTISTS -> artists.size
            SearchFilter.PLAYLISTS -> playlists.size
        }
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filter = MutableStateFlow(SearchFilter.ALL)
    val filter: StateFlow<SearchFilter> = _filter.asStateFlow()

    private val libraryFlow = combine(
        repository.observeAllSongs(),
        repository.observeAlbums(),
        repository.observeArtists(),
        repository.observePlaylists(),
        repository.observeSelectedFolder()
    ) { songs, albums, artists, playlists, folder ->
        LibraryData(songs, albums, artists, playlists, folder)
    }

    val uiState: StateFlow<SearchUiState> = combine(
        _query,
        _filter,
        libraryFlow,
        preferencesRepository.settingsFlow
    ) { rawQuery, activeFilter, lib, settings ->
        val q = rawQuery.trim().lowercase()
        val matchedSongs = if (q.isEmpty()) {
            lib.songs.take(10)
        } else {
            lib.songs.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q)
            }
        }
        val matchedAlbums = if (q.isEmpty()) {
            lib.albums.take(4)
        } else {
            lib.albums.filter {
                it.name.lowercase().contains(q) || it.artist.lowercase().contains(q)
            }
        }
        val matchedArtists = if (q.isEmpty()) {
            lib.artists.take(4)
        } else {
            lib.artists.filter { it.name.lowercase().contains(q) }
        }
        val matchedPlaylists = if (q.isEmpty()) {
            lib.playlists.take(4)
        } else {
            lib.playlists.filter { it.name.lowercase().contains(q) }
        }

        SearchUiState(
            query = rawQuery,
            filter = activeFilter,
            songs = matchedSongs,
            albums = matchedAlbums,
            artists = matchedArtists,
            playlists = matchedPlaylists,
            allSongs = lib.songs,
            allPlaylists = lib.playlists,
            selectedFolder = lib.folder,
            showFormatBadges = settings.showFormatBadges
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState())

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onFilterSelected(newFilter: SearchFilter) {
        _filter.value = newFilter
    }

    fun playSong(song: Song) {
        val queue = uiState.value.songs.ifEmpty { uiState.value.allSongs }
        playbackController.playSong(song, queue, "Search Results")
    }

    fun toggleLike(songId: Long) {
        viewModelScope.launch { repository.toggleLiked(songId) }
    }

    fun playNext(song: Song) = playbackController.playNext(song)

    fun addToQueue(song: Song) = playbackController.addToQueue(song)

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }
    }

    fun createPlaylistAndAdd(name: String, songId: Long) {
        viewModelScope.launch {
            val id = repository.createPlaylist(name)
            repository.addSongToPlaylist(id, songId)
        }
    }

    private data class LibraryData(
        val songs: List<Song>,
        val albums: List<Album>,
        val artists: List<Artist>,
        val playlists: List<Playlist>,
        val folder: MusicFolder?
    )
}
