package com.volt.music.ui.screens.home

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
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.volt.music.domain.model.Album
import com.volt.music.domain.model.Playlist
import com.volt.music.domain.model.Song
import com.volt.music.ui.components.AddToPlaylistDialog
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

private data class QuickTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val artworkPath: String?,
    val isPlayingNow: Boolean,
    val isLikedTile: Boolean = false,
    val onClick: () -> Unit
)

private sealed interface FeaturedCardItem {
    data class AlbumItem(val album: Album) : FeaturedCardItem
    data class PlaylistItem(val playlist: Playlist) : FeaturedCardItem
}

@Composable
fun HomeScreen(
    onOpenFolderPicker: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLikedSongs: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onSeeAllLibrary: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }

    val quickTiles = remember(uiState, playbackState.currentSong) {
        buildList {
            if (uiState.allSongs.isNotEmpty()) {
                add(
                    QuickTile(
                        id = "liked_shortcut",
                        title = "Liked Songs",
                        subtitle = "${uiState.likedCount} favorites",
                        artworkPath = null,
                        isPlayingNow = false,
                        isLikedTile = true,
                        onClick = onOpenLikedSongs
                    )
                )
            }
            for (song in uiState.recentSongs) {
                if (size >= 4) break
                val isCurrent = playbackState.currentSong?.id == song.id
                add(
                    QuickTile(
                        id = "song_${song.id}",
                        title = song.title,
                        subtitle = if (isCurrent && playbackState.isPlaying) "Playing" else song.artist,
                        artworkPath = song.artworkPath,
                        isPlayingNow = isCurrent,
                        onClick = { viewModel.playSong(song, uiState.recentSongs, "Recently Played") }
                    )
                )
            }
            if (size < 4) {
                for (album in uiState.recentAlbums) {
                    if (size >= 4) break
                    add(
                        QuickTile(
                            id = "album_${album.name}_${album.artist}",
                            title = album.name,
                            subtitle = "Album",
                            artworkPath = album.artworkPath,
                            isPlayingNow = false,
                            onClick = { onOpenAlbum(album.name, album.artist) }
                        )
                    )
                }
            }
        }
    }

    val featuredCards = remember(uiState.recentPlaylists, uiState.recentAlbums) {
        buildList {
            uiState.recentPlaylists.take(4).forEach { add(FeaturedCardItem.PlaylistItem(it)) }
            uiState.recentAlbums.take(8).forEach { add(FeaturedCardItem.AlbumItem(it)) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 20.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.SectionGap)
    ) {
        // Header
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = FormatUtils.timeOfDayGreeting(),
                        style = VoltTypography.headlineLg,
                        color = VoltColors.OnSurface
                    )
                    Text(
                        text = "${FormatUtils.formatNumber(uiState.stats.totalSongs)} local tracks · Offline",
                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(VoltColors.SurfaceContainer)
                        .clickable(onClick = onOpenProfile),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bolt,
                        contentDescription = "Open Profile and Settings",
                        tint = VoltColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Scanning progress banner
        if (uiState.scanState.isScanning) {
            item(key = "scan_banner") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VoltDimens.PageMargin)
                        .clip(VoltShapes.Md)
                        .background(VoltColors.SurfaceContainer)
                        .padding(VoltDimens.GutterLg),
                    verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                ) {
                    Text(
                        text = "Scanning music folder · ${uiState.scanState.scannedCount} files",
                        style = VoltTypography.labelLg.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurface
                    )
                    if (uiState.scanState.currentFile.isNotBlank()) {
                        Text(
                            text = uiState.scanState.currentFile,
                            style = VoltTypography.bodySm,
                            color = VoltColors.OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(VoltShapes.Pill),
                        color = VoltColors.Primary,
                        trackColor = VoltColors.Outline
                    )
                }
            }
        }

        // Onboarding prompt when no folder selected / library empty
        if (uiState.selectedFolder == null && uiState.allSongs.isEmpty() && !uiState.scanState.isScanning) {
            item(key = "folder_prompt") {
                FolderPromptCard(
                    onSelectFolder = onOpenFolderPicker,
                    modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                )
            }
        } else if (uiState.selectedFolder != null && uiState.allSongs.isEmpty() && !uiState.scanState.isScanning) {
            item(key = "empty_folder_notice") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VoltDimens.PageMargin)
                        .clip(VoltShapes.Md)
                        .background(VoltColors.SurfaceContainer)
                        .padding(VoltDimens.GutterLg),
                    verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                ) {
                    Text(
                        text = "No supported audio files found",
                        style = VoltTypography.titleMd,
                        color = VoltColors.OnSurface
                    )
                    Text(
                        text = "Volt supports MP3, FLAC, WAV, AAC, M4A, and OGG. Choose a folder containing your music.",
                        style = VoltTypography.bodySm,
                        color = VoltColors.OnSurfaceVariant
                    )
                }
            }
        }

        // Section 1: Recently played 2-column compact grid
        if (quickTiles.isNotEmpty()) {
            item(key = "recently_played_grid") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VoltDimens.PageMargin),
                    verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                ) {
                    Text(
                        text = "Recently played",
                        style = VoltTypography.titleLg,
                        color = VoltColors.OnSurface
                    )

                    val rows = quickTiles.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)) {
                        rows.forEach { rowTiles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                            ) {
                                rowTiles.forEach { tile ->
                                    QuickPlayTile(
                                        tile = tile,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowTiles.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Albums & playlists carousel
        if (featuredCards.isNotEmpty()) {
            item(key = "albums_playlists") {
                Column(verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = VoltDimens.PageMargin),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Albums & playlists",
                            style = VoltTypography.titleLg,
                            color = VoltColors.OnSurface
                        )
                        Text(
                            text = "See all",
                            style = VoltTypography.labelMd,
                            color = VoltColors.OnSurfaceVariant,
                            modifier = Modifier.clickable(onClick = onSeeAllLibrary)
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = VoltDimens.PageMargin),
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
                    ) {
                        items(
                            items = featuredCards,
                            key = {
                                when (it) {
                                    is FeaturedCardItem.AlbumItem -> "alb_${it.album.name}_${it.album.artist}"
                                    is FeaturedCardItem.PlaylistItem -> "pl_${it.playlist.id}"
                                }
                            }
                        ) { card ->
                            when (card) {
                                is FeaturedCardItem.AlbumItem -> {
                                    SquareMediaCard(
                                        title = card.album.name,
                                        subtitle = "${card.album.artist} · ${FormatUtils.formatTrackCount(card.album.trackCount)}",
                                        artworkPath = card.album.artworkPath,
                                        onClick = { onOpenAlbum(card.album.name, card.album.artist) }
                                    )
                                }
                                is FeaturedCardItem.PlaylistItem -> {
                                    SquareMediaCard(
                                        title = card.playlist.name,
                                        subtitle = "Playlist · ${FormatUtils.formatTrackCount(card.playlist.trackCount)}",
                                        artworkPath = card.playlist.artworkPath,
                                        onClick = { onOpenPlaylist(card.playlist.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Recently added
        if (uiState.recentlyAddedSongs.isNotEmpty()) {
            item(key = "recently_added") {
                Column(verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)) {
                    Text(
                        text = "Recently added",
                        style = VoltTypography.titleLg,
                        color = VoltColors.OnSurface,
                        modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = VoltDimens.PageMargin),
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
                    ) {
                        items(uiState.recentlyAddedSongs, key = { "recent_add_${it.id}" }) { song ->
                            SquareMediaCard(
                                title = song.title,
                                subtitle = "${song.artist} · ${FormatUtils.formatDuration(song.durationMs)}",
                                artworkPath = song.artworkPath,
                                isActive = playbackState.currentSong?.id == song.id,
                                onClick = {
                                    viewModel.playSong(song, uiState.recentlyAddedSongs, "Recently Added")
                                }
                            )
                        }
                    }
                }
            }
        }

        // Section 4: Jump back in (Recently played songs)
        if (uiState.recentSongs.isNotEmpty()) {
            item(key = "jump_back_in_header") {
                Text(
                    text = "Jump back in",
                    style = VoltTypography.titleLg,
                    color = VoltColors.OnSurface,
                    modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
                )
            }

            items(uiState.recentSongs.take(8), key = { "jump_${it.id}" }) { song ->
                TrackRow(
                    song = song,
                    isPlayingTrack = playbackState.currentSong?.id == song.id,
                    onClick = { viewModel.playSong(song, uiState.recentSongs, "Jump Back In") },
                    onToggleLike = { viewModel.toggleLike(song.id) },
                    onMoreClick = { optionsSong = song },
                    showFormatBadge = false,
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
            playlists = uiState.allPlaylists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { playlistId -> viewModel.addSongToPlaylist(playlistId, song.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, song.id) }
        )
    }
}

@Composable
private fun QuickPlayTile(
    tile: QuickTile,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(VoltShapes.Default)
            .background(VoltColors.SurfaceContainer)
            .clickable(onClick = tile.onClick)
            .padding(end = VoltDimens.GutterSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        if (tile.isLikedTile) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(VoltColors.Outline),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = VoltColors.Primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            VoltArtwork(
                artworkPath = tile.artworkPath,
                contentDescription = tile.title,
                shape = VoltShapes.Sm,
                modifier = Modifier.size(56.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = tile.title,
                style = VoltTypography.labelMd,
                color = if (tile.isPlayingNow) VoltColors.Primary else VoltColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tile.subtitle,
                style = VoltTypography.bodySm,
                color = VoltColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SquareMediaCard(
    title: String,
    subtitle: String,
    artworkPath: String?,
    onClick: () -> Unit,
    isActive: Boolean = false
) {
    Column(
        modifier = Modifier
            .width(144.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
    ) {
        VoltArtwork(
            artworkPath = artworkPath,
            contentDescription = title,
            shape = VoltShapes.Default,
            modifier = Modifier.size(144.dp),
            iconSize = 36.dp
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = VoltTypography.titleMd,
                color = if (isActive) VoltColors.Primary else VoltColors.OnSurface,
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
    }
}
