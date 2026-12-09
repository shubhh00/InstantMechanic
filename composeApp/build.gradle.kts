plugins {
    alias(libs.plugins.instantmechanic.kmp.library)
    alias(libs.plugins.instantmechanic.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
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

    sourceSets {
        commonMain.dependencies {
            implementation(project(":domain"))

            implementation(libs.compose.multiplatform.material.icons.extended)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.koin.compose.viewmodel)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        iosMain.dependencies {
            // Android gets :data through androidApp; on iOS this module starts Koin itself.
            implementation(project(":data"))
        }
        iosTest.dependencies {
            // UI tests run on iOS only: on Android they would need Robolectric.
            implementation(libs.compose.multiplatform.ui.test)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

compose.resources {
    packageOfResClass = "com.app.instantmechanic.resources"
}
