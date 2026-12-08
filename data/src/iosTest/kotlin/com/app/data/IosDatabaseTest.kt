package com.app.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.app.data.local.InstantMechanicDatabase
import com.app.data.local.mechanic.MechanicEntity
import com.app.data.local.serviceRequest.RequestSyncStatus
import com.app.data.local.serviceRequest.ServiceRequestEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Runs the real Room database on iOS, where no app screen uses it until phase 6. */
class IosDatabaseTest {

    private val database = Room
        .inMemoryDatabaseBuilder<InstantMechanicDatabase>()
        .setDriver(BundledSQLiteDriver())
        .build()

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun replaceMechanicsSwapsTheCacheAndSortsByDistance() = runTest {
        val dao = database.mechanicDao()
        dao.replaceMechanics(listOf(createMechanic("old", 1.0)))

        dao.replaceMechanics(
            listOf(createMechanic("far", 9.5), createMechanic("near", 0.5))
        )

        val cached = dao.observeMechanics().first()
        assertEquals(listOf("near", "far"), cached.map { it.id })
        assertEquals(listOf("Battery", "Brakes & Clutch"), cached.first().services)
    }

    @Test
    fun syncStatusIsStoredAndQueried() = runTest {
        val dao = database.serviceRequestDao()
        dao.insertRequest(createRequest("request-1"))
        dao.insertRequest(createRequest("request-2"))

        dao.updateSyncStatus("request-1", RequestSyncStatus.SYNCED, null)
        dao.updateSyncStatus("request-2", RequestSyncStatus.FAILED, "No internet")

        val unsynced = dao.getUnsyncedRequests(RequestSyncStatus.SYNCED).single()
        assertEquals("request-2", unsynced.requestId)
        assertEquals(RequestSyncStatus.FAILED, unsynced.syncStatus)
        assertEquals("No internet", unsynced.lastSyncError)
    }

    private fun createMechanic(id: String, distanceKm: Double) = MechanicEntity(
        id = id,
        name = "Garage $id",
        rating = 4.5,
        reviewCount = 10,
        distanceKm = distanceKm,
        location = "Indirapuram",
        address = "Shop 14",
        services = listOf("Battery", "Brakes & Clutch"),
        openTime = "09:00",
        closeTime = "20:00",
        phoneNumber = "+919876543210"
    )

    private fun createRequest(requestId: String) = ServiceRequestEntity(
        requestId = requestId,
        mechanicId = "m_01",
        customerName = "Shubh",
        phoneNumber = "9876543210",
        vehicleNumber = "UP16AB1234",
        selectedService = "Battery",
        problemDescription = "Car is not starting",
        syncStatus = RequestSyncStatus.PENDING,
        createdAtEpochMillis = 1_000L
    )
}
