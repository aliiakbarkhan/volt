package com.volt.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.volt.music.ui.navigation.VoltTab
import com.volt.music.ui.theme.LocalVoltPalette
import com.volt.music.ui.theme.VoltColors
import com.volt.music.ui.theme.VoltTypography

private data class BottomNavItem(
    val tab: VoltTab,
    val label: String,
    val icon: ImageVector
)

@Composable
fun VoltBottomBar(
    currentTab: VoltTab?,
    onSelectTab: (VoltTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVoltPalette.current
    val items = remember {
        listOf(
            BottomNavItem(VoltTab.HOME, "Home", Icons.Outlined.Home),
            BottomNavItem(VoltTab.SEARCH, "Search", Icons.Outlined.Search),
            BottomNavItem(VoltTab.LIBRARY, "Your Library", Icons.Outlined.LibraryMusic),
            BottomNavItem(VoltTab.PROFILE, "Profile", Icons.Outlined.Person)
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.background)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = VoltColors.Outline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentTab == item.tab
                val tint = if (selected) VoltColors.Primary else VoltColors.OnSurfaceVariant
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelectTab(item.tab) }
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = item.label,
                        style = VoltTypography.labelSm,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
