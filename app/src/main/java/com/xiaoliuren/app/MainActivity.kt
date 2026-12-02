package com.xiaoliuren.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.ZishiPolicy
import com.xiaoliuren.app.data.Prefs
import com.xiaoliuren.app.data.Record
import com.xiaoliuren.app.ui.HistoryScreen
import com.xiaoliuren.app.ui.HomeScreen
import com.xiaoliuren.app.ui.SettingsScreen
import com.xiaoliuren.app.ui.XiaoLiuRenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XiaoLiuRenTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppRoot()
                }
            }
        }
    }
}

private val TABS = listOf("起课", "历史", "设置")

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var zishi by remember { mutableStateOf(Prefs.zishiPolicy(context)) }
    var history by remember { mutableStateOf(Prefs.history(context)) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text("九宫小六壬", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
                "掌诀九宫 · 月日时三数起课",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                TABS.forEachIndexed { index, label ->
                    val m = Modifier.weight(1f).padding(end = 8.dp)
                    if (index == tab) {
                        Button(onClick = { tab = index }, modifier = m) { Text(label) }
                    } else {
                        OutlinedButton(onClick = { tab = index }, modifier = m) { Text(label) }
                    }
                }
            }
        }

        when (tab) {
            0 -> HomeScreen(
                zishi = zishi,
                onSaved = { record: Record ->
                    Prefs.add(context, record)
                    history = Prefs.history(context)
                },
            )

            1 -> HistoryScreen(
                records = history,
                onClear = {
                    Prefs.clearHistory(context)
                    history = Prefs.history(context)
                },
            )

            else -> SettingsScreen(
                zishi = zishi,
                onChange = { p: ZishiPolicy ->
                    zishi = p
                    Prefs.setZishiPolicy(context, p)
                },
            )
        }
    }
}
