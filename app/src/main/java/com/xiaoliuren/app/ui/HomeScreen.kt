package com.xiaoliuren.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.Divination
import com.xiaoliuren.app.core.LunarTime
import com.xiaoliuren.app.core.Omen
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.Reader
import com.xiaoliuren.app.core.Topic
import com.xiaoliuren.app.core.Shichen
import com.xiaoliuren.app.core.XiaoLiuRen
import com.xiaoliuren.app.core.ZishiPolicy
import com.xiaoliuren.app.data.Record
import kotlinx.coroutines.delay
import java.time.LocalDateTime

enum class InputMode(val label: String) {
    LUNAR("农历"),
    NUMBERS("报数"),
    NOW("此刻"),
}

private fun Omen.color() = when (this) {
    Omen.AUSPICIOUS -> Tokens.Auspicious
    Omen.INAUSPICIOUS -> Tokens.Inauspicious
    Omen.MIXED -> Tokens.Mixed
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    zishi: ZishiPolicy,
    onSaved: (Record) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scroll = rememberScrollState()

    var mode by remember { mutableStateOf(InputMode.LUNAR) }
    var topic by remember { mutableStateOf(Topic.GENERAL) }
    var month by remember { mutableIntStateOf(5) }
    var day by remember { mutableIntStateOf(5) }
    var shichenNumber by remember { mutableIntStateOf(7) }
    var n1 by remember { mutableStateOf("3") }
    var n2 by remember { mutableStateOf("5") }
    var n3 by remember { mutableStateOf("7") }
    var result by remember { mutableStateOf<Divination?>(null) }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    var counts by remember { mutableStateOf<List<Int>>(emptyList()) }
    var revealed by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var cursor by remember { mutableStateOf<Int?>(null) }
    var animKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(animKey) {
        if (animKey == 0 || counts.size != 3) return@LaunchedEffect
        revealed = emptyMap()
        val roles = listOf("月", "日", "时")
        var start = 0
        counts.forEachIndexed { step, count ->
            XiaoLiuRen.path(start, count).forEach { idx ->
                cursor = idx
                delay(52L)
            }
            start = XiaoLiuRen.path(start, count).last()
            revealed = revealed + (start to roles[step])
            cursor = null
            delay(140L)
        }
        scroll.animateScrollTo(scroll.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scroll)
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            InputMode.entries.forEachIndexed { index, m ->
                SegmentedButton(
                    selected = m == mode,
                    onClick = { mode = m; error = "" },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = InputMode.entries.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = Tokens.Gold,
                        activeContentColor = Tokens.Ink,
                        activeBorderColor = Tokens.Gold,
                        inactiveContainerColor = Tokens.InkSurface,
                        inactiveContentColor = Tokens.Muted,
                        inactiveBorderColor = Tokens.GoldSoft.copy(alpha = 0.5f),
                    ),
                ) { Text(m.label, fontSize = 13.sp) }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Topic.entries.forEach { t ->
                FilterChip(
                    selected = t == topic,
                    onClick = { topic = t },
                    label = { Text(t.label, fontSize = 12.sp) },
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        when (mode) {
            InputMode.LUNAR -> {
                StepperRow("农历月", month.toString(), onMinus = { if (month > 1) month-- }, onPlus = { if (month < 12) month++ })
                StepperRow("农历日", day.toString(), onMinus = { if (day > 1) day-- }, onPlus = { if (day < 30) day++ })
                StepperRow(
                    "时辰",
                    Shichen.byNumber(shichenNumber).let { "${it.label} ${it.range}" },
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
                Text("三个 1–99 的正整数，0 不出数。", fontSize = 11.sp, color = Tokens.Muted)
            }

            InputMode.NOW -> {
                val now = LocalDateTime.now()
                Text(fmtNow(now), fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text("取本机时间的农历月日与时支 · " + zishi.label, fontSize = 11.sp, color = Tokens.Muted)
            }
        }

        Spacer(Modifier.height(20.dp))
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
        }

        Button(
            onClick = {
                focusManager.clearFocus()
                error = ""
                when (mode) {
                    InputMode.LUNAR -> {
                        val sc = Shichen.byNumber(shichenNumber)
                        val r = XiaoLiuRen.divineCalendar(month, day, sc)
                        result = r
                        counts = listOf(month, day, sc.number)
                        note = "农历${month}月${day}日 · ${sc.label}"
                        animKey++
                    }

                    InputMode.NUMBERS -> {
                        val a = n1.toIntOrNull()
                        val b = n2.toIntOrNull()
                        val c = n3.toIntOrNull()
                        if (a == null || b == null || c == null) {
                            error = "三数必须是整数"
                        } else if (a !in 1..99 || b !in 1..99 || c !in 1..99) {
                            error = "三数必须都在 1–99 之间"
                        } else {
                            result = XiaoLiuRen.divine(a, b, c)
                            counts = listOf(a, b, c)
                            note = "报数 $a · $b · $c"
                            animKey++
                        }
                    }

                    InputMode.NOW -> {
                        val now = LocalDateTime.now()
                        val lunar = LunarTime.fromSolar(now.year, now.monthValue, now.dayOfMonth, now.hour, now.minute, zishi)
                        val sc = Shichen.fromHour(now.hour)
                        result = XiaoLiuRen.divineCalendar(lunar.month, lunar.day, sc)
                        counts = listOf(lunar.month, lunar.day, sc.number)
                        note = "此刻 ${lunar.fullLabel} · ${sc.label}"
                        animKey++
                    }
                }
                result?.let { r ->
                    onSaved(
                        Record(
                            id = System.currentTimeMillis(),
                            timestamp = System.currentTimeMillis(),
                            mode = mode.label,
                            note = note,
                            monthIndex = r.monthIndex,
                            dayIndex = r.dayIndex,
                            hourIndex = r.hourIndex,
                            topic = topic.label,
                        ),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("起 课", fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }

        if (result == null) {
            Spacer(Modifier.height(28.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Tokens.InkSurface, RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 22.dp),
            ) {
                Text("尚未起课", fontSize = 13.sp, color = Tokens.RiceMuted)
                Spacer(Modifier.height(6.dp))
                Text(
                    "选好农历月日时，或报三个数，按「起课」；九宫会从大安起逐位掐算，落宫标月 / 日 / 时。",
                    fontSize = 11.sp,
                    color = Tokens.Muted,
                )
            }
        }

        result?.let { r ->
            Spacer(Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Tokens.InkSurface),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("本课", fontSize = 12.sp, color = Tokens.Muted, modifier = Modifier.weight(1f))
                        Text(note, fontSize = 12.sp, color = Tokens.Muted)
                    }
                    Spacer(Modifier.height(12.dp))
                    PalmDiagram(highlight = revealed.ifEmpty { mapOf(r.monthIndex to "月", r.dayIndex to "日", r.hourIndex to "时") }, cursorIndex = cursor)
                    Spacer(Modifier.height(8.dp))
                    Text("上＝指尖（远节）  下＝指根（近节）", fontSize = 10.sp, color = Tokens.Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Tokens.GoldSoft.copy(alpha = 0.3f))
                    Spacer(Modifier.height(12.dp))
                    ResultRow("月", r.monthPalace)
                    Spacer(Modifier.height(10.dp))
                    ResultRow("日", r.dayPalace)
                    Spacer(Modifier.height(10.dp))
                    ResultRow("时", r.hourPalace)
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Tokens.GoldSoft.copy(alpha = 0.3f))
                    Spacer(Modifier.height(12.dp))
                    val reading = Reader.read(r, topic)
                    Text("断语 · 自撰口径", fontSize = 11.sp, color = Tokens.Muted)
                    Spacer(Modifier.height(4.dp))
                    Text(reading.summary, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Tokens.Gold)
                    Text(reading.summaryNote, fontSize = 13.sp, color = Tokens.RiceMuted)
                    Spacer(Modifier.height(8.dp))
                    Text(reading.flow, fontSize = 11.sp, color = Tokens.Muted, lineHeight = 17.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("应期：" + reading.timing, fontSize = 11.sp, color = Tokens.Muted)
                    Text("建议：" + reading.advice, fontSize = 12.sp, color = Tokens.Rice)
                    Spacer(Modifier.height(4.dp))
                    Text(reading.topicLine, fontSize = 12.sp, color = Tokens.RiceMuted)
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = Tokens.GoldSoft.copy(alpha = 0.3f))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "推演 大安 → ${r.monthPalace.name} → ${r.dayPalace.name} → ${r.hourPalace.name}",
                        fontSize = 11.sp,
                        color = Tokens.Muted,
                    )
                    TextButton(onClick = { ShareCard.share(context, note, r) }) {
                        Text("分享这一课（长图）", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(position: String, palace: Palace) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(46.dp)
                .background(palace.omen.color(), RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(position + "宫", fontSize = 11.sp, color = Tokens.Muted)
                Spacer(Modifier.width(8.dp))
                Text(palace.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palace.omen.color())
            }
            Text(palace.brief, fontSize = 12.sp, color = Tokens.RiceMuted)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${palace.element} · ${palace.direction}", fontSize = 11.sp, color = Tokens.Muted)
            Text("${palace.finger}·${palace.segment}", fontSize = 11.sp, color = Tokens.Muted)
        }
    }
}

private fun fmtNow(now: LocalDateTime): String =
    "${now.year}-${now.monthValue.toString().padStart(2, '0')}-${now.dayOfMonth.toString().padStart(2, '0')} " +
        "${now.hour.toString().padStart(2, '0')}:${now.minute.toString().padStart(2, '0')}"

@Composable
fun StepperRow(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 14.sp, modifier = Modifier.weight(1f), color = Tokens.RiceMuted)
        OutlinedButton(onClick = onMinus, shape = RoundedCornerShape(10.dp)) { Text("−") }
        Text(value, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.width(160.dp), color = Tokens.Rice)
        OutlinedButton(onClick = onPlus, shape = RoundedCornerShape(10.dp)) { Text("+") }
    }
}

@Composable
private fun NumberField(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> if (input.length <= 2 && input.all { it.isDigit() }) onChange(input) },
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
    )
}
