plugins {
    alias(libs.plugins.instantmechanic.kmp.library)
}

kotlin {
    android {
        namespace = "com.app.domain"
    }

    sourceSets {
        commonMain.dependencies {
            // api: Flow and LocalTime are part of this module's public functions.
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
        }
    }
}
