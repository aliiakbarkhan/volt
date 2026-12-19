package com.volt.music.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.automirrored.outlined.PlaylistPlay
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.volt.music.domain.model.Song
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltDimens
import com.volt.music.ui.theme.VoltShapes
import com.volt.music.ui.theme.VoltTypography
import com.volt.music.ui.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongOptionsSheet(
    song: Song,
    onDismiss: () -> Unit,
    onToggleLike: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onGoToAlbum: (() -> Unit)? = null,
    onGoToArtist: (() -> Unit)? = null,
    onRemoveFromPlaylist: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
            ) {
                VoltArtwork(
                    artworkPath = song.artworkPath,
                    contentDescription = song.title,
                    shape = VoltShapes.Sm,
                    modifier = Modifier.size(48.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = song.title,
                        style = VoltTypography.titleMd,
                        color = VoltColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${song.artist} · ${FormatUtils.formatDuration(song.durationMs)} · ${song.formatLabel}",
                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)
            Spacer(modifier = Modifier.height(VoltDimens.GutterXs))

            SheetActionItem(
                icon = if (song.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                label = if (song.isLiked) "Remove from Liked Songs" else "Add to Liked Songs",
                iconTint = if (song.isLiked) VoltColors.Primary else VoltColors.OnSurface,
                onClick = {
                    onToggleLike()
                    onDismiss()
                }
            )
            SheetActionItem(
                icon = Icons.AutoMirrored.Outlined.PlaylistPlay,
                label = "Play next",
                onClick = {
                    onPlayNext()
                    onDismiss()
                }
            )
            SheetActionItem(
                icon = Icons.AutoMirrored.Outlined.QueueMusic,
                label = "Add to queue",
                onClick = {
                    onAddToQueue()
                    onDismiss()
                }
            )
            SheetActionItem(
                icon = Icons.AutoMirrored.Outlined.PlaylistAdd,
                label = "Add to playlist",
                onClick = {
                    onDismiss()
                    onAddToPlaylist()
                }
            )
            if (onGoToAlbum != null) {
                SheetActionItem(
                    icon = Icons.Outlined.Album,
                    label = "View album · ${song.album}",
                    onClick = {
                        onDismiss()
                        onGoToAlbum()
                    }
                )
            }
            if (onGoToArtist != null) {
                SheetActionItem(
                    icon = Icons.Outlined.Person,
                    label = "View artist · ${song.artist}",
                    onClick = {
                        onDismiss()
                        onGoToArtist()
                    }
                )
            }
            if (onRemoveFromPlaylist != null) {
                SheetActionItem(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Remove from this playlist",
                    onClick = {
                        onRemoveFromPlaylist()
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun SheetActionItem(
    icon: ImageVector,
    label: String,
    iconTint: androidx.compose.ui.graphics.Color = VoltColors.OnSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = VoltDimens.PageMargin, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = VoltTypography.bodyMd,
            color = VoltColors.OnSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
