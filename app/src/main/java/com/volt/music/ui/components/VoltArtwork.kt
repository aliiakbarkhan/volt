package com.volt.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltShapes
import java.io.File

@Composable
fun VoltArtwork(
    artworkPath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = VoltShapes.Sm,
    placeholderIcon: ImageVector = Icons.Outlined.MusicNote,
    iconSize: Dp = 22.dp
) {
    val file = remember(artworkPath) {
        artworkPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(VoltColors.SurfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = placeholderIcon,
            contentDescription = null,
            tint = VoltColors.OnSurfaceVariant,
            modifier = Modifier.size(iconSize)
        )
        if (file != null) {
            AsyncImage(
                model = file,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun AlbumArtworkPlaceholderIcon(): ImageVector = Icons.Outlined.Album

@Composable
fun ArtistArtworkPlaceholderIcon(): ImageVector = Icons.Outlined.Person
