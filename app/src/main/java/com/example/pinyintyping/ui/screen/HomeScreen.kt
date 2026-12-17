package com.example.pinyintyping.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pinyintyping.data.db.ProgressEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    progress: ProgressEntity?,
    openMistakeCount: Int,
    traditional: Boolean,
    onStartLesson: () -> Unit,
    onDiagnostic: () -> Unit,
    onReview: () -> Unit,
    onSettings: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val t = { simplified: String, traditionalText: String ->
        if (traditional) traditionalText else simplified
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(t("拼音打字入门", "拼音打字入門")) },
                actions = {
                    TextButton(onClick = onToggleLanguage) {
                        Text(if (traditional) "简体" else "繁體")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = t("每日 10 分钟，从识讲到会打", "每日 10 分鐘，從識講到會打"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(t("当前进度", "當前進度"), fontWeight = FontWeight.Bold)
                    Text("Day ${progress?.currentDay ?: 1} / 7")
                    Text(t("已完成课程：${progress?.completedLessons ?: 0} 课", "已完成課程：${progress?.completedLessons ?: 0} 課"))
                    Text(t("正确率：${accuracyText(progress)}", "正確率：${accuracyText(progress)}"))
                    LinearProgressIndicator(
                        progress = { ((progress?.currentDay ?: 1) / 7f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = onStartLesson,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(t("开始今日课程", "開始今日課程"))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDiagnostic,
                    modifier = Modifier.weight(1f)
                ) { Text(t("入门诊断", "入門診斷")) }

                OutlinedButton(
                    onClick = onReview,
                    modifier = Modifier.weight(1f)
                ) { Text(t("错题本 ($openMistakeCount)", "錯題本 ($openMistakeCount)")) }
            }

            OutlinedButton(
                onClick = onSettings,
                modifier = Modifier.fillMaxWidth()
            ) { Text(t("设置", "設定")) }
        }
    }
}

private fun accuracyText(progress: ProgressEntity?): String {
    val total = progress?.totalAttempts ?: 0
    if (total == 0) return "0%"
    val correct = progress?.totalCorrect ?: 0
    return "${(correct * 100 / total)}%"
}
