package com.example.pinyintyping.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pinyintyping.ui.theme.Accent
import com.example.pinyintyping.ui.theme.AccentInk
import com.example.pinyintyping.ui.theme.BorderStrong
import com.example.pinyintyping.ui.theme.Danger
import com.example.pinyintyping.ui.theme.Muted
import com.example.pinyintyping.ui.theme.Surface
import com.example.pinyintyping.ui.theme.TextPrimary
import com.example.pinyintyping.update.DownloadProgress
import com.example.pinyintyping.update.UpdateResult

/**
 * 升級提示：Brutalist 風格（裸框 + 琥珀確認）。
 * - 啟動檢查到新版 → 顯示
 * - 下載中顯示進度條，完成後拉起系統安裝
 */
@Composable
fun UpdateDialog(
    update: UpdateResult.Available,
    download: DownloadProgress,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!download.isDownloading) onDismiss() },
        containerColor = Surface,
        title = {
            Column {
                Text("有新版本", fontSize = 22.sp, fontWeight = FontWeight.Black, color = TextPrimary)
                Text(
                    "v${update.manifest.versionName}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = Accent
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("更新內容", fontSize = 12.sp, color = Muted)
                Text(
                    update.manifest.changelog,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderStrong.copy(alpha = 0.25f))
                        .background(Surface)
                        .padding(12.dp)
                )
                if (download.isDownloading) {
                    Text("下載中 ${download.percent}%", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Accent)
                    LinearProgressIndicator(
                        progress = { download.percent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = Accent
                    )
                }
                download.error?.let {
                    Text("下載失敗：$it", fontSize = 12.sp, color = Danger)
                }
                Text(
                    "首次安装需授權「安裝未知應用程式」。",
                    fontSize = 11.sp,
                    color = Muted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !download.isDownloading,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
                shape = RoundedCornerShape(2.dp)
            ) {
                Text(if (download.isDownloading) "下載中…" else "立即更新")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !download.isDownloading) {
                Text("稍後", color = Muted)
            }
        }
    )
}
