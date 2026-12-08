package com.app.instantmechanic.platform

import kotlinx.coroutines.flow.StateFlow

/** Uploads saved service requests in the background. */
interface SyncScheduler {
    fun scheduleSync()
}

interface AnalyticsTracker {
    fun log(event: String, params: Map<String, String>)
}

interface CrashReporter {
    fun record(throwable: Throwable)
}

interface FeatureFlags {
    val videoConsultationEnabled: StateFlow<Boolean>
}
