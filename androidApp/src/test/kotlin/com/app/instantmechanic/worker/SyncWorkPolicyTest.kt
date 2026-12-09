package com.app.instantmechanic.worker

import androidx.work.ExistingWorkPolicy
import androidx.work.WorkInfo
import kotlin.test.Test
import kotlin.test.assertEquals

class SyncWorkPolicyTest {

    @Test
    fun aRetryWaitingOutItsBackoffIsReplaced() {
        assertEquals(ExistingWorkPolicy.REPLACE, syncWorkPolicy(listOf(WorkInfo.State.ENQUEUED)))
    }

    @Test
    fun aRunningSyncIsKeptAndANewRunQueuedAfterIt() {
        assertEquals(
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            syncWorkPolicy(listOf(WorkInfo.State.RUNNING))
        )
    }

    @Test
    fun withNoSyncOrAFinishedOneANewSyncStarts() {
        assertEquals(ExistingWorkPolicy.REPLACE, syncWorkPolicy(emptyList()))
        assertEquals(ExistingWorkPolicy.REPLACE, syncWorkPolicy(listOf(WorkInfo.State.SUCCEEDED)))
    }
}
