plugins {
    alias(libs.plugins.instantmechanic.android.application)
}

android {
    namespace = "com.app.instantmechanic"

    defaultConfig {
        // Phase 5: change to "com.app.instantmechanic" when this module replaces :app.
        // Until then the suffix stops the placeholder from overwriting the real app.
        applicationId = "com.app.instantmechanic.kmp"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":composeApp"))
    implementation(libs.androidx.activity.compose)
}
