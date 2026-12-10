package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 强制使用拼夕夕标志性白底红字电商亮色视觉（不跟随系统深色或壁纸动态取色，确保1:1电商高还原伪装感）
private val PxxColorScheme = lightColorScheme(
    primary = PxxRed,
    onPrimary = Color.White,
    primaryContainer = PxxSoftRedBg,
    onPrimaryContainer = PxxDarkRed,
    secondary = PxxOrange,
    onSecondary = Color.White,
    secondaryContainer = PxxFlashOrangeBg,
    onSecondaryContainer = PxxOrange,
    tertiary = PxxGroceryGreen,
    onTertiary = Color.White,
    background = PxxBgGray,
    onBackground = PxxTextPrimary,
    surface = PxxCardWhite,
    onSurface = PxxTextPrimary,
    surfaceVariant = PxxSearchBg,
    onSurfaceVariant = PxxTextSecondary,
    outline = PxxDivider,
    error = PxxDarkRed
)

@Composable
fun MyApplicationTheme(
    anomalyLevel: Int = 0,
    content: @Composable () -> Unit
) {
    val scheme = if (anomalyLevel >= 4) {
        PxxColorScheme.copy(
            primary = AnomalyCrimson,
            background = AnomalyPaper
        )
    } else {
        PxxColorScheme
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content
    )
}
