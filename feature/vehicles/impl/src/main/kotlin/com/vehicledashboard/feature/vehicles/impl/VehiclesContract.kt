package com.vehicledashboard.feature.vehicles.impl

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.model.Vehicle

sealed interface VehiclesUiState {
    data object Loading : VehiclesUiState
    data class Error(val error: DataError) : VehiclesUiState
    data class Success(
        val vehicles: List<Vehicle>,
        val isRefreshing: Boolean = false,
        // True when the last refresh failed, so the shown data is the saved one.
        val isOutdated: Boolean = false,
    ) : VehiclesUiState
}

sealed interface VehiclesIntent {
    data object Refresh : VehiclesIntent
    data class OpenVehicle(val vehicleId: String) : VehiclesIntent
}

/**
 * Things that happen once and are not part of the state.
 */
sealed interface VehiclesEffect {
    data class ShowRefreshError(val error: DataError) : VehiclesEffect
    data class NavigateToDetails(val vehicleId: String) : VehiclesEffect
}
