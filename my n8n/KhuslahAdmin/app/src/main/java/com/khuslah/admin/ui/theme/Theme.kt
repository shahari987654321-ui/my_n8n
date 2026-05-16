package com.khuslah.admin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KhuslahDarkColorScheme = darkColorScheme(
    primary          = MatteGold,
    onPrimary        = MatteBlack,
    primaryContainer = MatteGoldAlpha,
    onPrimaryContainer = MatteGold,

    secondary        = LightGray,
    onSecondary      = MatteBlack,
    secondaryContainer = DimGray,
    onSecondaryContainer = PureWhite,

    background       = MatteBlack,
    onBackground     = PureWhite,

    surface          = DarkSurface,
    onSurface        = PureWhite,
    surfaceVariant   = ElevatedSurface,
    onSurfaceVariant = LightGray,

    error            = DangerRed,
    onError          = PureWhite,
    errorContainer   = DangerRedAlpha,
    onErrorContainer = DangerRed,

    outline          = DimGray,
    outlineVariant   = Color(0xFF3A3A3A),
    scrim            = Color(0xCC000000),
)

@Composable
fun KhuslahAdminTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KhuslahDarkColorScheme,
        typography  = KhuslahTypography,
        content     = content,
    )
}
