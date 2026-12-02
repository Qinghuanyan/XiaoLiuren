package com.xiaoliuren.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF0E0B08)
private val InkSurface = Color(0xFF171310)
private val Gold = Color(0xFFD9A441)
private val GoldSoft = Color(0xFF8C6B3F)
private val Rice = Color(0xFFEDE3D0)

private val Scheme = darkColorScheme(
    primary = Gold,
    onPrimary = Ink,
    primaryContainer = GoldSoft,
    onPrimaryContainer = Rice,
    secondary = GoldSoft,
    onSecondary = Rice,
    background = Ink,
    onBackground = Rice,
    surface = InkSurface,
    onSurface = Rice,
    surfaceVariant = Color(0xFF221C17),
    onSurfaceVariant = Color(0xFFC9BDAA),
    outline = GoldSoft,
)

@Composable
fun XiaoLiuRenTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
