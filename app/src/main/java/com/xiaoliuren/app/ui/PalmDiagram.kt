package com.xiaoliuren.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.Palaces

/**
 * 掌诀九宫图：三指（食/中/无名）× 三节（远/中/近）。
 *
 * @param highlight 已落定的宫位 → 角标文字（月 / 日 / 时）
 * @param cursorIndex 掐指计数时的当前宫位（高亮描边）
 */
@Composable
fun PalmDiagram(
    highlight: Map<Int, String> = emptyMap(),
    cursorIndex: Int? = null,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FingerColumn("食指", listOf(1, 0, 7), highlight, cursorIndex, Modifier.weight(1f))
        FingerColumn("中指", listOf(2, 5, 4), highlight, cursorIndex, Modifier.weight(1f))
        FingerColumn("无名指", listOf(6, 3, 8), highlight, cursorIndex, Modifier.weight(1f))
    }
}

@Composable
private fun FingerColumn(
    name: String,
    indices: List<Int>,
    highlight: Map<Int, String>,
    cursorIndex: Int?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(
            modifier = Modifier
                .padding(top = 4.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            indices.forEachIndexed { row, palaceIndex ->
                PalaceCell(
                    palaceIndex = palaceIndex,
                    role = highlight[palaceIndex],
                    segmentLabel = SEGMENTS[row],
                    isCursor = cursorIndex == palaceIndex,
                )
            }
        }
    }
}

private val SEGMENTS = listOf("远", "中", "近")

@Composable
private fun PalaceCell(palaceIndex: Int, role: String?, segmentLabel: String, isCursor: Boolean) {
    val palace = Palaces.of(palaceIndex)
    val active = role != null
    val baseBg = MaterialTheme.colorScheme.surfaceVariant
    val liveBg = MaterialTheme.colorScheme.primary.copy(alpha = if (isCursor) 0.42f else 0.16f)

    val bg by animateColorAsState(
        targetValue = when {
            isCursor -> liveBg
            active -> liveBg
            else -> baseBg
        },
        label = "cellBg",
    )
    val borderColor = when {
        isCursor -> MaterialTheme.colorScheme.primary
        active -> MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .background(bg, RoundedCornerShape(12.dp))
            .border(if (isCursor) 3.dp else if (active) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                palace.name,
                fontSize = 17.sp,
                fontWeight = if (active || isCursor) FontWeight.Bold else FontWeight.Normal,
                color = if (active || isCursor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Text("${palace.element} · $segmentLabel", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (role != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(role, fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimary, textAlign = TextAlign.Center)
            }
        }
    }
}
