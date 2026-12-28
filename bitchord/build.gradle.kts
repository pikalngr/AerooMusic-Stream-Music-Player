import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    id("org.jetbrains.kotlin.plugin.serialization")
}

// Public YouTube web client key used by the PoToken WebView. Kept out of git
// (local.properties is ignored) because GitHub secret scanning blocks it.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val bitChordGoogleApiKey = (
    localProperties.getProperty("BITCHORD_GOOGLE_API_KEY")
        ?: System.getenv("BITCHORD_GOOGLE_API_KEY")
        ?: ""
    ).trim()

android {
    namespace = "com.music.bitchord.shared"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        minSdk = 26
        buildConfigField(
            "String",
            "BITCHORD_GOOGLE_API_KEY",
            "\"${bitChordGoogleApiKey.replace("\"", "\\\"")}\"",
        )
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api("io.ktor:ktor-client-core:3.5.2")
    api("io.ktor:ktor-client-okhttp:3.5.2")
    api("io.ktor:ktor-client-websockets:3.5.2")
    api("io.ktor:ktor-client-content-negotiation:3.5.2")
    api("io.ktor:ktor-serialization-kotlinx-json:3.5.2")
    api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("org.jsoup:jsoup:1.22.2")
    implementation("com.github.MetrolistGroup.innertubex:innertubex-android:v0.14.0")
    implementation(libs.newpipe.extractor)
    implementation(libs.okhttp)
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("androidx.collection:collection:1.5.0")
    compileOnly("com.microsoft.onnxruntime:onnxruntime:1.20.0")
}
