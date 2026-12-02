package com.xiaoliuren.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.ZishiPolicy

@Composable
fun SettingsScreen(zishi: ZishiPolicy, onChange: (ZishiPolicy) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Text("子时换日", fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("夜子时不换日", fontSize = 14.sp)
                Text(
                    "关闭＝通说「子初换日」：23:00 起算次日（默认）\n开启＝夜子时：23:00–23:59 仍按当日",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = zishi == ZishiPolicy.YE_ZI,
                onCheckedChange = { on ->
                    onChange(if (on) ZishiPolicy.YE_ZI else ZishiPolicy.ZI_CHU)
                },
            )
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))

        Text("算法口径", fontSize = 15.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            "九宫九神：大安、留连、速喜、赤口、小吉、空亡、病符、桃花、天德。\n" +
                "落宫公式：(起宫 + 次数 − 1) mod 9，起宫固定大安，月 → 日 → 时递推。\n" +
                "小吉五行按设定取「水」。\n" +
                "闰月：同名月取数（闰二月＝2），不进位、不用节气月。",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(20.dp))
        Text("关于", fontSize = 15.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            "九宫小六壬 1.0.0 · 纯离线，不联网、不上传记录\n" +
                "农历换算 lunar-java 1.7.8（MIT）",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
