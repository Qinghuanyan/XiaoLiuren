package com.xiaoliuren.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.xiaoliuren.app.ui.Tokens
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
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(top = 18.dp)) {
            Text("九宫小六壬", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Tokens.Gold)
            Text("掌诀九宫 · 月日时三数起课", fontSize = 11.sp, color = Tokens.Muted)
            Spacer(Modifier.height(10.dp))
        }
        TabRow(
            selectedTabIndex = tab,
            containerColor = Color.Transparent,
            contentColor = Tokens.Gold,
        ) {
            TABS.forEachIndexed { index, label ->
                Tab(
                    selected = index == tab,
                    onClick = { tab = index },
                    text = { Text(label, fontSize = 14.sp) },
                    selectedContentColor = Tokens.Gold,
                    unselectedContentColor = Tokens.Muted,
                )
            }
        }
        Spacer(Modifier.height(14.dp))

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
