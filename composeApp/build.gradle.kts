plugins {
    alias(libs.plugins.instantmechanic.kmp.library)
    alias(libs.plugins.instantmechanic.compose.multiplatform)
}

kotlin {
    android {
        namespace = "com.app.instantmechanic.shared"
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
}

compose.resources {
    packageOfResClass = "com.app.instantmechanic.resources"
}
