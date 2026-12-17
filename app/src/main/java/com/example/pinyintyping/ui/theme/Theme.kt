package com.example.pinyintyping.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/** 固定走暗色 Brutalist；系統淺色時不跟隨，確保方向統一。 */
private val AppColors = darkColorScheme(
    primary = Accent,
    onPrimary = AccentInk,
    secondary = TextPrimary,
    onSecondary = Bg,
    tertiary = Danger,
    background = Bg,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = Muted,
    error = Danger,
    onError = Bg,
    outline = Faint,
    outlineVariant = Surface3
)

@Composable
fun PinyinTypingTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = Typography,
        content = content
    )
}
