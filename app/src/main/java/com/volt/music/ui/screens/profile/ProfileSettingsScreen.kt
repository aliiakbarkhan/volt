package com.volt.music.ui.screens.profile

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.volt.music.BuildConfig
import com.volt.music.playback.EqualizerPresets
import com.volt.music.ui.theme.LocalVoltPalette
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltDimens
import com.volt.music.ui.theme.VoltShapes
import com.volt.music.ui.theme.VoltTypography
import com.volt.music.ui.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(
    onOpenFolderPicker: () -> Unit,
    bottomContentPadding: Dp,
    viewModel: ProfileSettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalVoltPalette.current

    var showEditNameDialog by remember { mutableStateOf(false) }
    var showEqualizerSheet by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val settings = uiState.settings
    val eqLabel = if (settings.equalizerEnabled) {
        EqualizerPresets.presetNames.getOrElse(settings.equalizerPresetIndex) { "Flat" }
    } else {
        "Off"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 20.dp, bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterXl)
    ) {
        // Header
        item(key = "header") {
            Text(
                text = "Profile & Settings",
                style = VoltTypography.headlineLg,
                color = VoltColors.OnSurface,
                modifier = Modifier.padding(horizontal = VoltDimens.PageMargin)
            )
        }

        // Local User Profile Row
        item(key = "profile_section") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterLg)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(VoltColors.SurfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bolt,
                        contentDescription = null,
                        tint = VoltColors.Primary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = settings.profileName,
                        style = VoltTypography.titleLg,
                        color = VoltColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Personal offline library · Local device",
                        style = VoltTypography.bodySm,
                        color = VoltColors.OnSurfaceVariant
                    )
                }

                IconButton(onClick = { showEditNameDialog = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit local profile name",
                        tint = VoltColors.OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Music Library Statistics
        item(key = "library_stats") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                Text(
                    text = "Library overview",
                    style = VoltTypography.labelMd,
                    color = VoltColors.OnSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                ) {
                    StatCard(
                        value = FormatUtils.formatNumber(uiState.stats.totalSongs),
                        label = "Songs",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = FormatUtils.formatNumber(uiState.stats.totalAlbums),
                        label = "Albums",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = FormatUtils.formatNumber(uiState.stats.totalArtists),
                        label = "Artists",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(VoltShapes.Md)
                        .background(VoltColors.SurfaceContainer)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total audio size · ${FormatUtils.formatStorageSize(uiState.stats.totalSizeBytes)}",
                        style = VoltTypography.bodySm.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurfaceVariant
                    )
                    Text(
                        text = FormatUtils.formatDuration(uiState.stats.totalDurationMs),
                        style = VoltTypography.labelMd.copy(fontFeatureSettings = "tnum"),
                        color = VoltColors.OnSurface
                    )
                }
            }
        }

        // Selected Music Folder
        item(key = "selected_folder") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                Text(
                    text = "Selected music folder",
                    style = VoltTypography.labelMd,
                    color = VoltColors.OnSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(VoltShapes.Md)
                        .background(VoltColors.SurfaceContainer)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = VoltColors.Primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.selectedFolder?.displayName ?: "No folder selected",
                                style = VoltTypography.titleMd,
                                color = VoltColors.OnSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (uiState.scanState.isScanning) {
                                    "Scanning · ${uiState.scanState.scannedCount} files"
                                } else {
                                    FormatUtils.formatScanTimestamp(uiState.selectedFolder?.lastScannedAtMs)
                                },
                                style = VoltTypography.bodySm,
                                color = VoltColors.OnSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
                    ) {
                        if (uiState.selectedFolder != null) {
                            Row(
                                modifier = Modifier
                                    .clip(VoltShapes.Pill)
                                    .background(VoltColors.Primary)
                                    .clickable(enabled = !uiState.scanState.isScanning, onClick = viewModel::rescanFolder)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    tint = VoltColors.OnPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (uiState.scanState.isScanning) "Scanning..." else "Rescan",
                                    style = VoltTypography.labelSm,
                                    color = VoltColors.OnPrimary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(VoltShapes.Pill)
                                .background(palette.background)
                                .clickable(enabled = !uiState.scanState.isScanning, onClick = onOpenFolderPicker)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (uiState.selectedFolder != null) "Change folder" else "Select Music Folder",
                                style = VoltTypography.labelSm,
                                color = VoltColors.OnSurface
                            )
                        }

                        if (uiState.selectedFolder != null) {
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .clip(VoltShapes.Pill)
                                    .clickable(enabled = !uiState.scanState.isScanning, onClick = viewModel::removeFolder)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Remove",
                                    style = VoltTypography.labelSm,
                                    color = VoltColors.OnSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Audio & Playback Settings
        item(key = "audio_settings") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                Text(
                    text = "Audio & playback",
                    style = VoltTypography.labelMd,
                    color = VoltColors.OnSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(VoltShapes.Md)
                        .background(VoltColors.SurfaceContainer)
                ) {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.AllInclusive,
                        label = "Gapless playback",
                        checked = settings.gaplessPlayback,
                        onCheckedChange = viewModel::setGaplessPlayback
                    )
                    HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEqualizerSheet = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Equalizer,
                                contentDescription = null,
                                tint = VoltColors.OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Equalizer",
                                style = VoltTypography.bodyMd,
                                color = VoltColors.OnSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = eqLabel,
                                style = VoltTypography.bodySm,
                                color = if (settings.equalizerEnabled) VoltColors.Primary else VoltColors.OnSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = VoltColors.OnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)
                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Outlined.VolumeUp,
                        label = "Resume after interruption",
                        checked = settings.resumeAfterInterruption,
                        onCheckedChange = viewModel::setResumeAfterInterruption
                    )
                    HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)
                    SettingsSwitchRow(
                        icon = Icons.Outlined.GraphicEq,
                        label = "Show format badges",
                        checked = settings.showFormatBadges,
                        onCheckedChange = viewModel::setShowFormatBadges
                    )
                }
            }
        }

        // Theme / Appearance Settings
        item(key = "theme_settings") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                Text(
                    text = "Appearance",
                    style = VoltTypography.labelMd,
                    color = VoltColors.OnSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(VoltShapes.Md)
                        .background(VoltColors.SurfaceContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = VoltColors.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Accent color",
                                style = VoltTypography.bodyMd,
                                color = VoltColors.OnSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(VoltColors.Primary)
                            )
                            Text(
                                text = "Electric Yellow",
                                style = VoltTypography.bodySm,
                                color = VoltColors.OnSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)

                    SettingsSwitchRow(
                        icon = Icons.Outlined.DarkMode,
                        label = "OLED Deep Black",
                        checked = settings.oledDeepBlack,
                        onCheckedChange = viewModel::setOledDeepBlack
                    )
                }
            }
        }

        // Data & About
        item(key = "data_about") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoltDimens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(VoltDimens.GutterSm)
            ) {
                Text(
                    text = "Storage & about",
                    style = VoltTypography.labelMd,
                    color = VoltColors.OnSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(VoltShapes.Md)
                        .background(VoltColors.SurfaceContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showClearConfirmDialog = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = null,
                            tint = VoltColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Clear library data",
                                style = VoltTypography.bodyMd,
                                color = VoltColors.OnSurface
                            )
                            Text(
                                text = "Removes scanned tracks, playlists, and folder link (files on phone are untouched)",
                                style = VoltTypography.bodySm,
                                color = VoltColors.OnSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Volt Music Player",
                                style = VoltTypography.titleMd,
                                color = VoltColors.OnSurface
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} · Offline-only · No ads",
                                style = VoltTypography.bodySm,
                                color = VoltColors.OnSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = VoltColors.OnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showEditNameDialog) {
        var nameInput by remember(settings.profileName) { mutableStateOf(settings.profileName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = VoltColors.SurfaceContainer,
            titleContentColor = VoltColors.OnSurface,
            title = { Text("Profile name", style = VoltTypography.titleLg) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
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
                        viewModel.setProfileName(nameInput)
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltColors.Primary,
                        contentColor = VoltColors.OnPrimary
                    ),
                    shape = VoltShapes.Pill
                ) {
                    Text("Save", style = VoltTypography.labelMd)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel", color = VoltColors.OnSurfaceVariant)
                }
            }
        )
    }

    if (showEqualizerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEqualizerSheet = false },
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
                        text = "Equalizer",
                        style = VoltTypography.titleLg,
                        color = VoltColors.OnSurface
                    )
                    Switch(
                        checked = settings.equalizerEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.setEqualizer(enabled, settings.equalizerPresetIndex)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VoltColors.OnPrimary,
                            checkedTrackColor = VoltColors.Primary,
                            uncheckedThumbColor = VoltColors.OnSurfaceVariant,
                            uncheckedTrackColor = VoltColors.Outline
                        )
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)

                EqualizerPresets.presetNames.forEachIndexed { index, name ->
                    val selected = settings.equalizerPresetIndex == index
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setEqualizer(true, index)
                            }
                            .padding(horizontal = VoltDimens.PageMargin, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = name,
                            style = VoltTypography.bodyMd,
                            color = if (selected && settings.equalizerEnabled) VoltColors.Primary else VoltColors.OnSurface
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Selected preset",
                                tint = VoltColors.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = VoltColors.SurfaceContainer,
            titleContentColor = VoltColors.OnSurface,
            title = { Text("Clear library data?", style = VoltTypography.titleLg) },
            text = {
                Text(
                    text = "This removes Volt's scanned track index, playlists, liked songs, and folder selection. Your audio files on device storage will not be deleted.",
                    style = VoltTypography.bodyMd,
                    color = VoltColors.OnSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllLibraryData()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltColors.Primary,
                        contentColor = VoltColors.OnPrimary
                    ),
                    shape = VoltShapes.Pill
                ) {
                    Text("Clear data", style = VoltTypography.labelMd)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel", color = VoltColors.OnSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(VoltShapes.Md)
            .background(VoltColors.SurfaceContainer)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = VoltTypography.titleLg.copy(fontFeatureSettings = "tnum"),
            color = VoltColors.OnSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = VoltTypography.bodySm,
            color = VoltColors.OnSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VoltDimens.GutterMd)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VoltColors.OnSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = VoltTypography.bodyMd,
                color = VoltColors.OnSurface
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoltColors.OnPrimary,
                checkedTrackColor = VoltColors.Primary,
                uncheckedThumbColor = VoltColors.OnSurfaceVariant,
                uncheckedTrackColor = VoltColors.Outline,
                uncheckedBorderColor = VoltColors.Outline
            )
        )
    }
}
