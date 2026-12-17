package com.example.pinyintyping.update

import android.content.Context
import com.example.pinyintyping.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

/**
 * 自動升級：
 * 1) 打 GitHub API 拎最新 release（私有 repo 用 fine-grained token）
 * 2) release body 內嵌 version.json（{versionCode,versionName,changelog,apkAssetName}）
 * 3) 比 versionCode > 目前 → 拎 apk asset 嘅 authenticated download URL
 * 4) 下載 APK 到 cacheDir/update/，交返 FileProvider 安裝
 */
class UpdateRepository(
    private val context: Context,
    private val tokenProvider: () -> String
) {

    private val apiBase = "https://api.github.com/repos/${BuildConfig.UPDATE_OWNER}/${BuildConfig.UPDATE_REPO}"
    private val token: String get() = tokenProvider()

    suspend fun checkUpdate(): UpdateResult = withContext(Dispatchers.IO) {
        if (token.isBlank()) return@withContext UpdateResult.Skipped

        try {
            val conn = openApi("$apiBase/releases/latest")
            val code = conn.responseCode
            if (code == 404) {
                conn.disconnect()
                return@withContext UpdateResult.UpToDate   // 未有 release
            }
            if (code != 200) {
                val msg = readBody(conn).take(200)
                conn.disconnect()
                return@withContext UpdateResult.Error("HTTP $code: $msg")
            }

            val json = JSONObject(readBody(conn))
            conn.disconnect()

            // 從 release body 解析 version.json 區塊（```json ... ```）
            val body = json.optString("body", "")
            val manifest = parseManifestFromBody(body)
                ?: return@withContext UpdateResult.Error("release body 無 version.json")

            if (manifest.versionCode <= BuildConfig.VERSION_CODE) {
                return@withContext UpdateResult.UpToDate
            }

            // 拎 APK asset 嘅 download URL（需 Accept: application/octet-stream）
            val assets = json.optJSONArray("assets")
            var downloadUrl: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    if (a.optString("name") == manifest.apkAssetName) {
                        downloadUrl = a.optString("browser_download_url")
                        break
                    }
                }
            }
            if (downloadUrl == null) {
                return@withContext UpdateResult.Error("release 無 APK asset：${manifest.apkAssetName}")
            }

            UpdateResult.Available(manifest, downloadUrl)
        } catch (e: Exception) {
            UpdateResult.Error(e.message ?: "檢查更新失敗")
        }
    }

    /** 下載 APK；回呼進度 0..100。返回本機檔案。 */
    suspend fun downloadApk(
        url: String,
        onProgress: (Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "update").apply { mkdirs() }
        val out = File(dir, "app-update.apk")
        if (out.exists()) out.delete()

        val conn = URL(url).openConnection() as HttpURLConnection
        conn.apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/octet-stream")
            // 私有 repo：browser_download_url 需要 token 先攞到
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("User-Agent", "pinyin-typing-updater")
            connectTimeout = 15000
            readTimeout = 30000
            instanceFollowRedirects = true
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("下載失敗 HTTP $code")

            val total = conn.contentLength
            val input = conn.inputStream
            val outStream = FileOutputStream(out)
            val buf = ByteArray(8192)
            var read: Int
            var sum = 0L
            var lastPct = -1
            while (input.read(buf).also { read = it } != -1) {
                outStream.write(buf, 0, read)
                sum += read
                if (total > 0) {
                    val pct = (sum * 100 / total).toInt()
                    if (pct != lastPct) { onProgress(pct); lastPct = pct }
                }
            }
            outStream.flush(); outStream.close(); input.close()
            if (out.length() < 100_000) throw IllegalStateException("APK 檔案過細，可能下載到錯誤頁")
            onProgress(100)
            out
        } finally {
            conn.disconnect()
        }
    }

    private fun openApi(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("User-Agent", "pinyin-typing-updater")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            connectTimeout = 15000
            readTimeout = 15000
        }

    private fun readBody(conn: HttpURLConnection): String {
        val reader = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8))
        return reader.use { it.readText() }
    }

    /** 支援 release body 直接用 JSON，或用 ```json fenced block 包住。 */
    private fun parseManifestFromBody(body: String): VersionManifest? {
        val trimmed = body.trim()
        val jsonText = if (trimmed.startsWith("{")) {
            trimmed
        } else {
            val start = trimmed.indexOf("```json")
            if (start < 0) return null
            val from = trimmed.indexOf('\n', start) + 1
            val end = trimmed.indexOf("```", from)
            if (end < 0) return null
            trimmed.substring(from, end).trim()
        }
        return try {
            val o = JSONObject(jsonText)
            VersionManifest(
                versionCode = o.getInt("versionCode"),
                versionName = o.getString("versionName"),
                changelog = o.optString("changelog", "Bug fixes"),
                apkAssetName = o.optString("apkAssetName", "pinyin-typing-debug.apk")
            )
        } catch (e: Exception) {
            null
        }
    }
}
