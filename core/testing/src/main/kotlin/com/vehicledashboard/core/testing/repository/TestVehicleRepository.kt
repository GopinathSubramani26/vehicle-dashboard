package com.vehicledashboard.core.testing.repository

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.data.repository.VehicleRepository
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

/**
 * A repository whose answers are set by the test.
 */
class TestVehicleRepository : VehicleRepository {
    private val loadedVehicles = MutableStateFlow<List<Vehicle>?>(null)

    var vehiclesResult: Result<List<Vehicle>> = Result.Error(DataError.Unknown)
    var detailsResult: Result<VehicleDetails> = Result.Error(DataError.Unknown)

    override val vehicles: Flow<List<Vehicle>> = loadedVehicles.filterNotNull()

    override suspend fun refreshVehicles(): Result<Unit> = when (val result = vehiclesResult) {
        is Result.Success -> {
            loadedVehicles.value = result.data
            Result.Success(Unit)
        }
        is Result.Error -> result
    }

    override suspend fun getVehicleDetails(id: String): Result<VehicleDetails> = detailsResult
}
