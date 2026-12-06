package com.onek.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

object GlassPalette {
    val PureBlack = Color(0xFF000000)
    val DrawerTop = Color(0xD40A0E17)
    val DrawerBottom = Color(0xC2070A10)
    val DrawerEdgeHighlight = Color(0x28FFFFFF)

    val PillBackground = Color(0xBD0D121D)
    val PillBorder = Color(0x36FFFFFF)

    val ItemIdleContainer = Color(0x00FFFFFF)
    val ItemActiveContainer = Color(0x16FFFFFF)
    val ItemFocusedContainer = Color(0x2BFFFFFF)
    val ItemFocusedBorder = Color(0xD9FFFFFF)
    val ItemFocusedGlow = Color(0x8899D6FF)

    val TextPrimary = Color(0xFFF7F9FC)
    val TextSecondary = Color(0xB3DCE4F0)
    val TextMuted = Color(0x80A8B4C7)

    val LiveRed = Color(0xFFFF3B30)
    val LiveBadgeBackground = Color(0x33FF3B30)
    val LiveBadgeBorder = Color(0x66FF3B30)
}

private val OneKTVColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF0A0E17),
    secondary = Color(0xFFB7D4F5),
    onSecondary = Color(0xFF0A0E17),
    background = GlassPalette.PureBlack,
    onBackground = GlassPalette.TextPrimary,
    surface = Color(0xFF0C1018),
    onSurface = GlassPalette.TextPrimary,
    surfaceVariant = Color(0xFF171E2C),
    onSurfaceVariant = GlassPalette.TextSecondary
)

@Composable
fun OneKTVTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OneKTVColorScheme,
        content = content
    )
}
