plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.habibi.voiceassistant"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.habibi.voiceassistant"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0-offline"
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("com.github.k2-fsa.sherpa-onnx:sherpa-onnx:v2.0.4")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
