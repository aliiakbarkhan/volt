package com.volt.music.ui.screens.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volt.music.data.preferences.UserPreferencesRepository
import com.volt.music.data.repository.MusicRepository
import com.volt.music.data.repository.RecentItem
import com.volt.music.domain.model.Album
import com.volt.music.domain.model.LibraryStats
import com.volt.music.domain.model.MusicFolder
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.ScanState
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

data class HomeUiState(
    val profileName: String = "Local Listener",
    val selectedFolder: MusicFolder? = null,
    val stats: LibraryStats = LibraryStats(),
    val recentItems: List<RecentItem> = emptyList(),
    val recentSongs: List<Song> = emptyList(),
    val recentAlbums: List<Album> = emptyList(),
    val recentPlaylists: List<Playlist> = emptyList(),
    val recentlyAddedSongs: List<Song> = emptyList(),
    val likedCount: Int = 0,
    val allSongs: List<Song> = emptyList(),
    val allPlaylists: List<Playlist> = emptyList(),
    val scanState: ScanState = ScanState(),
    val showFormatBadges: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    private val libraryFlow = combine(
        repository.observeSelectedFolder(),
        repository.observeLibraryStats(),
        repository.observeAllSongs(),
        repository.observeAlbums(),
        repository.observePlaylists()
    ) { folder, stats, songs, albums, playlists ->
        LibraryBundle(folder, stats, songs, albums, playlists)
    }

    private val recentFlow = combine(
        repository.observeRecentItems(16),
        repository.observeRecentSongs(12),
        repository.observeRecentlyAdded(12),
        repository.observeLikedSongs()
    ) { recentItems, recentSongs, recentlyAdded, likedSongs ->
        RecentBundle(recentItems, recentSongs, recentlyAdded, likedSongs)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        libraryFlow,
        recentFlow,
        repository.scanState,
        preferencesRepository.settingsFlow
    ) { lib, rec, scanState, settings ->
        val recentAlbumKeys = rec.recentItems
            .filter { it.itemType == "ALBUM" }
            .map { it.itemKey }
        val recentAlbums = recentAlbumKeys.mapNotNull { key ->
            val parts = key.split("||")
            if (parts.size == 2) lib.albums.firstOrNull { it.name == parts[0] && it.artist == parts[1] }
            else null
        }.ifEmpty { lib.albums.take(8) }

        val recentPlaylistIds = rec.recentItems
            .filter { it.itemType == "PLAYLIST" }
            .mapNotNull { it.itemKey.toLongOrNull() }
        val recentPlaylists = recentPlaylistIds.mapNotNull { id ->
            lib.playlists.firstOrNull { it.id == id }
        }.ifEmpty { lib.playlists.take(6) }

        HomeUiState(
            profileName = settings.profileName,
            selectedFolder = lib.folder,
            stats = lib.stats,
            recentItems = rec.recentItems,
            recentSongs = rec.recentSongs.ifEmpty { lib.songs.take(8) },
            recentAlbums = recentAlbums,
            recentPlaylists = recentPlaylists,
            recentlyAddedSongs = rec.recentlyAdded,
            likedCount = rec.likedSongs.size,
            allSongs = lib.songs,
            allPlaylists = lib.playlists,
            scanState = scanState,
            showFormatBadges = settings.showFormatBadges
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun selectFolder(uri: Uri) {
        viewModelScope.launch { repository.scanFolder(uri) }
    }

    fun playSong(song: Song, queue: List<Song>, sourceLabel: String) {
        playbackController.playSong(song, queue, sourceLabel)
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

    private data class LibraryBundle(
        val folder: MusicFolder?,
        val stats: LibraryStats,
        val songs: List<Song>,
        val albums: List<Album>,
        val playlists: List<Playlist>
    )

    private data class RecentBundle(
        val recentItems: List<RecentItem>,
        val recentSongs: List<Song>,
        val recentlyAdded: List<Song>,
        val likedSongs: List<Song>
    )
}
