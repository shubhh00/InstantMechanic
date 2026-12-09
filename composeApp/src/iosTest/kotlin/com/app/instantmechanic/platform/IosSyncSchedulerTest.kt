package com.app.instantmechanic.platform

import com.app.domain.model.ServiceRequest
import com.app.domain.repository.ServiceRequestRepository
import com.app.domain.repository.SubmissionOutcome
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IosSyncSchedulerTest {

    @Test
    fun eachScheduleSyncsAndAFailureDoesNotStopLaterSyncs() = runTest {
        val repository = FakeServiceRequestRepository(failuresLeft = 1)
        val scheduler = IosSyncScheduler(repository, scope = this)

        scheduler.scheduleSync()
        scheduler.scheduleSync()
        advanceUntilIdle()

        assertEquals(2, repository.syncCalls)
    }
}

private class FakeServiceRequestRepository(
    private var failuresLeft: Int
) : ServiceRequestRepository {

    var syncCalls = 0

    override suspend fun submitRequest(request: ServiceRequest): SubmissionOutcome =
        error("not used")

    override suspend fun syncPendingRequests(): Boolean {
        syncCalls++
        if (failuresLeft > 0) {
            failuresLeft--
            error("server unavailable")
        }
        return true
    }
}
