package com.xiaoliuren.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** 历史条目用的九宫缩略图：亮格＝落宫 */
@Composable
fun MiniPalm(month: Int, day: Int, hour: Int, modifier: Modifier = Modifier) {
    val grid = listOf(
        listOf(1, 2, 6),
        listOf(0, 5, 3),
        listOf(7, 4, 8),
    )
    val hits = setOf(month, day, hour)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        grid.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.forEach { idx ->
                    val on = idx in hits
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (on) Tokens.Gold else Tokens.InkRaised,
                                RoundedCornerShape(2.dp),
                            ),
                    )
                }
            }
        }
    }
}
