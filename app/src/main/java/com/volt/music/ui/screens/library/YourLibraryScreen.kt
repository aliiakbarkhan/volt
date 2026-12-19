package com.volt.music.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.Song
import com.volt.music.domain.model.SortOrder
import com.volt.music.ui.components.AddToPlaylistDialog
import com.volt.music.ui.components.AlbumArtworkPlaceholderIcon
import com.volt.music.ui.components.ArtistArtworkPlaceholderIcon
import com.volt.music.ui.components.CreateOrRenamePlaylistDialog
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
fun YourLibraryScreen(
    onOpenFolderPicker: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onOpenLikedSongs: () -> Unit,
    bottomContentPadding: Dp,
    viewModel: YourLibraryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var showSortMenu by remember { mutableStateOf(false) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var renamingPlaylist by remember { mutableStateOf<Playlist?>(null) }
    var playlistMenuTargetId by remember { mutableStateOf<Long?>(null) }

    val countLabel = when (uiState.activeTab) {
        LibraryTab.SONGS -> FormatUtils.formatTrackCount(uiState.songs.size, "song", "songs")
        LibraryTab.ALBUMS -> FormatUtils.formatTrackCount(uiState.albums.size, "album", "albums")
        LibraryTab.ARTISTS -> FormatUtils.formatTrackCount(uiState.artists.size, "artist", "artists")
        LibraryTab.PLAYLISTS -> FormatUtils.formatTrackCount(uiState.playlists.size + 1, "playlist", "playlists")
        LibraryTab.LIKED -> FormatUtils.formatTrackCount(uiState.likedSongs.size, "liked song", "liked songs")
        LibraryTab.RECENTLY_ADDED -> FormatUtils.formatTrackCount(uiState.recentlyAddedSongs.size, "recent track", "recent tracks")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 20.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        // Header
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Your Library",
                    style = VoltTypography.headlineLg,
                    color = VoltColors.OnSurface
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(VoltColors.SurfaceContainer)
                        .clickable(onClick = onOpenFolderPicker),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CreateNewFolder,
                        contentDescription = "Select music folder",
                        tint = VoltColors.OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Music Folder & Scanner Card
        item(key = "folder_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin)
                    .clip(VoltShapes.Md)
                    .background(VoltColors.SurfaceContainer)
                    .padding(VoltDimens.GutterLg),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Music folder",
                            style = VoltTypography.titleMd,
                            color = VoltColors.OnSurface
                        )
                        Text(
                            text = uiState.selectedFolder?.displayName ?: "No folder selected",
                            style = VoltTypography.bodySm,
                            color = VoltColors.OnSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(VoltDimens.GutterMd))
                    Icon(
                        imageVector = Icons.Outlined.Folder,
                        contentDescription = null,
                        tint = VoltColors.Primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                val statusText = when {
                    uiState.scanState.isScanning ->
                        "Scanning · ${uiState.scanState.scannedCount} files checked (${uiState.scanState.currentFile})"
                    uiState.scanState.errorMessage != null ->
                        uiState.scanState.errorMessage!!
                    uiState.selectedFolder != null ->
                        "${FormatUtils.formatTrackCount(uiState.songs.size)} organized · ${FormatUtils.formatScanTimestamp(uiState.selectedFolder?.lastScannedAtMs)}"
                    else ->
                        "Select a folder with MP3, FLAC, WAV, AAC, or OGG files"
                }

                Text(
                    text = statusText,
                    style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                    color = if (uiState.scanState.errorMessage != null) VoltColors.Primary else VoltColors.OnSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (uiState.scanState.isScanning) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(VoltShapes.Pill),
                        color = VoltColors.Primary,
                        trackColor = VoltColors.Outline
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                ) {
                    if (uiState.selectedFolder != null) {
                        Button(
                            onClick = viewModel::rescanFolder,
                            enabled = !uiState.scanState.isScanning,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltColors.Primary,
                                contentColor = VoltColors.OnPrimary,
                                disabledContainerColor = VoltColors.Outline,
                                disabledContentColor = VoltColors.OnSurfaceVariant
                            ),
                            shape = VoltShapes.Pill,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.scanState.isScanning) "Scanning..." else "Scan folder",
                                style = VoltTypography.labelMd
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(VoltShapes.Pill)
                                .background(palette.background)
                                .clickable(enabled = !uiState.scanState.isScanning, onClick = onOpenFolderPicker)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Change",
                                style = VoltTypography.labelMd,
                                color = VoltColors.OnSurface
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        TextButton(
                            onClick = viewModel::removeFolder,
                            enabled = !uiState.scanState.isScanning
                        ) {
                            Text(
                                text = "Remove",
                                style = VoltTypography.labelMd,
                                color = VoltColors.OnSurfaceVariant
                            )
                        }
                    } else {
                        Button(
                            onClick = onOpenFolderPicker,
                            enabled = !uiState.scanState.isScanning,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltColors.Primary,
                                contentColor = VoltColors.OnPrimary
                            ),
                            shape = VoltShapes.Pill,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Select Music Folder",
                                style = VoltTypography.labelMd
                            )
                        }
                    }
                }
            }
        }

        // Category Chips
        item(key = "category_tabs") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = VoltDimens.PageMargin),
                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                items(LibraryTab.entries, key = { it.name }) { tab ->
                    val selected = uiState.activeTab == tab
                    Box(
                        modifier = Modifier
                            .clip(VoltShapes.Pill)
                            .background(if (selected) VoltColors.Primary else VoltColors.SurfaceContainer)
                            .clickable { viewModel.selectTab(tab) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tab.label,
                            style = VoltTypography.labelMd,
                            color = if (selected) VoltColors.OnPrimary else VoltColors.OnSurface
                        )
                    }
                }
            }
        }

        // Count & Sort row
        item(key = "count_sort_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = countLabel,
                    style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                    color = VoltColors.OnSurfaceVariant
                )

                if (uiState.activeTab == LibraryTab.SONGS) {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(VoltShapes.Sm)
                                .clickable { showSortMenu = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapVert,
                                contentDescription = "Sort songs",
                                tint = VoltColors.OnSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.sortOrder.label,
                                style = VoltTypography.labelMd,
                                color = VoltColors.OnSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            containerColor = VoltColors.SurfaceContainer
                        ) {
                            SortOrder.entries.forEach { order ->
                                val isCurrent = uiState.sortOrder == order
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = order.label,
                                            style = VoltTypography.bodyMd,
                                            color = if (isCurrent) VoltColors.Primary else VoltColors.OnSurface
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSortOrder(order)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tab Panels
        when (uiState.activeTab) {
            LibraryTab.SONGS -> {
                if (uiState.songs.isEmpty()) {
                    item(key = "songs_empty") {
                        EmptyLibraryMessage("No songs in library yet. Select your music folder above to scan.")
                    }
                } else {
                    items(uiState.songs, key = { "lib_song_${it.id}" }) { song ->
                        TrackRow(
                            song = song,
                            isPlayingTrack = playbackState.currentSong?.id == song.id,
                            onClick = { viewModel.playSong(song, uiState.songs, "All Songs") },
                            onToggleLike = { viewModel.toggleLike(song.id) },
                            onMoreClick = { optionsSong = song },
                            showFormatBadge = uiState.showFormatBadges,
                            modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                        )
                    }
                }
            }

            LibraryTab.LIKED -> {
                if (uiState.likedSongs.isEmpty()) {
                    item(key = "liked_empty") {
                        EmptyLibraryMessage("Tap the heart icon on any song to save it to Liked Songs.")
                    }
                } else {
                    items(uiState.likedSongs, key = { "lib_liked_${it.id}" }) { song ->
                        TrackRow(
                            song = song,
                            isPlayingTrack = playbackState.currentSong?.id == song.id,
                            onClick = { viewModel.playSong(song, uiState.likedSongs, "Liked Songs") },
                            onToggleLike = { viewModel.toggleLike(song.id) },
                            onMoreClick = { optionsSong = song },
                            showFormatBadge = uiState.showFormatBadges,
                            modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                        )
                    }
                }
            }

            LibraryTab.RECENTLY_ADDED -> {
                if (uiState.recentlyAddedSongs.isEmpty()) {
                    item(key = "recent_added_empty") {
                        EmptyLibraryMessage("Recently added songs will appear here after scanning.")
                    }
                } else {
                    items(uiState.recentlyAddedSongs, key = { "lib_recent_${it.id}" }) { song ->
                        TrackRow(
                            song = song,
                            isPlayingTrack = playbackState.currentSong?.id == song.id,
                            onClick = { viewModel.playSong(song, uiState.recentlyAddedSongs, "Recently Added") },
                            onToggleLike = { viewModel.toggleLike(song.id) },
                            onMoreClick = { optionsSong = song },
                            showFormatBadge = uiState.showFormatBadges,
                            modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                        )
                    }
                }
            }

            LibraryTab.ALBUMS -> {
                if (uiState.albums.isEmpty()) {
                    item(key = "albums_empty") {
                        EmptyLibraryMessage("No albums discovered yet.")
                    }
                } else {
                    val albumRows = uiState.albums.chunked(2)
                    items(
                        items = albumRows,
                        key = { row -> row.joinToString("|") { "${it.name}_${it.artist}" } }
                    ) { rowAlbums ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = VoltDimens.PageMargin),
                            horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
                        ) {
                            rowAlbums.forEach { album ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onOpenAlbum(album.name, album.artist) },
                                    verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                                ) {
                                    VoltArtwork(
                                        artworkPath = album.artworkPath,
                                        contentDescription = album.name,
                                        shape = VoltShapes.Default,
                                        placeholderIcon = AlbumArtworkPlaceholderIcon(),
                                        iconSize = 36.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = album.name,
                                            style = VoltTypography.titleMd,
                                            color = VoltColors.OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${album.artist} · ${FormatUtils.formatTrackCount(album.trackCount)}",
                                            style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                                            color = VoltColors.OnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (rowAlbums.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            LibraryTab.ARTISTS -> {
                if (uiState.artists.isEmpty()) {
                    item(key = "artists_empty") {
                        EmptyLibraryMessage("No artists discovered yet.")
                    }
                } else {
                    items(uiState.artists, key = { "artist_${it.name}" }) { artist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenArtist(artist.name) }
                                .padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                        ) {
                            VoltArtwork(
                                artworkPath = artist.artworkPath,
                                contentDescription = artist.name,
                                shape = CircleShape,
                                placeholderIcon = ArtistArtworkPlaceholderIcon(),
                                modifier = Modifier.size(48.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = artist.name,
                                    style = VoltTypography.titleMd,
                                    color = VoltColors.OnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${FormatUtils.formatTrackCount(artist.albumCount, "album", "albums")} · ${FormatUtils.formatTrackCount(artist.trackCount)}",
                                    style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                                    color = VoltColors.OnSurfaceVariant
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
                }
            }

            LibraryTab.PLAYLISTS -> {
                item(key = "create_playlist_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = VoltDimens.PageMargin)
                            .clip(VoltShapes.Default)
                            .background(VoltColors.SurfaceContainer)
                            .clickable { showCreatePlaylistDialog = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = VoltColors.Primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Create playlist",
                            style = VoltTypography.titleMd,
                            color = VoltColors.Primary
                        )
                    }
                }

                item(key = "liked_songs_playlist") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenLikedSongs)
                            .padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(VoltShapes.Sm)
                                .background(VoltColors.SurfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = VoltColors.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Liked Songs",
                                style = VoltTypography.titleMd,
                                color = VoltColors.OnSurface
                            )
                            Text(
                                text = "Playlist · ${FormatUtils.formatTrackCount(uiState.likedSongs.size)}",
                                style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                                color = VoltColors.OnSurfaceVariant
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

                items(uiState.playlists, key = { "playlist_${it.id}" }) { playlist ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPlaylist(playlist.id) }
                            .padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                    ) {
                        VoltArtwork(
                            artworkPath = playlist.artworkPath,
                            contentDescription = playlist.name,
                            shape = VoltShapes.Sm,
                            modifier = Modifier.size(48.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = playlist.name,
                                style = VoltTypography.titleMd,
                                color = VoltColors.OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Playlist · ${FormatUtils.formatTrackCount(playlist.trackCount)}",
                                style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                                color = VoltColors.OnSurfaceVariant
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { playlistMenuTargetId = playlist.id },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "Options for ${playlist.name}",
                                    tint = VoltColors.OnSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = playlistMenuTargetId == playlist.id,
                                onDismissRequest = { playlistMenuTargetId = null },
                                containerColor = VoltColors.SurfaceContainer
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Rename", color = VoltColors.OnSurface) },
                                    onClick = {
                                        playlistMenuTargetId = null
                                        renamingPlaylist = playlist
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete", color = VoltColors.Primary) },
                                    onClick = {
                                        playlistMenuTargetId = null
                                        viewModel.deletePlaylist(playlist.id)
                                    }
                                )
                            }
                        }
                    }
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
            playlists = uiState.playlists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { playlistId -> viewModel.addSongToPlaylist(playlistId, song.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, song.id) }
        )
    }

    if (showCreatePlaylistDialog) {
        CreateOrRenamePlaylistDialog(
            title = "Create playlist",
            confirmLabel = "Create",
            onDismiss = { showCreatePlaylistDialog = false },
            onConfirm = viewModel::createPlaylist
        )
    }

    renamingPlaylist?.let { playlist ->
        CreateOrRenamePlaylistDialog(
            title = "Rename playlist",
            confirmLabel = "Save",
            initialName = playlist.name,
            onDismiss = { renamingPlaylist = null },
            onConfirm = { newName -> viewModel.renamePlaylist(playlist.id, newName) }
        )
    }
}

@Composable
private fun EmptyLibraryMessage(message: String) {
    Text(
        text = message,
        style = VoltTypography.bodyMd,
        color = VoltColors.OnSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = VoltDimens.PageMargin, vertical = 32.dp)
    )
}
