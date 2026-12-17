# 拼音打字入门 App — Android 项目骨架

基于《拼音打字入门 App 产品需求文档》生成的最小可运行骨架。目标是把 PRD 中的 P0 学习闭环落成可继续开发的 Android 工程。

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
│       │       ├── MainViewModel.kt
│       │       ├── component/PinyinKeyboard.kt
│       │       ├── navigation/AppNavHost.kt
│       │       ├── screen/   # 首页、诊断、课程、错题、设置
│       │       └── theme/    # Compose 主题
│       └── res/values/
└── README.md
```

## 已构建 APK

Debug APK 已成功构建，位置：

- 项目内：`app/build/outputs/apk/debug/app-debug.apk`
- 工作区副本：`../pinyin-typing-debug.apk`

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
