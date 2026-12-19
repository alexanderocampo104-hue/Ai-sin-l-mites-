plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.aisinlimites"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.aisinlimites"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.2-local"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    // IA local en el teléfono: sin API, sin Firebase, sin internet.
    // Conviene fijar la última versión concreta de Google Maven en vez de latest.release.
    implementation("com.google.ai.edge.litertlm:litertlm-android:latest.release")

    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
}
