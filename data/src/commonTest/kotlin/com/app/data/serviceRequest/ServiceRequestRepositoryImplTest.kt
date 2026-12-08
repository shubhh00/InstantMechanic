package com.app.data.serviceRequest

import com.app.data.IdGenerator
import com.app.data.local.serviceRequest.RequestSyncStatus
import com.app.data.local.serviceRequest.ServiceRequestDao
import com.app.data.local.serviceRequest.ServiceRequestEntity
import com.app.data.mapper.toDto
import com.app.domain.model.ServiceRequest
import com.app.domain.repository.SubmissionOutcome
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class ServiceRequestRepositoryImplTest {

    private val remoteDataSource = FakeRemoteDataSource()
    private val serviceRequestDao = FakeServiceRequestDao()

    private val repository = ServiceRequestRepositoryImpl(
        remoteDataSource = remoteDataSource,
        serviceRequestDao = serviceRequestDao,
        idGenerator = IdGenerator { "request-new" },
        clock = object : Clock {
            override fun now() = Instant.fromEpochMilliseconds(5_000L)
        }
    )

    @Test
    fun `submitRequest uploads successfully and returns submitted`() = runTest {
        // The request must already be saved locally when the upload starts.
        remoteDataSource.onSubmit = {
            assertEquals(
                RequestSyncStatus.PENDING,
                serviceRequestDao.rows.single().syncStatus
            )
        }

        val result = repository.submitRequest(createRequest())

        assertEquals(SubmissionOutcome.SUBMITTED, result)

        val saved = serviceRequestDao.rows.single()
        assertEquals("request-new", saved.requestId)
        assertEquals(5_000L, saved.createdAtEpochMillis)
        assertEquals(RequestSyncStatus.SYNCED, saved.syncStatus)
        assertEquals(null, saved.lastSyncError)
        assertEquals(
            listOf("request-new" to saved.toDto()),
            remoteDataSource.submitted
        )
    }

    @Test
    fun `submitRequest saves locally and returns queued when upload fails`() = runTest {
        remoteDataSource.onSubmit = { throw IOException("No internet") }

        val result = repository.submitRequest(createRequest())

        assertEquals(SubmissionOutcome.QUEUED, result)

        val saved = serviceRequestDao.rows.single()
        assertEquals(RequestSyncStatus.FAILED, saved.syncStatus)
        assertEquals("No internet", saved.lastSyncError)
        assertEquals(1, remoteDataSource.submitted.size)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `submitRequest gives up after 8 seconds and returns queued`() = runTest {
        remoteDataSource.onSubmit = { awaitCancellation() }

        val result = repository.submitRequest(createRequest())

        assertEquals(SubmissionOutcome.QUEUED, result)
        assertEquals(8_000L, currentTime)

        val saved = serviceRequestDao.rows.single()
        assertEquals(RequestSyncStatus.FAILED, saved.syncStatus)
        assertEquals("Upload timed out", saved.lastSyncError)
    }

    @Test
    fun `submitRequest rethrows cancellation and leaves the request pending`() = runTest {
        remoteDataSource.onSubmit = { throw CancellationException("Screen closed") }

        assertFailsWith<CancellationException> {
            repository.submitRequest(createRequest())
        }

        assertEquals(
            RequestSyncStatus.PENDING,
            serviceRequestDao.rows.single().syncStatus
        )
    }

    @Test
    fun `syncPendingRequests uploads failed request and marks it synced`() = runTest {
        serviceRequestDao.insertRequest(
            createEntity("request-123", RequestSyncStatus.FAILED)
        )

        assertTrue(repository.syncPendingRequests())

        val saved = serviceRequestDao.rows.single()
        assertEquals(RequestSyncStatus.SYNCED, saved.syncStatus)
        assertEquals(null, saved.lastSyncError)
        assertEquals(
            listOf("request-123"),
            remoteDataSource.submitted.map { (id, _) -> id }
        )
    }

    @Test
    fun `syncPendingRequests returns false when retry fails but still tries the rest`() = runTest {
        serviceRequestDao.insertRequest(
            createEntity("request-1", RequestSyncStatus.FAILED)
        )
        serviceRequestDao.insertRequest(
            createEntity("request-2", RequestSyncStatus.PENDING)
        )
        remoteDataSource.onSubmit = { requestId ->
            if (requestId == "request-1") throw IOException("Still offline")
        }

        assertFalse(repository.syncPendingRequests())

        assertEquals(
            listOf(RequestSyncStatus.FAILED, RequestSyncStatus.SYNCED),
            serviceRequestDao.rows.map { it.syncStatus }
        )
    }

    @Test
    fun `syncPendingRequests returns true when there are no unsynced requests`() = runTest {
        serviceRequestDao.insertRequest(
            createEntity("request-123", RequestSyncStatus.SYNCED)
        )

        assertTrue(repository.syncPendingRequests())

        assertTrue(remoteDataSource.submitted.isEmpty())
    }

    private fun createRequest(): ServiceRequest {
        return ServiceRequest(
            mechanicId = "m_01",
            customerName = "Shubh",
            phoneNumber = "9876543210",
            vehicleNumber = "UP16AB1234",
            selectedService = "Battery",
            problemDescription = "Car is not starting"
        )
    }

    private fun createEntity(
        requestId: String,
        syncStatus: RequestSyncStatus
    ): ServiceRequestEntity {
        return ServiceRequestEntity(
            requestId = requestId,
            mechanicId = "m_01",
            customerName = "Shubh",
            phoneNumber = "9876543210",
            vehicleNumber = "UP16AB1234",
            selectedService = "Battery",
            problemDescription = "Car is not starting",
            syncStatus = syncStatus,
            createdAtEpochMillis = 1_000L,
            lastSyncError = "Previous network failure"
        )
    }
}

private class FakeRemoteDataSource : ServiceRequestRemoteDataSource {

    val submitted = mutableListOf<Pair<String, ServiceRequestDto>>()
    var onSubmit: suspend (requestId: String) -> Unit = {}

    override suspend fun submitRequest(
        requestId: String,
        request: ServiceRequestDto
    ) {
        submitted += requestId to request
        onSubmit(requestId)
    }
}

private class FakeServiceRequestDao : ServiceRequestDao {

    private val state = MutableStateFlow<List<ServiceRequestEntity>>(emptyList())

    val rows: List<ServiceRequestEntity> get() = state.value

    override suspend fun insertRequest(request: ServiceRequestEntity) {
        state.update { it + request }
    }

    override fun observeRequests(): Flow<List<ServiceRequestEntity>> = state

    override suspend fun getUnsyncedRequests(
        syncedStatus: RequestSyncStatus
    ): List<ServiceRequestEntity> {
        return rows.filter { it.syncStatus != syncedStatus }
    }

    override suspend fun updateSyncStatus(
        requestId: String,
        syncStatus: RequestSyncStatus,
        errorMessage: String?
    ): Int {
        val matches = rows.count { it.requestId == requestId }
        state.update { requests ->
            requests.map {
                if (it.requestId == requestId) {
                    it.copy(syncStatus = syncStatus, lastSyncError = errorMessage)
                } else {
                    it
                }
            }
        }
        return matches
    }
}
