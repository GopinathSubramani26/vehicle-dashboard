package com.vehicledashboard.feature.vehicledetails.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.data.repository.VehicleRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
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

@HiltViewModel(assistedFactory = VehicleDetailsViewModel.Factory::class)
class VehicleDetailsViewModel @AssistedInject constructor(
    private val vehicleRepository: VehicleRepository,
    @Assisted private val vehicleId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VehicleDetailsUiState>(VehicleDetailsUiState.Loading)
    val uiState: StateFlow<VehicleDetailsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<VehicleDetailsEffect>(Channel.BUFFERED)
    val effects: Flow<VehicleDetailsEffect> = _effects.receiveAsFlow()

    private var refreshJob: Job? = null

    init {
        refresh()
    }

    fun onIntent(intent: VehicleDetailsIntent) {
        when (intent) {
            VehicleDetailsIntent.Refresh -> refresh()
        }
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _uiState.update { state ->
                when (state) {
                    is VehicleDetailsUiState.Success -> state.copy(isRefreshing = true)
                    else -> VehicleDetailsUiState.Loading
                }
            }
            when (val result = vehicleRepository.getVehicleDetails(vehicleId)) {
                is Result.Success -> _uiState.value = VehicleDetailsUiState.Success(result.data)
                is Result.Error -> showError(result.error)
            }
        }
    }

    /**
     * Details that are already shown stay on screen when a refresh fails.
     */
    private fun showError(error: DataError) {
        val state = _uiState.value
        if (state is VehicleDetailsUiState.Success) {
            _uiState.value = state.copy(isRefreshing = false)
            _effects.trySend(VehicleDetailsEffect.ShowRefreshError(error))
        } else {
            _uiState.value = VehicleDetailsUiState.Error(error)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(vehicleId: String): VehicleDetailsViewModel
    }
}
