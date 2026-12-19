package com.volt.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltDimens
import com.volt.music.ui.theme.VoltShapes
import com.volt.music.ui.theme.VoltTypography

@Composable
fun FolderPromptCard(
    onSelectFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(VoltShapes.Md)
            .background(VoltColors.SurfaceContainer)
            .padding(VoltDimens.GutterLg),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Select your music folder",
                    style = VoltTypography.titleLg,
                    color = VoltColors.OnSurface
                )
                Text(
                    text = "Choose a folder on your device to scan MP3, FLAC, WAV, AAC, and OGG tracks offline.",
                    style = VoltTypography.bodySm,
                    color = VoltColors.OnSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(VoltDimens.GutterMd))
            Icon(
                imageVector = Icons.Outlined.Folder,
                contentDescription = null,
                tint = VoltColors.Primary,
                modifier = Modifier.size(28.dp)
            )
        }

        Button(
            onClick = onSelectFolder,
            colors = ButtonDefaults.buttonColors(
                containerColor = VoltColors.Primary,
                contentColor = VoltColors.OnPrimary
            ),
            shape = VoltShapes.Pill,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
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
