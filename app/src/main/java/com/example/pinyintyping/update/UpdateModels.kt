package com.example.pinyintyping.update

/** GitHub Release 上載嘅 version.json（Actions 自動生成） */
data class VersionManifest(
    val versionCode: Int,
    val versionName: String,
    val changelog: String,
    val apkAssetName: String
)

/** 升級检查結果 */
sealed class UpdateResult {
    data class Available(val manifest: VersionManifest, val downloadUrl: String) : UpdateResult()
    object UpToDate : UpdateResult()
    object Skipped : UpdateResult()          // 未設 token / 開發環境
    data class Error(val message: String) : UpdateResult()
}

/** 下載進度 */
data class DownloadProgress(
    val isDownloading: Boolean,
    val percent: Int,
    val done: Boolean = false,
    val error: String? = null
)
