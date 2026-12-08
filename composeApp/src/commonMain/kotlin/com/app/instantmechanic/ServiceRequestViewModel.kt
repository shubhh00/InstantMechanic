package com.app.instantmechanic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.domain.model.ServiceRequest
import com.app.domain.repository.ServiceRequestRepository
import com.app.domain.repository.SubmissionOutcome
import com.app.instantmechanic.platform.AnalyticsTracker
import com.app.instantmechanic.platform.CrashReporter
import com.app.instantmechanic.platform.SyncScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ServiceRequestUiState {

    data object Idle : ServiceRequestUiState

    data object Loading : ServiceRequestUiState

    data class Success(
        val queuedForSync: Boolean
    ) : ServiceRequestUiState

    data class Error(
        val message: String
    ) : ServiceRequestUiState
}

class ServiceRequestViewModel(
    private val repository: ServiceRequestRepository,
    private val syncScheduler: SyncScheduler,
    private val analytics: AnalyticsTracker,
    private val crashReporter: CrashReporter
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<ServiceRequestUiState>(ServiceRequestUiState.Idle)

    val uiState: StateFlow<ServiceRequestUiState> =
        _uiState.asStateFlow()

    init {
        // Recovers requests left unsynced after process death or an app restart.
        syncScheduler.scheduleSync()
    }

    fun submitRequest(request: ServiceRequest) {
        viewModelScope.launch {
            _uiState.value = ServiceRequestUiState.Loading

            try {
                val outcome = repository.submitRequest(request)

                val queuedForSync =
                    outcome == SubmissionOutcome.QUEUED

                if (queuedForSync) {
                    syncScheduler.scheduleSync()
                }

                analytics.log(
                    event = "service_request_created",
                    params = mapOf(
                        "sync_status" to if (queuedForSync) "queued" else "sent"
                    )
                )
                _uiState.value = ServiceRequestUiState.Success(
                    queuedForSync = queuedForSync
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = ServiceRequestUiState.Error(
                    message = exception.message
                        ?: "Unable to save service request"
                )
            } catch (exception: Exception) {
                crashReporter.record(exception)
                _uiState.value = ServiceRequestUiState.Error(
                    message = exception.message
                        ?: "Unable to save service request"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = ServiceRequestUiState.Idle
    }
}