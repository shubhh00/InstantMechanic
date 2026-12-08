package com.app.instantmechanic.platform

import android.os.Bundle
import com.app.instantmechanic.BuildConfig
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FirebaseAnalyticsTracker(
    private val analytics: FirebaseAnalytics
) : AnalyticsTracker {

    override fun log(event: String, params: Map<String, String>) {
        analytics.logEvent(
            event,
            Bundle().apply {
                params.forEach { (key, value) -> putString(key, value) }
            }
        )
    }
}

class CrashlyticsReporter(
    private val crashlytics: FirebaseCrashlytics
) : CrashReporter {

    override fun record(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }
}

/** Fetches once per app launch, when first injected. */
class RemoteConfigFeatureFlags(
    private val remoteConfig: FirebaseRemoteConfig
) : FeatureFlags {

    private val _videoConsultationEnabled = MutableStateFlow(true)

    override val videoConsultationEnabled: StateFlow<Boolean> =
        _videoConsultationEnabled.asStateFlow()

    init {
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(
                if (BuildConfig.DEBUG) 0L else 3600L
            )
            .build()

        remoteConfig.setConfigSettingsAsync(settings)
            .addOnCompleteListener {
                remoteConfig.setDefaultsAsync(
                    mapOf(VIDEO_CONSULTATION_ENABLED to true)
                ).addOnCompleteListener { defaultsTask ->
                    if (defaultsTask.isSuccessful) {
                        readFlags()
                    }

                    remoteConfig.fetchAndActivate()
                        .addOnCompleteListener { fetchTask ->
                            if (fetchTask.isSuccessful) {
                                readFlags()
                            }
                        }
                }
            }
    }

    private fun readFlags() {
        _videoConsultationEnabled.value =
            remoteConfig.getBoolean(VIDEO_CONSULTATION_ENABLED)
    }

    private companion object {
        const val VIDEO_CONSULTATION_ENABLED = "video_consultation_enabled"
    }
}
