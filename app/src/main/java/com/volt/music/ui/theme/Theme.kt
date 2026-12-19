package com.volt.music.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object VoltDimens {
    val GutterXs = 4.dp
    val GutterSm = 8.dp
    val GutterMd = 12.dp
    val GutterLg = 16.dp
    val GutterXl = 24.dp
    val SectionGap = 32.dp
    val PageMargin = 20.dp
}

object VoltShapes {
    val Sm = RoundedCornerShape(4.dp)
    val Default = RoundedCornerShape(8.dp)
    val Md = RoundedCornerShape(12.dp)
    val Lg = RoundedCornerShape(16.dp)
    val Pill = RoundedCornerShape(percent = 50)
}

data class VoltPalette(
    val background: Color,
    val surfaceContainer: Color = VoltColors.SurfaceContainer,
    val primary: Color = VoltColors.Primary,
    val onPrimary: Color = VoltColors.OnPrimary,
    val onSurface: Color = VoltColors.OnSurface,
    val onSurfaceVariant: Color = VoltColors.OnSurfaceVariant,
    val outline: Color = VoltColors.Outline
)

val LocalVoltPalette = staticCompositionLocalOf { VoltPalette(background = VoltColors.Background) }

@Composable
fun VoltTheme(
    oledDeepBlack: Boolean = true,
    content: @Composable () -> Unit
) {
    val bg = if (oledDeepBlack) VoltColors.Background else VoltColors.BackgroundCharcoal
    val palette = VoltPalette(background = bg)

    val colorScheme = darkColorScheme(
        primary = VoltColors.Primary,
        onPrimary = VoltColors.OnPrimary,
        secondary = VoltColors.SurfaceContainer,
        onSecondary = VoltColors.OnSurface,
        tertiary = VoltColors.OnSurfaceVariant,
        onTertiary = VoltColors.OnPrimary,
        background = bg,
        onBackground = VoltColors.OnSurface,
        surface = bg,
        onSurface = VoltColors.OnSurface,
        surfaceVariant = VoltColors.SurfaceContainer,
        onSurfaceVariant = VoltColors.OnSurfaceVariant,
        surfaceContainer = VoltColors.SurfaceContainer,
        surfaceContainerHigh = VoltColors.SurfaceContainer,
        surfaceContainerHighest = VoltColors.Outline,
        outline = VoltColors.Outline,
        outlineVariant = VoltColors.Outline
    )

    val shapes = Shapes(
        small = VoltShapes.Sm,
        medium = VoltShapes.Default,
        large = VoltShapes.Md,
        extraLarge = VoltShapes.Lg
    )

    CompositionLocalProvider(LocalVoltPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VoltTypography.materialTypography,
            shapes = shapes,
            content = content
        )
    }
}
