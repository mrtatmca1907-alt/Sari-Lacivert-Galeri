plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.atmaca.hashtag"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.atmaca.hashtag"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "1.2"
        val apiBaseUrl = providers.gradleProperty("hashtagApiBaseUrl").orElse("")
        buildConfigField("String", "HASHTAG_API_BASE_URL", "\"\u0024{apiBaseUrl.get()}\"")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures { compose = true; buildConfig = true }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
}
