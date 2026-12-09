package com.app.instantmechanic.platform

import com.app.domain.repository.ServiceRequestRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * iOS: not implemented: background sync. Requests are sent while the app is open,
 * one sync at a time. Sending them in the background needs BGTaskScheduler.
 */
class IosSyncScheduler(
    private val repository: ServiceRequestRepository,
    private val scope: CoroutineScope
) : SyncScheduler {

    private val mutex = Mutex()

    override fun scheduleSync() {
        scope.launch {
            mutex.withLock {
                try {
                    repository.syncPendingRequests()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    // The requests stay saved and are tried again on the next sync.
                    println("Service request sync failed: $error")
                }
            }
        }
    }
}

/** iOS: not implemented: analytics. The Firebase iOS SDK needs CocoaPods or SPM, which this project doesn't use. */
class NoOpAnalyticsTracker : AnalyticsTracker {
    override fun log(event: String, params: Map<String, String>) = Unit
}

/** iOS: not implemented: crash reporting, for the same reason as analytics. Errors are printed to the log. */
class PrintCrashReporter : CrashReporter {
    override fun record(throwable: Throwable) {
        println("Recorded error: $throwable")
    }
}

/** iOS: not implemented: Remote Config. Video calls are Android-only, so the flag is always off. */
class IosFeatureFlags : FeatureFlags {
    private val _videoConsultationEnabled = MutableStateFlow(false)

    override val videoConsultationEnabled: StateFlow<Boolean> =
        _videoConsultationEnabled.asStateFlow()
}
