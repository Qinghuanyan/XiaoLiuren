package com.xiaoliuren.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.Divination
import com.xiaoliuren.app.core.LunarTime
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.Shichen
import com.xiaoliuren.app.core.XiaoLiuRen
import com.xiaoliuren.app.ui.XiaoLiuRenTheme
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XiaoLiuRenTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    DivinationScreen()
                }
            }
        }
    }
}

enum class InputMode(val label: String) {
    LUNAR("农历"),
    NUMBERS("报数"),
    NOW("此刻"),
}

@Composable
fun DivinationScreen() {
    var mode by remember { mutableStateOf(InputMode.LUNAR) }
    var month by remember { mutableIntStateOf(5) }
    var day by remember { mutableIntStateOf(5) }
    var shichenNumber by remember { mutableIntStateOf(7) }
    var n1 by remember { mutableStateOf("3") }
    var n2 by remember { mutableStateOf("5") }
    var n3 by remember { mutableStateOf("7") }
    val focusManager = LocalFocusManager.current
    var result by remember { mutableStateOf<Divination?>(null) }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 28.dp),
    ) {
        Text("九宫小六壬", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(
            "掌诀九宫 · 月日时三数起课 · 子初换日",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            InputMode.entries.forEach { m ->
                if (m == mode) {
                    Button(onClick = { mode = m; error = "" }, modifier = Modifier.weight(1f)) { Text(m.label) }
                } else {
                    OutlinedButton(onClick = { mode = m; error = "" }, modifier = Modifier.weight(1f)) { Text(m.label) }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        when (mode) {
            InputMode.LUNAR -> {
                StepperRow("农历月", month.toString(), onMinus = { if (month > 1) month-- }, onPlus = { if (month < 12) month++ })
                StepperRow("农历日", day.toString(), onMinus = { if (day > 1) day-- }, onPlus = { if (day < 30) day++ })
                StepperRow(
                    "时辰",
                    Shichen.byNumber(shichenNumber).let { "${it.label}  ${it.range}" },
                    onMinus = { if (shichenNumber > 1) shichenNumber-- },
                    onPlus = { if (shichenNumber < 12) shichenNumber++ },
                )
            }

            InputMode.NUMBERS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    NumberField("数一", n1, Modifier.weight(1f)) { n1 = it }
                    NumberField("数二", n2, Modifier.weight(1f)) { n2 = it }
                    NumberField("数三", n3, Modifier.weight(1f)) { n3 = it }
                }
                Spacer(Modifier.height(6.dp))
                Text("三个 1–99 的正整数，0 不出数（0 视作无物）。", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            InputMode.NOW -> {
                val now = LocalDateTime.now()
                Text(
                    "当前 \${now.year}-\${now.monthValue.toString().padStart(2, '0')}-\${now.dayOfMonth.toString().padStart(2, '0')} " +
                        "\${now.hour.toString().padStart(2, '0')}:\${now.minute.toString().padStart(2, '0')}",
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "起课时按本机时间取农历月日与时支；23:00 后按子初换日进位。",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = {
                focusManager.clearFocus()
                error = ""
                when (mode) {
                    InputMode.LUNAR -> {
                        result = XiaoLiuRen.divineCalendar(month, day, Shichen.byNumber(shichenNumber))
                        note = "农历${month}月${day}日 · ${Shichen.byNumber(shichenNumber).label}"
                    }

                    InputMode.NUMBERS -> {
                        val a = n1.toIntOrNull()
                        val b = n2.toIntOrNull()
                        val c = n3.toIntOrNull()
                        if (a == null || b == null || c == null) {
                            error = "三数必须是整数"
                            null
                        } else if (a !in 1..99 || b !in 1..99 || c !in 1..99) {
                            error = "三数必须都在 1–99 之间"
                            null
                        } else {
                            note = "报数 $a · $b · $c"
                            XiaoLiuRen.divine(a, b, c)
                        }?.let { result = it }
                    }

                    InputMode.NOW -> {
                        val now = LocalDateTime.now()
                        val lunar = LunarTime.fromSolar(now.year, now.monthValue, now.dayOfMonth, now.hour, now.minute)
                        val sc = Shichen.fromHour(now.hour)
                        note = "此刻 ${lunar.fullLabel} · ${sc.label}"
                        result = XiaoLiuRen.divineCalendar(lunar.month, lunar.day, sc)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(10.dp),
        ) {
            Text("起 课", fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }

        result?.let { r ->
            Spacer(Modifier.height(24.dp))
            Text(note, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            PalaceCard("月宫", r.monthPalace)
            Spacer(Modifier.height(8.dp))
            PalaceCard("日宫", r.dayPalace)
            Spacer(Modifier.height(8.dp))
            PalaceCard("时宫", r.hourPalace)
            Spacer(Modifier.height(14.dp))
            Text(
                "推演：" + chain(r),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun chain(r: Divination): String =
    "大安 → ${r.monthPalace.name}（月） → ${r.dayPalace.name}（日） → ${r.hourPalace.name}（时）"

@Composable
private fun StepperRow(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 15.sp, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onMinus) { Text("−") }
        Text(value, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.width(168.dp))
        OutlinedButton(onClick = onPlus) { Text("+") }
    }
}

@Composable
private fun NumberField(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> if (input.length <= 2 && input.all { it.isDigit() }) onChange(input) },
        label = { Text(label) },
        singleLine = true,
        modifier = modifier,
    )
}

@Composable
private fun PalaceCard(position: String, palace: Palace) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(position, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(palace.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(palace.brief, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${palace.finger}·${palace.segment}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${palace.element} · ${palace.direction}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
