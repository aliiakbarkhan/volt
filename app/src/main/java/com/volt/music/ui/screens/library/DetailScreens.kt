package com.volt.music.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.volt.music.domain.model.Song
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
fun AlbumDetailScreen(
    onBack: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    onOpenArtist: (String) -> Unit,
    bottomContentPadding: Dp,
    viewModel: AlbumDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        item(key = "back_bar") {
            DetailBackHeader(title = "", onBack = onBack)
        }

        item(key = "album_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
            ) {
                VoltArtwork(
                    artworkPath = uiState.artworkPath,
                    contentDescription = uiState.albumName,
                    shape = VoltShapes.Md,
                    placeholderIcon = AlbumArtworkPlaceholderIcon(),
                    iconSize = 48.dp,
                    modifier = Modifier.size(200.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = uiState.albumName,
                        style = VoltTypography.headlineMd,
                        color = VoltColors.OnSurface
                    )
                    Text(
                        text = "${uiState.artistName} · ${FormatUtils.formatTrackCount(uiState.songs.size)} · ${FormatUtils.formatDuration(uiState.totalDurationMs)}",
                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurfaceVariant
                    )
                }

                PlayShuffleRow(
                    enabled = uiState.songs.isNotEmpty(),
                    onPlay = { viewModel.playAll(shuffle = false) },
                    onShuffle = { viewModel.playAll(shuffle = true) }
                )
            }
        }

        items(uiState.songs, key = { "alb_song_${it.id}" }) { song ->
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

    optionsSong?.let { song ->
        SongOptionsSheet(
            song = song,
            onDismiss = { optionsSong = null },
            onToggleLike = { viewModel.toggleLike(song.id) },
            onPlayNext = { viewModel.playNext(song) },
            onAddToQueue = { viewModel.addToQueue(song) },
            onAddToPlaylist = { addToPlaylistSong = song },
            onGoToArtist = { onOpenArtist(song.artist) }
        )
    }

    addToPlaylistSong?.let { song ->
        AddToPlaylistDialog(
            playlists = uiState.playlists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { pid -> viewModel.addSongToPlaylist(pid, song.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, song.id) }
        )
    }
}

@Composable
fun ArtistDetailScreen(
    onBack: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    bottomContentPadding: Dp,
    viewModel: ArtistDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        item(key = "back_bar") {
            DetailBackHeader(title = "", onBack = onBack)
        }

        item(key = "artist_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
            ) {
                VoltArtwork(
                    artworkPath = uiState.artworkPath,
                    contentDescription = uiState.artistName,
                    shape = CircleShape,
                    placeholderIcon = ArtistArtworkPlaceholderIcon(),
                    iconSize = 48.dp,
                    modifier = Modifier.size(160.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = uiState.artistName,
                        style = VoltTypography.headlineLg,
                        color = VoltColors.OnSurface
                    )
                    Text(
                        text = "${FormatUtils.formatTrackCount(uiState.albumCount, "album", "albums")} · ${FormatUtils.formatTrackCount(uiState.songs.size)}",
                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurfaceVariant
                    )
                }

                PlayShuffleRow(
                    enabled = uiState.songs.isNotEmpty(),
                    onPlay = { viewModel.playAll(shuffle = false) },
                    onShuffle = { viewModel.playAll(shuffle = true) }
                )
            }
        }

        items(uiState.songs, key = { "art_song_${it.id}" }) { song ->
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

    optionsSong?.let { song ->
        SongOptionsSheet(
            song = song,
            onDismiss = { optionsSong = null },
            onToggleLike = { viewModel.toggleLike(song.id) },
            onPlayNext = { viewModel.playNext(song) },
            onAddToQueue = { viewModel.addToQueue(song) },
            onAddToPlaylist = { addToPlaylistSong = song },
            onGoToAlbum = { onOpenAlbum(song.album, song.albumArtist) }
        )
    }

    addToPlaylistSong?.let { song ->
        AddToPlaylistDialog(
            playlists = uiState.playlists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { pid -> viewModel.addSongToPlaylist(pid, song.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, song.id) }
        )
    }
}

@Composable
fun LikedSongsScreen(
    onBack: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    onOpenArtist: (String) -> Unit,
    bottomContentPadding: Dp,
    viewModel: LikedSongsViewModel = hiltViewModel()
) {
    val stateTriple by viewModel.uiState.collectAsStateWithLifecycle()
    val likedSongs = stateTriple.first
    val playlists = stateTriple.second
    val showFormatBadges = stateTriple.third
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        item(key = "back_bar") {
            DetailBackHeader(title = "", onBack = onBack)
        }

        item(key = "liked_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(VoltShapes.Md)
                            .background(VoltColors.SurfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = VoltColors.Primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Liked Songs",
                            style = VoltTypography.headlineLg,
                            color = VoltColors.OnSurface
                        )
                        Text(
                            text = FormatUtils.formatTrackCount(likedSongs.size),
                            style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                            color = VoltColors.OnSurfaceVariant
                        )
                    }
                }

                PlayShuffleRow(
                    enabled = likedSongs.isNotEmpty(),
                    onPlay = { viewModel.playAll(shuffle = false) },
                    onShuffle = { viewModel.playAll(shuffle = true) }
                )
            }
        }

        if (likedSongs.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = "No liked songs yet. Tap the heart icon on any track to save it here.",
                    style = VoltTypography.bodyMd,
                    color = VoltColors.OnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = VoltDimens.PageMargin, vertical = 24.dp)
                )
            }
        } else {
            items(likedSongs, key = { "liked_${it.id}" }) { song ->
                TrackRow(
                    song = song,
                    isPlayingTrack = playbackState.currentSong?.id == song.id,
                    onClick = { viewModel.playSong(song) },
                    onToggleLike = { viewModel.toggleLike(song.id) },
                    onMoreClick = { optionsSong = song },
                    showFormatBadge = showFormatBadges,
                    modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                )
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
            playlists = playlists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { pid -> viewModel.addSongToPlaylist(pid, song.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, song.id) }
        )
    }
}

@Composable
fun PlaylistDetailScreen(
    onBack: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    onOpenArtist: (String) -> Unit,
    bottomContentPadding: Dp,
    viewModel: PlaylistDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showAddSongsDialog by remember { mutableStateOf(false) }
    var isReorderMode by remember { mutableStateOf(false) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }

    LaunchedEffect(uiState.exists) {
        if (!uiState.exists) onBack()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        item(key = "top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = VoltColors.OnSurface
                    )
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "Playlist options",
                            tint = VoltColors.OnSurface
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = VoltColors.SurfaceContainer
                    ) {
                        DropdownMenuItem(
                            text = { Text("Rename playlist", color = VoltColors.OnSurface) },
                            onClick = {
                                showMenu = false
                                showRenameDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete playlist", color = VoltColors.Primary) },
                            onClick = {
                                showMenu = false
                                viewModel.deletePlaylist()
                                onBack()
                            }
                        )
                    }
                }
            }
        }

        item(key = "playlist_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
                ) {
                    VoltArtwork(
                        artworkPath = uiState.artworkPath,
                        contentDescription = uiState.name,
                        shape = VoltShapes.Md,
                        modifier = Modifier.size(84.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = uiState.name.ifBlank { "Playlist" },
                            style = VoltTypography.headlineMd,
                            color = VoltColors.OnSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${FormatUtils.formatTrackCount(uiState.songs.size)} · ${FormatUtils.formatDuration(uiState.totalDurationMs)}",
                            style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                            color = VoltColors.OnSurfaceVariant
                        )
                    }
                }

                PlayShuffleRow(
                    enabled = uiState.songs.isNotEmpty(),
                    onPlay = { viewModel.playAll(shuffle = false) },
                    onShuffle = { viewModel.playAll(shuffle = true) }
                )

                // Add songs & Reorder controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(VoltShapes.Pill)
                            .background(VoltColors.SurfaceContainer)
                            .clickable { showAddSongsDialog = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = VoltColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Add songs",
                            style = VoltTypography.labelMd,
                            color = VoltColors.OnSurface
                        )
                    }

                    if (uiState.songs.size > 1) {
                        Row(
                            modifier = Modifier
                                .clip(VoltShapes.Pill)
                                .background(if (isReorderMode) VoltColors.Primary else VoltColors.SurfaceContainer)
                                .clickable { isReorderMode = !isReorderMode }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isReorderMode) Icons.Outlined.Check else Icons.Outlined.SwapVert,
                                contentDescription = null,
                                tint = if (isReorderMode) VoltColors.OnPrimary else VoltColors.OnSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isReorderMode) "Done" else "Reorder",
                                style = VoltTypography.labelMd,
                                color = if (isReorderMode) VoltColors.OnPrimary else VoltColors.OnSurface
                            )
                        }
                    }
                }
            }
        }

        if (uiState.songs.isEmpty()) {
            item(key = "empty_playlist") {
                Text(
                    text = "This playlist is empty. Tap \"Add songs\" to build your tracklist.",
                    style = VoltTypography.bodyMd,
                    color = VoltColors.OnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = VoltDimens.PageMargin, vertical = 24.dp)
                )
            }
        } else if (isReorderMode) {
            itemsIndexed(uiState.songs, key = { _, song -> "pl_edit_${song.id}" }) { index, song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VoltDimens.PageMargin, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                ) {
                    VoltArtwork(
                        artworkPath = song.artworkPath,
                        contentDescription = song.title,
                        shape = VoltShapes.Sm,
                        modifier = Modifier.size(44.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = VoltTypography.titleMd,
                            color = VoltColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            style = VoltTypography.bodySm,
                            color = VoltColors.OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { viewModel.moveSong(index, index - 1) },
                        enabled = index > 0,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowUp,
                            contentDescription = "Move up",
                            tint = if (index > 0) VoltColors.OnSurface else VoltColors.Outline
                        )
                    }
                    IconButton(
                        onClick = { viewModel.moveSong(index, index + 1) },
                        enabled = index < uiState.songs.lastIndex,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Move down",
                            tint = if (index < uiState.songs.lastIndex) VoltColors.OnSurface else VoltColors.Outline
                        )
                    }
                    IconButton(
                        onClick = { viewModel.removeSong(song.id) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove song",
                            tint = VoltColors.OnSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.songs, key = { "pl_song_${it.id}" }) { song ->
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
    }

    if (showRenameDialog) {
        CreateOrRenamePlaylistDialog(
            title = "Rename playlist",
            confirmLabel = "Save",
            initialName = uiState.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = viewModel::renamePlaylist
        )
    }

    if (showAddSongsDialog) {
        val existingIds = remember(uiState.songs) { uiState.songs.map { it.id }.toSet() }
        val availableSongs = remember(uiState.allLibrarySongs, existingIds) {
            uiState.allLibrarySongs.filter { it.id !in existingIds }
        }
        AlertDialog(
            onDismissRequest = { showAddSongsDialog = false },
            containerColor = VoltColors.SurfaceContainer,
            titleContentColor = VoltColors.OnSurface,
            title = { Text("Add songs to playlist", style = VoltTypography.titleLg) },
            text = {
                if (availableSongs.isEmpty()) {
                    Text(
                        text = "All songs in your library are already in this playlist.",
                        style = VoltTypography.bodyMd,
                        color = VoltColors.OnSurfaceVariant
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp)) {
                        items(availableSongs, key = { "pick_${it.id}" }) { song ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.addSongToPlaylist(song.id) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                            ) {
                                VoltArtwork(
                                    artworkPath = song.artworkPath,
                                    contentDescription = song.title,
                                    shape = VoltShapes.Sm,
                                    modifier = Modifier.size(40.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = VoltTypography.titleMd,
                                        color = VoltColors.OnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = song.artist,
                                        style = VoltTypography.bodySm,
                                        color = VoltColors.OnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Add",
                                    tint = VoltColors.Primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddSongsDialog = false }) {
                    Text("Done", color = VoltColors.Primary)
                }
            }
        )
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
            onGoToArtist = { onOpenArtist(song.artist) },
            onRemoveFromPlaylist = { viewModel.removeSong(song.id) }
        )
    }

    addToPlaylistSong?.let { song ->
        AddToPlaylistDialog(
            playlists = uiState.allPlaylists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { pid -> viewModel.addSongToOtherPlaylist(pid, song.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, song.id) }
        )
    }
}

@Composable
private fun DetailBackHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = VoltColors.OnSurface
            )
        }
        if (title.isNotEmpty()) {
            Text(
                text = title,
                style = VoltTypography.titleLg,
                color = VoltColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PlayShuffleRow(
    enabled: Boolean,
    onPlay: () -> Unit,
    onShuffle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        Button(
            onClick = onPlay,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = VoltColors.Primary,
                contentColor = VoltColors.OnPrimary,
                disabledContainerColor = VoltColors.SurfaceContainer,
                disabledContentColor = VoltColors.OnSurfaceVariant
            ),
            shape = VoltShapes.Pill,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Play", style = VoltTypography.labelLg)
        }

        Button(
            onClick = onShuffle,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = VoltColors.SurfaceContainer,
                contentColor = VoltColors.OnSurface,
                disabledContainerColor = VoltColors.SurfaceContainer,
                disabledContentColor = VoltColors.OnSurfaceVariant
            ),
            shape = VoltShapes.Pill,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Shuffle,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Shuffle", style = VoltTypography.labelLg)
        }
    }
}
