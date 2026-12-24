package com.vehicledashboard.feature.vehicles.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.data.repository.VehicleRepository
import com.vehicledashboard.core.domain.GetSortedVehiclesUseCase
import com.vehicledashboard.core.model.Vehicle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VehiclesViewModel @Inject constructor(
    getSortedVehicles: GetSortedVehiclesUseCase,
    private val vehicleRepository: VehicleRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VehiclesUiState>(VehiclesUiState.Loading)
    val uiState: StateFlow<VehiclesUiState> = _uiState.asStateFlow()

    private val _effects = Channel<VehiclesEffect>(Channel.BUFFERED)
    val effects: Flow<VehiclesEffect> = _effects.receiveAsFlow()

    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            getSortedVehicles().collect(::showVehicles)
        }
        refresh()
    }

    fun onIntent(intent: VehiclesIntent) {
        when (intent) {
            VehiclesIntent.Refresh -> refresh()
            is VehiclesIntent.OpenVehicle ->
                _effects.trySend(VehiclesEffect.NavigateToDetails(intent.vehicleId))
        }
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _uiState.update { state ->
                when (state) {
                    is VehiclesUiState.Success -> state.copy(isRefreshing = true)
                    else -> VehiclesUiState.Loading
                }
            }
            val result = vehicleRepository.refreshVehicles()
            if (result is Result.Error) showError(result.error)
            _uiState.update { state ->
                if (state is VehiclesUiState.Success) state.copy(isRefreshing = false) else state
            }
        }
    }

    private fun showVehicles(vehicles: List<Vehicle>) {
        _uiState.update { state ->
            VehiclesUiState.Success(
                vehicles = vehicles,
                isRefreshing = (state as? VehiclesUiState.Success)?.isRefreshing ?: false,
            )
        }
    }

    /**
     * Vehicles that are already shown stay on screen when a refresh fails.
     */
    private fun showError(error: DataError) {
        if (_uiState.value is VehiclesUiState.Success) {
            _effects.trySend(VehiclesEffect.ShowRefreshError(error))
        } else {
            _uiState.value = VehiclesUiState.Error(error)
        }
    }
}
