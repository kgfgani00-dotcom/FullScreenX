package com.fullscreenx.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val FxBlack = Color(0xFF000000)
val FxSurface = Color(0xFF0E0E14)
val FxSurfaceVariant = Color(0xFF1A1A24)
val FxOutline = Color(0xFF2E2E3A)
val FxPurple = Color(0xFF9C6BFF)
val FxBlue = Color(0xFF4F8BFF)
val FxOnSurface = Color(0xFFF2F2F7)
val FxOnSurfaceVariant = Color(0xFFA6A6B8)
val FxWarn = Color(0xFFFFB86B)

private val FullScreenXColors = darkColorScheme(
    primary = FxPurple,
    onPrimary = FxBlack,
    primaryContainer = Color(0xFF2A1F4D),
    onPrimaryContainer = Color(0xFFE6DCFF),
    secondary = FxBlue,
    onSecondary = FxBlack,
    secondaryContainer = Color(0xFF162645),
    onSecondaryContainer = Color(0xFFD6E4FF),
    background = FxBlack,
    onBackground = FxOnSurface,
    surface = FxSurface,
    onSurface = FxOnSurface,
    surfaceVariant = FxSurfaceVariant,
    onSurfaceVariant = FxOnSurfaceVariant,
    outline = FxOutline,
    error = Color(0xFFFF6B7A)
)

@Composable
fun FullScreenXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FullScreenXColors,
        content = content
    )
}
