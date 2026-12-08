package com.app.data.mechanic

import com.app.data.api.MechanicApi
import com.app.data.local.mechanic.MechanicDao
import com.app.data.local.mechanic.MechanicEntity
import com.app.data.mockHttpClient
import com.app.domain.repository.NetworkUnavailableException
import io.ktor.client.HttpClient
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MechanicRepositoryImplTest {

    private val dao = FakeMechanicDao()

    @Test
    fun `refresh replaces the saved mechanics`() = runTest {
        dao.upsertMechanics(listOf(savedMechanic))

        createRepository(mockHttpClient("""{"m_02":{"name":"New Garage"}}"""))
            .refreshMechanics()

        assertEquals(listOf("m_02"), dao.observeMechanics().first().map { it.id })
    }

    @Test
    fun `refresh reports an unreachable server and keeps the saved mechanics`() = runTest {
        dao.upsertMechanics(listOf(savedMechanic))
        val repository = createRepository(
            mockHttpClient("") { throw IOException("No network") }
        )

        assertFailsWith<NetworkUnavailableException> {
            repository.refreshMechanics()
        }
        assertEquals(listOf(savedMechanic), dao.observeMechanics().first())
    }

    @Test
    fun `refresh doesn't report a server error as being offline`() = runTest {
        dao.upsertMechanics(listOf(savedMechanic))
        val repository = createRepository(
            mockHttpClient("{}", status = HttpStatusCode.InternalServerError)
        )

        assertFailsWith<ServerResponseException> {
            repository.refreshMechanics()
        }
        assertEquals(listOf(savedMechanic), dao.observeMechanics().first())
    }

    private fun createRepository(httpClient: HttpClient) = MechanicRepositoryImpl(
        remoteDataSource = MechanicRemoteDataSource(MechanicApi(httpClient)),
        mechanicDao = dao
    )

    private companion object {
        val savedMechanic = MechanicEntity(
            id = "m_01",
            name = "Saved Garage",
            rating = 4.5,
            reviewCount = 10,
            distanceKm = 1.0,
            location = "Noida",
            address = "Shop 1",
            services = listOf("Battery"),
            openTime = "09:00",
            closeTime = "20:00",
            phoneNumber = "9876543210"
        )
    }
}

private class FakeMechanicDao : MechanicDao {

    private val mechanics = MutableStateFlow(emptyList<MechanicEntity>())

    override fun observeMechanics(): Flow<List<MechanicEntity>> = mechanics

    override suspend fun getMechanicById(mechanicId: String): MechanicEntity? =
        mechanics.value.find { it.id == mechanicId }

    override suspend fun upsertMechanics(mechanics: List<MechanicEntity>) {
        this.mechanics.value += mechanics
    }

    override suspend fun deleteAllMechanics() {
        mechanics.value = emptyList()
    }
}
