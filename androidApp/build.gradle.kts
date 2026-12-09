import java.util.Properties

plugins {
    alias(libs.plugins.instantmechanic.android.application)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

// Agora keys come from the git-ignored local.properties. Without them the app
// builds, and the video call fails at runtime with a clear message.
val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}
val agoraAppId = localProperties.getProperty("AGORA_APP_ID").orEmpty()
val agoraRtcUid = localProperties.getProperty("AGORA_RTC_UID").orEmpty().toIntOrNull() ?: 1001
val agoraTempToken = localProperties.getProperty("AGORA_TEMP_TOKEN").orEmpty()

android {
    namespace = "com.app.instantmechanic"

    defaultConfig {
        applicationId = "com.app.instantmechanic"
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "AGORA_APP_ID", "\"$agoraAppId\"")
        buildConfigField("int", "AGORA_RTC_UID", agoraRtcUid.toString())
        buildConfigField("String", "AGORA_TEMP_TOKEN", "\"$agoraTempToken\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":composeApp"))
    implementation(project(":data"))
    implementation(project(":domain"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.koin.android)
    implementation(libs.koin.androidx.workmanager)
    implementation(libs.koin.compose.viewmodel)

    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.agora.rtc)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.config)
    implementation(libs.firebase.messaging)

    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
