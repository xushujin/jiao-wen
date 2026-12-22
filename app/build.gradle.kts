import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

fun parseVersionName(name: String): Triple<Int, Int, Int> {
    val match = Regex("^(\\d+)\\.(\\d+)\\.(\\d+)$").matchEntire(name)
        ?: throw GradleException("appVersionName 必须为 MAJOR.MINOR.PATCH 格式，当前值：$name")
    val major = match.groupValues[1].toInt()
    val minor = match.groupValues[2].toInt()
    val patch = match.groupValues[3].toInt()
    if (minor > 99 || patch > 99) {
        throw GradleException("appVersionName 的 MINOR 与 PATCH 必须在 0..99 之间，当前值：$name")
    }
    return Triple(major, minor, patch)
}

val appVersionName = providers.gradleProperty("appVersionName").orElse("1.0.0").get()
val (major, minor, patch) = parseVersionName(appVersionName)
val appVersionCode = providers.gradleProperty("appVersionCode").map { raw ->
    raw.toIntOrNull() ?: throw GradleException("appVersionCode 必须为整数，当前值：$raw")
}.orElse(major * 10000 + minor * 100 + patch).get()

val updateRepo = providers.gradleProperty("updateRepo").orElse("hatim/jiao-wen").get()
val updateRepoParts = updateRepo.split("/")
if (updateRepoParts.size != 2 || updateRepoParts.any { it.isBlank() }) {
    throw GradleException("updateRepo 必须为 owner/repo 格式，当前值：$updateRepo")
}
val updateApiBase = providers.gradleProperty("updateApiBase").orElse("https://api.github.com").get().trimEnd('/')

val minSdkVersion = 28
val targetSdkVersion = 37
val techStack = "Kotlin ${libs.versions.kotlin.get()} · Jetpack Compose BOM ${libs.versions.composeBom.get()} · Material 3 · Room ${libs.versions.room.get()} · DataStore ${libs.versions.datastore.get()} · Coroutines ${libs.versions.coroutines.get()} · AGP ${libs.versions.agp.get()} · Gradle ${gradle.gradleVersion}"
val supportRange = "Android 9 (API $minSdkVersion) – Android 17 (API $targetSdkVersion)"

// 签名通道一：本地 keystore.properties；签名通道二：CI 环境变量。
// 同一字段本地文件优先，缺失字段可由环境变量补齐；只要配置了任意一项，就必须四项齐全。
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.isFile) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

fun signingValue(localKey: String, envKey: String): String? =
    keystoreProperties.getProperty(localKey)?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv(envKey)?.trim()?.takeIf { it.isNotEmpty() }

val releaseStoreFileRaw = signingValue("storeFile", "ANDROID_KEYSTORE_FILE")
val releaseStorePassword = signingValue("storePassword", "ANDROID_KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "ANDROID_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "ANDROID_KEY_PASSWORD")

val signingFields = listOf(
    "storeFile / ANDROID_KEYSTORE_FILE" to releaseStoreFileRaw,
    "storePassword / ANDROID_KEYSTORE_PASSWORD" to releaseStorePassword,
    "keyAlias / ANDROID_KEY_ALIAS" to releaseKeyAlias,
    "keyPassword / ANDROID_KEY_PASSWORD" to releaseKeyPassword,
)
val signingConfigured = signingFields.any { it.second != null }
if (signingConfigured) {
    val missing = signingFields.filter { it.second == null }.map { it.first }
    if (missing.isNotEmpty()) {
        throw GradleException("Release 签名配置不完整，缺少：${missing.joinToString("、")}")
    }
}
val releaseStoreFile = releaseStoreFileRaw?.let { raw ->
    val file = File(raw)
    if (file.isAbsolute) file else rootProject.file(raw)
}
if (releaseStoreFile != null && !releaseStoreFile.isFile) {
    throw GradleException("找不到 Release keystore：${releaseStoreFile.absolutePath}")
}
val hasReleaseSigning = releaseStoreFile != null &&
    releaseStorePassword != null &&
    releaseKeyAlias != null &&
    releaseKeyPassword != null

android {
    namespace = "com.jiaowen.app"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.jiaowen.app"
        minSdk = minSdkVersion
        targetSdk = targetSdkVersion
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "UPDATE_REPO_OWNER", "\"${updateRepoParts[0]}\"")
        buildConfigField("String", "UPDATE_REPO_NAME", "\"${updateRepoParts[1]}\"")
        buildConfigField("String", "UPDATE_API_BASE", "\"$updateApiBase\"")
        buildConfigField("String", "TECH_STACK", "\"$techStack\"")
        buildConfigField("String", "SUPPORT_RANGE", "\"$supportRange\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = false
    }

    sourceSets {
        getByName("androidTest") {
            // 让 MigrationTestHelper 能读取导出的 Room schema（1.json / 2.json）
            assets.directories.add("$projectDir/schemas")
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = true
        warningsAsErrors = true
        checkReleaseBuilds = true
        checkDependencies = false
    }
}

kotlin {
    compilerOptions {
        allWarningsAsErrors = true
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

// 在配置阶段拦截未配置签名的 Release 产物构建，避免误产出未签名的安装包；
// 不写入任务 action，保证 Gradle 配置缓存可正常序列化。
val requestedReleaseArtifact = gradle.startParameter.taskNames.any { requested ->
    when (requested.substringAfterLast(':')) {
        "assembleRelease", "bundleRelease", "assemble", "bundle", "build" -> true
        else -> false
    }
}
if (requestedReleaseArtifact && !hasReleaseSigning) {
    throw GradleException(
        "Release 构建需要签名。请在项目根目录配置 keystore.properties，或设置 " +
            "ANDROID_KEYSTORE_FILE、ANDROID_KEYSTORE_PASSWORD、ANDROID_KEY_ALIAS、ANDROID_KEY_PASSWORD 环境变量。",
    )
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    // Lifecycle 2.11.1 传递依赖 kotlinx-serialization-core 1.7.3，而 Room 2.8.5 的
    // room-migration（仅 androidTest 使用 MigrationTestHelper）需要 1.8.1 以上；
    // 显式对齐到最新稳定版，避免 androidTest 运行时出现 AbstractMethodError。
    implementation(libs.kotlinx.serialization.core)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
