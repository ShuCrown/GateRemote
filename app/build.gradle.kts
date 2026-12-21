plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ── 版本号读取（来源: version.properties，由 CI 工作流管理递增）──
val versionFile = rootProject.file("version.properties")

fun readVersionCode(): Int {
    if (!versionFile.exists()) return 1
    return versionFile.readLines()
        .firstOrNull { it.startsWith("VERSION_CODE=") }
        ?.substringAfter("=")
        ?.trim()
        ?.toIntOrNull() ?: 1
}

fun readVersionName(): String {
    if (!versionFile.exists()) return "0.1.0"
    return versionFile.readLines()
        .firstOrNull { it.startsWith("VERSION_NAME=") }
        ?.substringAfter("=")
        ?.trim()
        ?.ifEmpty { null } ?: "0.1.0"
}

val appVersionCode = readVersionCode()
val appVersionName = readVersionName()

println("📦 Current version: $appVersionName (code $appVersionCode)")

android {
    namespace = "com.example.gateremote"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.gateremote"
        minSdk = 24
        targetSdk = 34
        versionCode = appVersionCode
        versionName = appVersionName
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.4.8"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2023.05.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.9.0")
    implementation("androidx.activity:activity-compose:1.7.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:1.0.1")
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
