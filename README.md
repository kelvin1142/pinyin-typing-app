# 拼音打字入门 App — Android（題流版）

基於《拼音打字入門 App 產品需求文檔》生成的可運行 Android 工程。

## 現行設計：題流 + Brutalist 視覺（v0.2）

2026-12-18 改版，取代早期「每日一課 / Day 1-7」：

### 交互：一題接一題過
- 打開 App 即進入題流，無選課、無通關、無「明日再來」
- 答啱 → 短暫展示正確 → 自動滑入下一題
- 答錯 → 題卡抖動 + 紅框 + 揭示正確答案 → 該題重新入隊尾，稍後再遇
- 頂部題號 `001` 一路跳，連擊 `×N`、正確率、最長連擊實時統計
- 題型混合：聽音辨拼 / 看字打拼（內建鍵帽）/ 拼音選字 / 跟讀對比

### 視覺：Brutalist / raw
- 暖近黑底 `#14110D` + 單一琥珀強調 `#FFB020` + 語義紅橙 `#FF5C3A`
- 裸粗邊框、硬偏移陰影、超大黑色標題、等寬數字
- 固定暗色，不跟隨系統淺色
- 高對比（正文 `#F4ECDC` on `#14110D` ≈ 14:1），觸控目標 ≥ 48dp

> 完整可點按的 HTML 高保真原型喺 `../pinyin-prototype/index.html`（含語音朗讀、四種題型、答對自動過題）。Compose 版用系统字型 + Black 字重模擬展示字；若要 1:1 還原 Archivo Black / IBM Plex Mono，之後放入 `res/font` 真字型檔。

## 技术栈

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- Room（本机存储）
- SharedPreferences（设置）
- Android TextToSpeech（标准音频降级方案）
- MediaRecorder / MediaPlayer（本机录音与回放）

版本基线：AGP 8.5.2、Kotlin 2.0.20、Gradle 8.7、compileSdk 35、minSdk 26。

## 目录结构

```text
pinyin-typing-app/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/pinyintyping/
│       │   ├── MainActivity.kt
│       │   ├── audio/
│       │   │   ├── AndroidTts.kt
│       │   │   └── AudioRecorder.kt
│       │   ├── data/
│   │   │   ├── db/          # Room 实体、DAO、数据库
│       │   │   ├── model/   # 课程/练习模型与首周种子数据
│       │   │   └── repo/    # 仓库与设置
│       │   └── ui/
│       │       ├── MainViewModel.kt    # 題流引擎（佇列 / 答啱自動過 / 錯題回隊）
│       │       ├── component/PinyinKeyboard.kt
│       │       ├── navigation/AppNavHost.kt
│       │       ├── screen/   # FlowScreen（題流主頁）、ReviewScreen、SettingsScreen
│       │       └── theme/    # Brutalist 色彩 / 字階 / 主題
│       └── res/values/
└── README.md
```

## 自動升級（公開更新，零設定）

Repo 已設為公開，App 啟動時直接打 GitHub Releases API 檢查新版，**唔使任何 token、唔使設定**。

### 用家體驗
App 啟動 → 自動檢查 → 有新版彈窗（版本 + 更新內容 + 進度條）→「立即更新」→ 背景下載 APK → 拉起系統安裝畫面。
首次安裝需喺系統授權「安裝未知應用程式」。

> Android 保安限制：App 唔可以背景靜默安裝（除非系統簽名/Root），最後一步必需用戶撳確認。

### 固定簽名（v0.2.2 起）
v0.2.0 係本機 debug key 簽名、v0.2.1 係 Actions 隨機 debug key 簽名 → 兩者不同，會出「安裝失敗 (-7) 簽名不同」。
v0.2.2 起本地同 CI 都用**同一條固定 keystore** (`signing/pinyin-release.keystore`，已在 `.gitignore`)：
- 本地：`local.properties` 存 `key.store` / `key.store.password` / `key.alias` / `key.password`
- CI：GitHub Secrets `KEYSTORE_BASE64` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD`
- 已驗證本地 APK 與 CI Release APK 證書 SHA-256 一致：`b9b7260bcfec292b385dc8554c56c040ce8c98cd689922ddcd05ffe84816dd89`

> 已裝舊版（0.2.0 / 0.2.1）嘅用家：**需要卸載舊版一次**，再裝 v0.2.2；之後所有版本簽名一致，可正常覆蓋升級。

### 發新版本（你自己操作）
```bash
cd pinyin-typing-app
git tag v0.3.0
git push origin v0.3.0
```
GitHub Actions 自動：build APK → 建立公開 Release（body 內嵌 version.json）→ 上傳 APK asset。App 下次啟動就 detected。

> versionCode 由 tag 語意化計算（v0.2.2 → 202），確保單調遞增且與 versionName 對應。

### 現況
- 已有公開 Release：`v0.2.4`（含 APK asset，固定簽名）
- APK 內無任何 token
- 仓库 = 公開，APK 公開可下載

### 音頻（v0.2.4 起）
原本只用系統 TTS，部分 Android 機冇中文語音包就會冇聲。現在所有題目音頻已打包入 APK：
- `res/raw/<exercise_id>.wav`（21 條，普通話，16kHz 16-bit PCM，約 432KB）
- `noCompress` 確保 raw 不被 aapt 壓縮
- `MediaPlayer` 先試 `openRawResourceFd`，失敗就複製到 cacheDir 用路徑播
- 明確 `AudioAttributes(USAGE_MEDIA, CONTENT_TYPE_SPEECH)` + AudioFocus
- 慢速用 `playbackParams` 0.78x
- TTS 只係最後後備；`Log.w("AudioPlayer", ...)` 可查失敗原因

## 已构建 APK

APK 位置：

- 项目内：`app/build/outputs/apk/debug/app-debug.apk`
- 工作区副本：`../pinyin-typing-v0.2.2.apk`、`../pinyin-typing-debug.apk`

可直接把 APK 传到 Android 手机安装。首次安装需在系统设置中允许“安装未知来源应用”。

APK 为 Debug 版本，使用系统 TTS 作为普通话音频降级方案；正式发布版建议替换为人声标准音频并生成正式签名包。

## 运行方式

### 1. 用 Android Studio 打开

1. 打开 Android Studio（建议 Hedgehog 或更新版本）。
2. 选择 `Open`，打开目录 `pinyin-typing-app/`。
3. 首次同步时 Gradle 会按 `gradle/wrapper/gradle-wrapper.properties` 下载 Gradle 8.7。
4. 安装 Android SDK 35，并配置 JDK 17。
5. 连接 Android 8.0+ 真机或启动模拟器。
6. 点击运行 `app`。

> 项目已包含 `gradle-wrapper.jar`、`gradlew` 与 `gradlew.bat`，无需手动生成 wrapper。

### 2. 命令行

```bash
cd pinyin-typing-app
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

## 已实现的 P0 闭环

- 首次启动无需注册，直接进入本机学习。
- 首页显示 Day 进度、完成课数、正确率、错题数。
- 入门诊断：4 题简化版，覆盖听音、拼写、真实输入。
- 每日课程：7 日种子课程，可开始、答题、反馈、下一题、完成。
- 题型：
  - 听音选拼音
  - App 内建拼音键盘拼写（`v/ü` 键）
  - 系统输入法真实输入挑战（可切换讯飞拼音，校验最终汉字）
  - 本机录音与回放
- 音频：系统 TTS 播放标准普通话，支持正常/慢速切换。
- 错题本：错误自动入库，可标记已掌握。
- 设置：繁体/简体、慢速音频、隐私说明、重置进度。
- Room 本地保存进度、尝试记录、错题。
- 录音仅存本机 `filesDir`，不上传。

## 与 PRD 的差异（重要）

| PRD 要求 | 当前骨架实现 | 说明 |
|---|---|---|
| 真人标准普通话音频 | 系统 TTS | 骨架阶段保证可运行；正式版需替换为随包音频资源 |
| 3 分钟 15–20 题诊断 | 4 题简化诊断 | 题型骨架已具备，后续补题即可 |
| 完整 100–200 音节/词语 | 7 日精简种子数据 | 内容团队审校后扩充 |
| 动画角色 | 暂未实现 | PRD 中为 P1；骨架先保证学习闭环 |
| AI 发音评分 | 未实现 | PRD 中为 P2 |
| 云同步/帐号 | 未实现 | MVP 明确不做 |

## 后续开发建议

1. 把 `SeedData.kt` 迁到 JSON 或数据库，由内容团队维护。
2. 把 `AndroidTts` 替换为 `res/raw` 或 `assets/audio/` 的真人音频播放器。
3. 在 `AppDao` 增加错题间隔复习时间表，完善 `next_review_at`。
4. 增设 `DiagnosticScreen` 的 15–20 题版本，输出“听音混淆/拼写/键盘/选字”分型。
5. 用 Lottie 接入轻量角色反馈动画。
6. 增加讯飞输入法版本测试矩阵与专项自动化用例。

## 构建说明

已使用本地下载的 JDK 17、Gradle 8.7、Android SDK 35 成功执行 `:app:assembleDebug`，构建无 Kotlin 警告。
