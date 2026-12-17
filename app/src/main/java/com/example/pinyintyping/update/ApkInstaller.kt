package com.example.pinyintyping.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** 用 FileProvider 把本機 APK 交給系統安裝器（Android 8+ 需用戶授權「安裝未知應用」）。 */
object ApkInstaller {
    fun install(context: Context, apk: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context.applicationContext,
            "${context.packageName}.fileprovider",
            apk
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
