package com.example.pinyintyping.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pinyintyping.ui.MainViewModel
import com.example.pinyintyping.ui.theme.Accent
import com.example.pinyintyping.ui.theme.AccentInk
import com.example.pinyintyping.ui.theme.Bg
import com.example.pinyintyping.ui.theme.BorderStrong
import com.example.pinyintyping.ui.theme.Muted
import com.example.pinyintyping.ui.theme.Surface
import com.example.pinyintyping.ui.theme.Surface2
import com.example.pinyintyping.ui.theme.TextPrimary
import com.example.pinyintyping.update.UpdateResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val state by vm.ui.collectAsState()
    val updateResult by vm.updateResult.collectAsState()

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("設定", fontWeight = FontWeight.Bold) },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回", color = Muted) } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Surface,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Section("偏好") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("繁體介面", color = TextPrimary)
                    Switch(checked = state.traditional, onCheckedChange = { vm.toggleLanguage() })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("默認慢速音頻", color = TextPrimary)
                    Switch(checked = state.slowAudio, onCheckedChange = { vm.toggleSlowAudio() })
                }
            }

            Section("自動升級") {
                Text("App 開啟時會自動檢查有冇新版本，有就彈窗提示你更新。", fontSize = 13.sp, color = TextPrimary)
                Button(
                    onClick = { vm.checkUpdate(force = true) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextPrimary),
                    shape = RoundedCornerShape(2.dp)
                ) { Text("立即檢查更新") }
                when (updateResult) {
                    is UpdateResult.UpToDate -> Text("已是最新版本", fontSize = 12.sp, color = Accent)
                    is UpdateResult.Error -> Text(
                        "檢查失敗：${(updateResult as UpdateResult.Error).message}",
                        fontSize = 12.sp, color = com.example.pinyintyping.ui.theme.Danger
                    )
                    is UpdateResult.Available -> Text(
                        "發現新版本 v${(updateResult as UpdateResult.Available).manifest.versionName}，返回主頁更新",
                        fontSize = 12.sp, color = Accent
                    )
                    is UpdateResult.Skipped -> Unit
                }
            }

            Section("私隱") {
                Text("錄音同學習進度只留喺你手機，唔上傳。", fontSize = 13.sp, color = TextPrimary)
            }

            Button(
                onClick = vm::resetProgress,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextPrimary),
                shape = RoundedCornerShape(2.dp)
            ) { Text("重置學習進度") }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderStrong.copy(alpha = 0.3f))
            .background(Surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            title,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Accent
        )
        content()
    }
}
