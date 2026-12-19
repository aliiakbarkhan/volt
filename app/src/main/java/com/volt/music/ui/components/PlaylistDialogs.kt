package com.volt.music.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.volt.music.domain.model.Playlist
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltDimens
import com.volt.music.ui.theme.VoltShapes
import com.volt.music.ui.theme.VoltTypography
import com.volt.music.ui.util.FormatUtils

@Composable
fun CreateOrRenamePlaylistDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VoltColors.SurfaceContainer,
        titleContentColor = VoltColors.OnSurface,
        textContentColor = VoltColors.OnSurface,
        title = {
            Text(text = title, style = VoltTypography.titleLg)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Playlist name",
                        style = VoltTypography.bodyMd,
                        color = VoltColors.OnSurfaceVariant
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VoltColors.Primary,
                    unfocusedBorderColor = VoltColors.Outline,
                    focusedTextColor = VoltColors.OnSurface,
                    unfocusedTextColor = VoltColors.OnSurface,
                    cursorColor = VoltColors.Primary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) {
                        onConfirm(trimmed)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltColors.Primary,
                    contentColor = VoltColors.OnPrimary
                ),
                shape = VoltShapes.Pill
            ) {
                Text(text = confirmLabel, style = VoltTypography.labelMd)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = VoltTypography.labelMd,
                    color = VoltColors.OnSurfaceVariant
                )
            }
        }
    )
}

@Composable
fun AddToPlaylistDialog(
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (Long) -> Unit,
    onCreatePlaylistAndAdd: (String) -> Unit
) {
    var showCreateInput by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VoltColors.SurfaceContainer,
        titleContentColor = VoltColors.OnSurface,
        textContentColor = VoltColors.OnSurface,
        title = {
            Text(text = "Add to playlist", style = VoltTypography.titleLg)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showCreateInput) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "New playlist name",
                                style = VoltTypography.bodyMd,
                                color = VoltColors.OnSurfaceVariant
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltColors.Primary,
                            unfocusedBorderColor = VoltColors.Outline,
                            focusedTextColor = VoltColors.OnSurface,
                            unfocusedTextColor = VoltColors.OnSurface,
                            cursorColor = VoltColors.Primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(VoltDimens.GutterMd))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showCreateInput = false }) {
                            Text("Back", color = VoltColors.OnSurfaceVariant)
                        }
                        Button(
                            onClick = {
                                val trimmed = newName.trim()
                                if (trimmed.isNotEmpty()) {
                                    onCreatePlaylistAndAdd(trimmed)
                                    onDismiss()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltColors.Primary,
                                contentColor = VoltColors.OnPrimary
                            ),
                            shape = VoltShapes.Pill
                        ) {
                            Text("Create & add", style = VoltTypography.labelMd)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCreateInput = true }
                            .padding(vertical = 10.dp),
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
                            text = "New playlist",
                            style = VoltTypography.titleMd,
                            color = VoltColors.Primary
                        )
                    }

                    if (playlists.isEmpty()) {
                        Text(
                            text = "No playlists created yet.",
                            style = VoltTypography.bodySm,
                            color = VoltColors.OnSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                        ) {
                            items(playlists, key = { it.id }) { playlist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectPlaylist(playlist.id)
                                            onDismiss()
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                                ) {
                                    VoltArtwork(
                                        artworkPath = playlist.artworkPath,
                                        contentDescription = playlist.name,
                                        shape = VoltShapes.Sm,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = playlist.name,
                                            style = VoltTypography.titleMd,
                                            color = VoltColors.OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = FormatUtils.formatTrackCount(playlist.trackCount),
                                            style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                                            color = VoltColors.OnSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            if (!showCreateInput) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = VoltColors.OnSurfaceVariant)
                }
            }
        }
    )
}
