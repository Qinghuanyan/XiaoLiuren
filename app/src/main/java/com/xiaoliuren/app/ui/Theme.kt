package com.xiaoliuren.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val Scheme = darkColorScheme(
    primary = Tokens.Gold,
    onPrimary = Tokens.Ink,
    primaryContainer = Tokens.GoldSoft,
    onPrimaryContainer = Tokens.Rice,
    secondary = Tokens.GoldSoft,
    onSecondary = Tokens.Rice,
    background = Tokens.Ink,
    onBackground = Tokens.Rice,
    surface = Tokens.InkSurface,
    onSurface = Tokens.Rice,
    surfaceVariant = Tokens.InkRaised,
    onSurfaceVariant = Tokens.Muted,
    outline = Tokens.GoldSoft,
    error = Tokens.Inauspicious,
)

@Composable
fun XiaoLiuRenTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
