package com.vehicledashboard.feature.vehicledetails.impl

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.model.VehicleDetails

sealed interface VehicleDetailsUiState {
    data object Loading : VehicleDetailsUiState
    data class Error(val error: DataError) : VehicleDetailsUiState
    data class Success(
        val details: VehicleDetails,
        val isRefreshing: Boolean = false,
        // True when the last refresh failed, so the shown data is the saved one.
        val isOutdated: Boolean = false,
    ) : VehicleDetailsUiState
}

sealed interface VehicleDetailsIntent {
    data object Refresh : VehicleDetailsIntent
}

/**
 * Things that happen once and are not part of the state.
 */
sealed interface VehicleDetailsEffect {
    data class ShowRefreshError(val error: DataError) : VehicleDetailsEffect
}
