import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Adds Compose Multiplatform to a module that uses `instantmechanic.kmp.library`. */
class ComposeMultiplatformConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
            extensions.configure<KotlinMultiplatformExtension> {
                targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                    // Without this, composeResources are missing from the APK.
                    androidResources {
                        enable = true
                    }
                }

                sourceSets.commonMain.dependencies {
                    implementation(libs.library("compose-multiplatform-runtime"))
                    implementation(libs.library("compose-multiplatform-foundation"))
                    implementation(libs.library("compose-multiplatform-material3"))
                    implementation(libs.library("compose-multiplatform-ui"))
                    implementation(libs.library("compose-multiplatform-components-resources"))
                    implementation(libs.library("compose-multiplatform-ui-tooling-preview"))
                }
            }
        }

        pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
            dependencies.add(
                "androidRuntimeClasspath",
                libs.library("compose-multiplatform-ui-tooling")
            )
        }
    }
}
