import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// 讀取本地設定（key store 等，已列入 .gitignore）
val localProps = Properties()
val localPropsFile = rootProject.file("local.properties")
if (localPropsFile.exists()) {
    localProps.load(localPropsFile.inputStream())
}

// 版本號來自 version.properties（CI 可用 tag 覆蓋，確保 app 與 Release 一致）
val versionProps = Properties()
val versionFile = rootProject.file("version.properties")
if (versionFile.exists()) {
    versionProps.load(versionFile.inputStream())
}

// 簽名：本地用 local.properties；CI 用環境變數（由 GitHub Secrets 提供）
val signingStorePath = System.getenv("KEYSTORE_FILE") ?: localProps.getProperty("key.store", "")
val signingStorePassword = System.getenv("KEYSTORE_PASSWORD") ?: localProps.getProperty("key.store.password", "")
val signingKeyAlias = System.getenv("KEY_ALIAS") ?: localProps.getProperty("key.alias", "")
val signingKeyPassword = System.getenv("KEY_PASSWORD") ?: localProps.getProperty("key.password", "")
val hasSigning = signingStorePath.isNotBlank() &&
    rootProject.file(signingStorePath).exists() &&
    signingStorePassword.isNotBlank() && signingKeyAlias.isNotBlank() && signingKeyPassword.isNotBlank()

android {
    namespace = "com.example.pinyintyping"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.pinyintyping"
        minSdk = 26
        targetSdk = 35
        versionCode = System.getenv("ANDROID_VERSION_CODE")?.toIntOrNull()
            ?: versionProps.getProperty("VERSION_CODE", "2").toInt()
        versionName = System.getenv("ANDROID_VERSION_NAME")
            ?: versionProps.getProperty("VERSION_NAME", "0.2.0")

        // 升級來源（公開資訊）
        buildConfigField("String", "UPDATE_OWNER", "\"kelvin1142\"")
        buildConfigField("String", "UPDATE_REPO", "\"pinyin-typing-app\"")
    }

    signingConfigs {
        if (hasSigning) {
            create("fixed") {
                storeFile = rootProject.file(signingStorePath)
                storePassword = signingStorePassword
                keyAlias = signingKeyAlias
                keyPassword = signingKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            // 用固定簽名：本地同 CI 簽名一致，先至可以覆蓋升級
            if (hasSigning) signingConfig = signingConfigs.getByName("fixed")
        }
        release {
            if (hasSigning) signingConfig = signingConfigs.getByName("fixed")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    androidResources {
        // 音頻唔可以被 AAPT 壓縮，否則 MediaPlayer.create(resId) 開唔到 raw fd
        noCompress.add("m4a")
        noCompress.add("wav")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
