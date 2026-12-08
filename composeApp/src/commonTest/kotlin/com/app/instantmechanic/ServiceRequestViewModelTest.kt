package com.app.instantmechanic

import androidx.lifecycle.viewModelScope
import com.app.domain.model.ServiceRequest
import com.app.domain.repository.ServiceRequestRepository
import com.app.domain.repository.SubmissionOutcome
import com.app.instantmechanic.platform.AnalyticsTracker
import com.app.instantmechanic.platform.CrashReporter
import com.app.instantmechanic.platform.SyncScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ServiceRequestViewModelTest {

    private var scheduledSyncs = 0
    private val events = mutableListOf<Pair<String, Map<String, String>>>()
    private val recordedErrors = mutableListOf<Throwable>()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a sent request is reported without another sync`() {
        val viewModel = createViewModel { SubmissionOutcome.SUBMITTED }
        scheduledSyncs = 0

        viewModel.submitRequest(request)

        assertEquals(
            ServiceRequestUiState.Success(queuedForSync = false),
            viewModel.uiState.value
        )
        assertEquals(0, scheduledSyncs)
        assertEquals(
            listOf("service_request_created" to mapOf("sync_status" to "sent")),
            events
        )
    }

    @Test
    fun `a queued request schedules a sync`() {
        val viewModel = createViewModel { SubmissionOutcome.QUEUED }
        scheduledSyncs = 0

        viewModel.submitRequest(request)

        assertEquals(
            ServiceRequestUiState.Success(queuedForSync = true),
            viewModel.uiState.value
        )
        assertEquals(1, scheduledSyncs)
        assertEquals(
            listOf("service_request_created" to mapOf("sync_status" to "queued")),
            events
        )
    }

    @Test
    fun `leaving during the upload schedules a sync`() {
        val viewModel = createViewModel { awaitCancellation() }
        viewModel.submitRequest(request)
        scheduledSyncs = 0

        // What happens when the screen is closed.
        viewModel.viewModelScope.cancel()

        assertEquals(1, scheduledSyncs)
        assertEquals(emptyList(), recordedErrors)
    }

    @Test
    fun `a failure is recorded and shown`() {
        val error = IllegalStateException("Disk full")
        val viewModel = createViewModel { throw error }

        viewModel.submitRequest(request)

        assertEquals(listOf<Throwable>(error), recordedErrors)
        assertEquals(
            ServiceRequestUiState.Error("Disk full"),
            viewModel.uiState.value
        )
    }

    private fun createViewModel(
        submit: suspend () -> SubmissionOutcome
    ) = ServiceRequestViewModel(
        repository = object : ServiceRequestRepository {
            override suspend fun submitRequest(request: ServiceRequest) = submit()
            override suspend fun syncPendingRequests() = true
        },
        syncScheduler = object : SyncScheduler {
            override fun scheduleSync() {
                scheduledSyncs++
            }
        },
        analytics = object : AnalyticsTracker {
            override fun log(event: String, params: Map<String, String>) {
                events += event to params
            }
        },
        crashReporter = object : CrashReporter {
            override fun record(throwable: Throwable) {
                recordedErrors += throwable
            }
        }
    )

    private companion object {
        val request = ServiceRequest(
            mechanicId = "m_01",
            customerName = "Test",
            phoneNumber = "9876543210",
            vehicleNumber = "DL01AB1234",
            selectedService = "Battery",
            problemDescription = "Won't start"
        )
    }
}
