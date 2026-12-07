import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Shared KMP library setup: Android, iosArm64 and iosSimulatorArm64.
 * Modules only set their own `namespace` and dependencies.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")

        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(libs.intVersion("jvmToolchain"))

            targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                compileSdk {
                    version = release(libs.intVersion("androidCompileSdk")) {
                        minorApiLevel = libs.intVersion("androidCompileSdkMinor")
                    }
                }
                minSdk = libs.intVersion("androidMinSdk")

                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }

                // Off by default in this plugin. Runs commonTest on the JVM
                // through the testAndroidHostTest task.
                withHostTest {}
            }

            iosArm64()
            iosSimulatorArm64()

            sourceSets.commonTest.dependencies {
                implementation(libs.library("kotlin-test"))
            }
        }
    }
}
