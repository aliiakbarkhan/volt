package com.volt.music.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.volt.music.domain.model.Song
import com.volt.music.ui.components.AddToPlaylistDialog
import com.volt.music.ui.components.AlbumArtworkPlaceholderIcon
import com.volt.music.ui.components.ArtistArtworkPlaceholderIcon
import com.volt.music.ui.components.FolderPromptCard
import com.volt.music.ui.components.SongOptionsSheet
import com.volt.music.ui.components.TrackRow
import com.volt.music.ui.components.VoltArtwork
import com.volt.music.ui.theme.LocalVoltPalette
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltDimens
import com.volt.music.ui.theme.VoltShapes
import com.volt.music.ui.theme.VoltTypography
import com.volt.music.ui.util.FormatUtils

@Composable
fun SearchScreen(
    onOpenFolderPicker: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    bottomContentPadding: Dp,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var isSearchFocused by remember { mutableStateOf(false) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }

    val showSongs = uiState.filter == SearchFilter.ALL || uiState.filter == SearchFilter.SONGS
    val showAlbums = uiState.filter == SearchFilter.ALL || uiState.filter == SearchFilter.ALBUMS
    val showArtists = uiState.filter == SearchFilter.ALL || uiState.filter == SearchFilter.ARTISTS
    val showPlaylists = uiState.filter == SearchFilter.ALL || uiState.filter == SearchFilter.PLAYLISTS

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 20.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        item(key = "header") {
            Text(
                text = "Search",
                style = VoltTypography.headlineLg,
                color = VoltColors.OnSurface,
                modifier = Modifier.padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp)
            )
        }

        // Search input bar
        item(key = "search_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin)
                    .clip(VoltShapes.Md)
                    .background(VoltColors.SurfaceContainer)
                    .then(
                        if (isSearchFocused) {
                            Modifier.border(1.dp, VoltColors.Primary, VoltShapes.Md)
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = VoltColors.OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (uiState.query.isEmpty()) {
                        Text(
                            text = "Songs, artists, albums, playlists",
                            style = VoltTypography.bodyMd,
                            color = VoltColors.OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = uiState.query,
                        onValueChange = viewModel::onQueryChange,
                        singleLine = true,
                        textStyle = VoltTypography.bodyMd.copy(color = VoltColors.OnSurface),
                        cursorBrush = SolidColor(VoltColors.Primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isSearchFocused = it.isFocused }
                    )
                }

                if (uiState.query.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.onQueryChange("") },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = VoltColors.OnSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Filter chips
        item(key = "filter_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = VoltDimens.PageMargin),
                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                items(SearchFilter.entries, key = { it.name }) { chip ->
                    val selected = uiState.filter == chip
                    Box(
                        modifier = Modifier
                            .clip(VoltShapes.Pill)
                            .background(if (selected) VoltColors.Primary else VoltColors.SurfaceContainer)
                            .clickable { viewModel.onFilterSelected(chip) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = chip.label,
                            style = VoltTypography.labelMd,
                            color = if (selected) VoltColors.OnPrimary else VoltColors.OnSurface
                        )
                    }
                }
            }
        }

        // Empty library prompt if nothing scanned yet
        if (uiState.allSongs.isEmpty()) {
            item(key = "empty_library") {
                FolderPromptCard(
                    onSelectFolder = onOpenFolderPicker,
                    modifier = Modifier.padding(horizontal = VoltDimens.PageMargin, vertical = VoltDimens.GutterMd)
                )
            }
        } else {
            // Results Header
            item(key = "results_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VoltDimens.PageMargin)
                        .padding(top = VoltDimens.GutterSm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (uiState.query.isBlank()) "Recent & local matches" else "Local matches",
                        style = VoltTypography.titleMd,
                        color = VoltColors.OnSurfaceVariant
                    )
                    Text(
                        text = "${uiState.totalResultCount} ${if (uiState.totalResultCount == 1) "result" else "results"}",
                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurfaceVariant
                    )
                }
            }

            // Empty search state
            if (uiState.totalResultCount == 0) {
                item(key = "empty_search") {
                    val folderLabel = uiState.selectedFolder?.displayName ?: "your local library"
                    Text(
                        text = "No matching local files found in $folderLabel.",
                        style = VoltTypography.bodyMd,
                        color = VoltColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = VoltDimens.PageMargin, vertical = 48.dp)
                    )
                }
            }

            if (showSongs && uiState.songs.isNotEmpty()) {
                items(uiState.songs, key = { "search_song_${it.id}" }) { song ->
                    TrackRow(
                        song = song,
                        isPlayingTrack = playbackState.currentSong?.id == song.id,
                        onClick = { viewModel.playSong(song) },
                        onToggleLike = { viewModel.toggleLike(song.id) },
                        onMoreClick = { optionsSong = song },
                        showFormatBadge = uiState.showFormatBadges,
                        modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                    )
                }
            }

            if (showAlbums && uiState.albums.isNotEmpty()) {
                items(uiState.albums, key = { "search_album_${it.name}_${it.artist}" }) { album ->
                    SearchNavigationRow(
                        title = album.name,
                        subtitle = "Album · ${album.artist} · ${FormatUtils.formatTrackCount(album.trackCount)}",
                        artworkPath = album.artworkPath,
                        isCircle = false,
                        onClick = { onOpenAlbum(album.name, album.artist) }
                    )
                }
            }

            if (showArtists && uiState.artists.isNotEmpty()) {
                items(uiState.artists, key = { "search_artist_${it.name}" }) { artist ->
                    SearchNavigationRow(
                        title = artist.name,
                        subtitle = "Artist · ${FormatUtils.formatTrackCount(artist.trackCount, "local track", "local tracks")}",
                        artworkPath = artist.artworkPath,
                        isCircle = true,
                        onClick = { onOpenArtist(artist.name) }
                    )
                }
            }

            if (showPlaylists && uiState.playlists.isNotEmpty()) {
                items(uiState.playlists, key = { "search_playlist_${it.id}" }) { playlist ->
                    SearchNavigationRow(
                        title = playlist.name,
                        subtitle = "Playlist · ${FormatUtils.formatTrackCount(playlist.trackCount)}",
                        artworkPath = playlist.artworkPath,
                        isCircle = false,
                        onClick = { onOpenPlaylist(playlist.id) }
                    )
                }
            }
        }
    }

    optionsSong?.let { song ->
        SongOptionsSheet(
            song = song,
            onDismiss = { optionsSong = null },
            onToggleLike = { viewModel.toggleLike(song.id) },
            onPlayNext = { viewModel.playNext(song) },
            onAddToQueue = { viewModel.addToQueue(song) },
            onAddToPlaylist = { addToPlaylistSong = song },
            onGoToAlbum = { onOpenAlbum(song.album, song.albumArtist) },
            onGoToArtist = { onOpenArtist(song.artist) }
        )
    }

    addToPlaylistSong?.let { song ->
        AddToPlaylistDialog(
            playlists = uiState.allPlaylists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { playlistId -> viewModel.addSongToPlaylist(playlistId, song.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, song.id) }
        )
    }
}

@Composable
private fun SearchNavigationRow(
    title: String,
    subtitle: String,
    artworkPath: String?,
    isCircle: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        VoltArtwork(
            artworkPath = artworkPath,
            contentDescription = title,
            shape = if (isCircle) CircleShape else VoltShapes.Sm,
            placeholderIcon = if (isCircle) ArtistArtworkPlaceholderIcon() else AlbumArtworkPlaceholderIcon(),
            modifier = Modifier.size(48.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = VoltTypography.titleMd,
                color = VoltColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                color = VoltColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = VoltColors.OnSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
