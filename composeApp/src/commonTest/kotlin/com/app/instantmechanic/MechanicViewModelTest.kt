package com.app.instantmechanic

import com.app.domain.model.Mechanic
import com.app.domain.repository.MechanicRepository
import com.app.domain.repository.NetworkUnavailableException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class MechanicViewModelTest {

    private val repository = FakeMechanicRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `offline message changes when saved mechanics arrive after the failure`() {
        repository.refreshError = NetworkUnavailableException(Exception("No network"))

        val viewModel = MechanicViewModel(repository)

        assertEquals(
            "Unable to load mechanics. Check your internet connection.",
            viewModel.uiState.value.errorMessage
        )

        repository.mechanics.value = listOf(garage)

        assertEquals(
            "You're offline. Showing saved mechanics.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `a server error isn't shown as being offline`() {
        repository.refreshError = IllegalStateException("Permission denied")

        val viewModel = MechanicViewModel(repository)

        assertEquals(
            "Unable to load mechanics. Please try again later.",
            viewModel.uiState.value.errorMessage
        )

        repository.mechanics.value = listOf(garage)

        assertEquals(
            "Couldn't update the list. Showing saved mechanics.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `a successful retry clears the message`() {
        repository.refreshError = NetworkUnavailableException(Exception("No network"))
        val viewModel = MechanicViewModel(repository)

        repository.refreshError = null
        viewModel.refreshMechanics()

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `Open Now keeps 24 hour garages and leaves out those without hours`() {
        val alwaysOpen = garage.copy(id = "open", openTime = "00:00", closeTime = "24:00")
        val noHours = garage.copy(id = "unknown", openTime = "", closeTime = "")
        repository.mechanics.value = listOf(alwaysOpen, noHours)
        val viewModel = MechanicViewModel(repository)

        assertEquals(listOf(alwaysOpen, noHours), viewModel.uiState.value.visibleMechanics)

        viewModel.onFilterSelected(MechanicListFilter.OPEN_NOW)

        assertEquals(listOf(alwaysOpen), viewModel.uiState.value.visibleMechanics)
    }

    private companion object {
        val garage = Mechanic(id = "m_01", name = "Sharma Auto Works")
    }
}

private class FakeMechanicRepository : MechanicRepository {

    val mechanics = MutableStateFlow(emptyList<Mechanic>())
    var refreshError: Exception? = null

    override fun observeMechanics(): Flow<List<Mechanic>> = mechanics

    override suspend fun refreshMechanics() {
        refreshError?.let { throw it }
    }

    override suspend fun getMechanic(id: String): Mechanic? =
        mechanics.value.find { it.id == id }
}
