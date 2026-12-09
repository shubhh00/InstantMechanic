package com.app.instantmechanic.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.app.instantmechanic.platform.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ServiceRequestSyncScheduler(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : SyncScheduler {

    override fun scheduleSync() {
        scope.launch {
            val workManager = WorkManager.getInstance(context)

            val currentStates = runCatching {
                workManager.getWorkInfosForUniqueWork(SYNC_WORK_NAME).get().map { it.state }
            }.getOrDefault(emptyList())

            workManager.enqueueUniqueWork(
                SYNC_WORK_NAME,
                syncWorkPolicy(currentStates),
                buildSyncRequest()
            )
        }
    }

    private fun buildSyncRequest() =
        OneTimeWorkRequestBuilder<ServiceRequestSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

    private companion object {
        const val SYNC_WORK_NAME =
            "service-request-sync"
    }
}

/**
 * A sync that is waiting, possibly out a long retry backoff, is replaced so
 * new requests are sent as soon as there is a network. A running sync is left
 * alone, because it may be mid-upload, and a new run is queued after it to
 * pick up requests saved since it started.
 */
internal fun syncWorkPolicy(currentStates: List<WorkInfo.State>): ExistingWorkPolicy =
    if (WorkInfo.State.RUNNING in currentStates) {
        ExistingWorkPolicy.APPEND_OR_REPLACE
    } else {
        ExistingWorkPolicy.REPLACE
    }
