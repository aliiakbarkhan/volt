package com.volt.music.ui.screens.nowplaying

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.volt.music.domain.model.RepeatMode
import com.volt.music.domain.model.Song
import com.volt.music.ui.components.AddToPlaylistDialog
import com.volt.music.ui.components.SongOptionsSheet
import com.volt.music.ui.components.VoltArtwork
import com.volt.music.ui.theme.LocalVoltPalette
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltDimens
import com.volt.music.ui.theme.VoltShapes
import com.volt.music.ui.theme.VoltTypography
import com.volt.music.ui.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    onCollapse: () -> Unit,
    onOpenAlbum: (String, String) -> Unit,
    onOpenArtist: (String) -> Unit,
    viewModel: NowPlayingViewModel = hiltViewModel()
) {
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    val song = playbackState.currentSong
    var showQueueSheet by remember { mutableStateOf(false) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }

    var isSeeking by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableFloatStateOf(0f) }

    val displayedFraction = if (isSeeking) seekFraction else playbackState.progressFraction
    val displayedElapsedMs = if (isSeeking) {
        (seekFraction * playbackState.durationMs).toLong()
    } else {
        playbackState.positionMs
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = VoltDimens.PageMargin, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Contextual Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onCollapse,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Collapse Now Playing",
                    tint = VoltColors.OnSurface,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PLAYING FROM",
                    style = VoltTypography.labelSm.copy(letterSpacing = 0.8.sp),
                    color = VoltColors.OnSurfaceVariant
                )
                Text(
                    text = playbackState.sourceLabel.ifBlank { song?.folderPath ?: "Local Library" },
                    style = VoltTypography.labelMd,
                    color = VoltColors.OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            IconButton(
                onClick = { if (song != null) showOptionsSheet = true },
                enabled = song != null,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "Track options",
                    tint = VoltColors.OnSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        if (song == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No track selected.\nChoose a song from your library to start listening.",
                    style = VoltTypography.bodyMd,
                    color = VoltColors.OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                // Error banner if playback failed on a moved/corrupt file
                playbackState.errorMessage?.let { err ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = VoltDimens.GutterMd)
                            .clip(VoltShapes.Default)
                            .background(VoltColors.SurfaceContainer)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = err,
                            style = VoltTypography.bodySm,
                            color = VoltColors.Primary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = viewModel::clearError,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Dismiss error",
                                tint = VoltColors.OnSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Large Centered Square Album Artwork
                VoltArtwork(
                    artworkPath = song.artworkPath,
                    contentDescription = "${song.title} album artwork",
                    shape = VoltShapes.Md,
                    iconSize = 64.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )

                Spacer(modifier = Modifier.height(VoltDimens.GutterXl))

                // Track Title, Artist & Favorite
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = VoltDimens.GutterMd),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = song.title,
                            style = VoltTypography.headlineMd,
                            color = VoltColors.Primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            style = VoltTypography.bodyMd,
                            color = VoltColors.OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable {
                                onCollapse()
                                onOpenArtist(song.artist)
                            }
                        )
                    }

                    IconButton(
                        onClick = viewModel::toggleLikeCurrent,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (song.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (song.isLiked) "Remove from favorites" else "Add to favorites",
                            tint = if (song.isLiked) VoltColors.Primary else VoltColors.OnSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(VoltDimens.GutterLg))

                // Yellow Playback Progress Bar
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = displayedFraction.coerceIn(0f, 1f),
                        onValueChange = { fraction ->
                            isSeeking = true
                            seekFraction = fraction
                        },
                        onValueChangeFinished = {
                            val targetMs = (seekFraction * playbackState.durationMs).toLong()
                            viewModel.seekTo(targetMs)
                            isSeeking = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = VoltColors.Primary,
                            activeTrackColor = VoltColors.Primary,
                            inactiveTrackColor = VoltColors.Outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = FormatUtils.formatDuration(displayedElapsedMs),
                            style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                            color = VoltColors.OnSurfaceVariant
                        )
                        Text(
                            text = FormatUtils.formatDuration(playbackState.durationMs),
                            style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                            color = VoltColors.OnSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(VoltDimens.GutterLg))

                // Transport Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = viewModel::toggleShuffle,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shuffle,
                            contentDescription = "Toggle shuffle",
                            tint = if (playbackState.shuffleEnabled) VoltColors.Primary else VoltColors.OnSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = viewModel::skipPrevious,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = VoltColors.OnSurface,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(VoltColors.Primary)
                            .clickable(onClick = viewModel::togglePlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (playbackState.isPlaying) "Pause playback" else "Resume playback",
                            tint = VoltColors.OnPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    IconButton(
                        onClick = viewModel::skipNext,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next track",
                            tint = VoltColors.OnSurface,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    IconButton(
                        onClick = viewModel::cycleRepeatMode,
                        modifier = Modifier.size(42.dp)
                    ) {
                        val repeatIcon = if (playbackState.repeatMode == RepeatMode.ONE) {
                            Icons.Outlined.RepeatOne
                        } else {
                            Icons.Outlined.Repeat
                        }
                        val repeatTint = if (playbackState.repeatMode == RepeatMode.OFF) {
                            VoltColors.OnSurfaceVariant
                        } else {
                            VoltColors.Primary
                        }
                        Icon(
                            imageVector = repeatIcon,
                            contentDescription = "Cycle repeat mode",
                            tint = repeatTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Bottom Queue & Audio Format Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = VoltDimens.GutterSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = song?.audioSpecLabel ?: "Offline",
                style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                color = VoltColors.OnSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .clip(VoltShapes.Pill)
                    .background(VoltColors.SurfaceContainer)
                    .clickable { showQueueSheet = true }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.QueueMusic,
                    contentDescription = null,
                    tint = VoltColors.OnSurface,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Queue (${playbackState.queue.size})",
                    style = VoltTypography.labelMd.copy(fontFeatureSettings = "tnum"),
                    color = VoltColors.OnSurface
                )
            }
        }
    }

    if (showQueueSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = sheetState,
            containerColor = VoltColors.SurfaceContainer,
            contentColor = VoltColors.OnSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = VoltDimens.GutterLg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VoltDimens.PageMargin, vertical = VoltDimens.GutterMd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Playing Queue",
                        style = VoltTypography.titleLg,
                        color = VoltColors.OnSurface
                    )
                    Text(
                        text = FormatUtils.formatTrackCount(playbackState.queue.size),
                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurfaceVariant
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)

                if (playbackState.queue.isEmpty()) {
                    Text(
                        text = "Queue is empty.",
                        style = VoltTypography.bodyMd,
                        color = VoltColors.OnSurfaceVariant,
                        modifier = Modifier.padding(VoltDimens.PageMargin)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                    ) {
                        itemsIndexed(
                            items = playbackState.queue,
                            key = { idx, item -> "q_${idx}_${item.id}" }
                        ) { index, item ->
                            val isCurrent = index == playbackState.currentIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.jumpToQueueIndex(index) }
                                    .padding(horizontal = VoltDimens.PageMargin, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                            ) {
                                VoltArtwork(
                                    artworkPath = item.artworkPath,
                                    contentDescription = item.title,
                                    shape = VoltShapes.Sm,
                                    modifier = Modifier.size(42.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = VoltTypography.titleMd,
                                        color = if (isCurrent) VoltColors.Primary else VoltColors.OnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.artist} · ${FormatUtils.formatDuration(item.durationMs)}",
                                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                                        color = VoltColors.OnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.moveQueueItem(index, index - 1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.KeyboardArrowUp,
                                        contentDescription = "Move up",
                                        tint = if (index > 0) VoltColors.OnSurfaceVariant else VoltColors.Outline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.moveQueueItem(index, index + 1) },
                                    enabled = index < playbackState.queue.lastIndex,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.KeyboardArrowDown,
                                        contentDescription = "Move down",
                                        tint = if (index < playbackState.queue.lastIndex) VoltColors.OnSurfaceVariant else VoltColors.Outline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.removeFromQueue(index) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove from queue",
                                        tint = VoltColors.OnSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOptionsSheet && song != null) {
        SongOptionsSheet(
            song = song,
            onDismiss = { showOptionsSheet = false },
            onToggleLike = { viewModel.toggleLike(song.id) },
            onPlayNext = { viewModel.playNext(song) },
            onAddToQueue = { viewModel.addToQueue(song) },
            onAddToPlaylist = { addToPlaylistSong = song },
            onGoToAlbum = {
                onCollapse()
                onOpenAlbum(song.album, song.albumArtist)
            },
            onGoToArtist = {
                onCollapse()
                onOpenArtist(song.artist)
            }
        )
    }

    addToPlaylistSong?.let { target ->
        AddToPlaylistDialog(
            playlists = playlists,
            onDismiss = { addToPlaylistSong = null },
            onSelectPlaylist = { pid -> viewModel.addSongToPlaylist(pid, target.id) },
            onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAdd(name, target.id) }
        )
    }
}
