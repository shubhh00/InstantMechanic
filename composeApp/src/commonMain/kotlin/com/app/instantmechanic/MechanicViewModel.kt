package com.app.instantmechanic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.domain.model.Mechanic
import com.app.domain.model.isOpenNow
import com.app.domain.repository.MechanicRepository
import com.app.domain.repository.NetworkUnavailableException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MechanicListFilter {
    NEARBY,
    OPEN_NOW
}

enum class RefreshFailure {
    OFFLINE,
    OTHER
}

data class MechanicUiState(
    val mechanics: List<Mechanic> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: MechanicListFilter = MechanicListFilter.NEARBY,
    val visibleMechanics: List<Mechanic> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val refreshFailure: RefreshFailure? = null
) {
    // Worked out from the current list, which can arrive from the cache after a failed refresh.
    val errorMessage: String?
        get() = when (refreshFailure) {
            null -> null

            RefreshFailure.OFFLINE -> if (mechanics.isEmpty()) {
                "Unable to load mechanics. Check your internet connection."
            } else {
                "You're offline. Showing saved mechanics."
            }

            RefreshFailure.OTHER -> if (mechanics.isEmpty()) {
                "Unable to load mechanics. Please try again later."
            } else {
                "Couldn't update the list. Showing saved mechanics."
            }
        }
}

class MechanicViewModel(
    private val repository: MechanicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MechanicUiState())

    val uiState: StateFlow<MechanicUiState> = _uiState.asStateFlow()

    init {
        observeCachedMechanics()
        refreshMechanics()
    }

    private fun observeCachedMechanics() {
        viewModelScope.launch {
            repository.observeMechanics().collect { mechanics ->
                _uiState.update { currentState ->
                    currentState.copy(
                        mechanics = mechanics,
                        visibleMechanics = filterMechanics(
                            mechanics = mechanics,
                            query = currentState.searchQuery,
                            selectedFilter = currentState.selectedFilter
                        ),
                        isInitialLoading = if (mechanics.isNotEmpty()) {
                            false
                        } else {
                            currentState.isInitialLoading
                        }
                    )
                }
            }
        }
    }

    fun refreshMechanics() {
        viewModelScope.launch {
            val hasCachedData = _uiState.value.mechanics.isNotEmpty()

            _uiState.update {
                it.copy(
                    isInitialLoading = !hasCachedData,
                    isRefreshing = hasCachedData,
                    refreshFailure = null
                )
            }

            try {
                repository.refreshMechanics()

                _uiState.update {
                    it.copy(
                        isInitialLoading = false,
                        isRefreshing = false,
                        refreshFailure = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isInitialLoading = false,
                        isRefreshing = false,
                        refreshFailure = if (error is NetworkUnavailableException) {
                            RefreshFailure.OFFLINE
                        } else {
                            RefreshFailure.OTHER
                        }
                    )
                }
            }
        }
    }

    private fun filterMechanics(
        mechanics: List<Mechanic>,
        query: String,
        selectedFilter: MechanicListFilter
    ): List<Mechanic> {
        val normalizedQuery = query.trim()

        return mechanics
            .asSequence()
            .filter { mechanic ->
                normalizedQuery.isBlank() ||
                        mechanic.name.contains(
                            normalizedQuery,
                            ignoreCase = true
                        ) ||
                        mechanic.services.any { service ->
                            service.contains(
                                normalizedQuery,
                                ignoreCase = true
                            )
                        }
            }
            .filter { mechanic ->
                when (selectedFilter) {
                    MechanicListFilter.NEARBY -> true
                    MechanicListFilter.OPEN_NOW ->
                        mechanic.isOpenNow()
                }
            }
            .sortedBy { mechanic ->
                mechanic.distanceKm
            }
            .toList()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { currentState ->
            currentState.copy(
                searchQuery = query,
                visibleMechanics = filterMechanics(
                    mechanics = currentState.mechanics,
                    query = query,
                    selectedFilter = currentState.selectedFilter
                )
            )
        }
    }

    fun onFilterSelected(filter: MechanicListFilter) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedFilter = filter,
                visibleMechanics = filterMechanics(
                    mechanics = currentState.mechanics,
                    query = currentState.searchQuery,
                    selectedFilter = filter
                )
            )
        }
    }

    fun clearSearch() {
        onSearchQueryChanged("")
    }

    fun showNearbyMechanics() {
        _uiState.update { currentState ->
            currentState.copy(
                searchQuery = "",
                selectedFilter = MechanicListFilter.NEARBY,
                visibleMechanics = filterMechanics(
                    mechanics = currentState.mechanics,
                    query = "",
                    selectedFilter =
                        MechanicListFilter.NEARBY
                )
            )
        }
    }
}