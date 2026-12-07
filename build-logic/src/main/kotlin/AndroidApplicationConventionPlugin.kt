import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Defaults for the Android app module. Kotlin support is built into AGP 9. */
class AndroidApplicationConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<ApplicationExtension> {
            compileSdk {
                version = release(libs.intVersion("androidCompileSdk")) {
                    minorApiLevel = libs.intVersion("androidCompileSdkMinor")
                }
            }

            defaultConfig {
                minSdk = libs.intVersion("androidMinSdk")
                targetSdk = libs.intVersion("androidTargetSdk")
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }

            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_11
                targetCompatibility = JavaVersion.VERSION_11
            }

            buildFeatures {
                compose = true
            }
        }
    }
}
