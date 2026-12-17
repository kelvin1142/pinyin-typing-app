package com.example.pinyintyping.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
    val savedToken by vm.updateToken.collectAsState()
    val updateResult by vm.updateResult.collectAsState()
    var tokenInput by remember(savedToken) { mutableStateOf(savedToken) }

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
            // 偏好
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

            // 自動升級
            Section("自動升級") {
                Text(
                    "私有 repo 升級需要一個 GitHub token（fine-grained，只讀 Content，只限此 repo）。token 只存手機本機，唔會嵌入 APK 或上傳。",
                    fontSize = 12.sp, color = Muted
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text("GitHub token") },
                    placeholder = { Text("github_pat_... 或 ghp_...") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Surface2,
                        unfocusedContainerColor = Surface2,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedIndicatorColor = Accent,
                        unfocusedIndicatorColor = Muted
                    )
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { vm.setUpdateToken(tokenInput) },
                        enabled = tokenInput.isNotBlank(),
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
                        shape = RoundedCornerShape(2.dp)
                    ) { Text("儲存並檢查") }
                    Button(
                        onClick = { vm.checkUpdate(force = true) },
                        enabled = savedToken.isNotBlank(),
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextPrimary),
                        shape = RoundedCornerShape(2.dp)
                    ) { Text("立即檢查") }
                }
                Spacer(Modifier.height(8.dp))
                when (updateResult) {
                    is UpdateResult.UpToDate -> Text("已是最新版本", fontSize = 12.sp, color = Accent)
                    is UpdateResult.Skipped -> Text("未設定 token，跳過檢查", fontSize = 12.sp, color = Muted)
                    is UpdateResult.Error -> Text(
                        "檢查失敗：${(updateResult as UpdateResult.Error).message}",
                        fontSize = 12.sp, color = com.example.pinyintyping.ui.theme.Danger
                    )
                    is UpdateResult.Available -> Text(
                        "發現新版本 v${(updateResult as UpdateResult.Available).manifest.versionName}，返回主頁更新",
                        fontSize = 12.sp, color = Accent
                    )
                }
            }

            // 私隱
            Section("私隱") {
                Text(
                    "錄音只存本機，不上傳。學習進度存本機。升級 token 只存本機。",
                    fontSize = 13.sp, color = TextPrimary
                )
            }

            Button(
                onClick = vm::resetProgress,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextPrimary),
                shape = RoundedCornerShape(2.dp)
            ) { Text("重置學習進度（唔清除 token）") }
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
