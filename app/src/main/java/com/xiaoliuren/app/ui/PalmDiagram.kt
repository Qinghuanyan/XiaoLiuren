package com.xiaoliuren.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.Palaces

/**
 * 掌诀九宫图：三指（食/中/无名）× 三节（远/中/近）。
 * 传入月/日/时的落宫索引后，对应宫位高亮并标注月、日、时。
 */
@Composable
fun PalmDiagram(
    monthIndex: Int? = null,
    dayIndex: Int? = null,
    hourIndex: Int? = null,
    modifier: Modifier = Modifier,
) {
    val roles = mapOf(
        monthIndex to "月",
        dayIndex to "日",
        hourIndex to "时",
    ).filterKeys { it != null }

    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FingerColumn(name = "食指", indices = listOf(1, 0, 7), roles = roles, modifier = Modifier.weight(1f))
        FingerColumn(name = "中指", indices = listOf(2, 5, 4), roles = roles, modifier = Modifier.weight(1f))
        FingerColumn(name = "无名指", indices = listOf(6, 3, 8), roles = roles, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun FingerColumn(
    name: String,
    indices: List<Int>,
    roles: Map<Int?, String>,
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
                PalaceCell(palaceIndex = palaceIndex, role = roles[palaceIndex], segmentLabel = SEGMENTS[row])
            }
        }
    }
}

private val SEGMENTS = listOf("远", "中", "近")

@Composable
private fun PalaceCell(palaceIndex: Int, role: String?, segmentLabel: String) {
    val palace = Palaces.of(palaceIndex)
    val active = role != null
    val bg = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant
    val borderColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(bg, RoundedCornerShape(12.dp))
            .border(if (active) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                palace.name,
                fontSize = 17.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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
