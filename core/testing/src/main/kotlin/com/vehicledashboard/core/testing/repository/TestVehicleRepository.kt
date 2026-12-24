package com.vehicledashboard.core.testing.repository

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.common.result.map
import com.vehicledashboard.core.data.repository.VehicleRepository
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import kotlinx.coroutines.delay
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
    var responseDelayMillis = 0L

    var refreshCount = 0
        private set
    val requestedVehicleIds = mutableListOf<String>()

    override val vehicles: Flow<List<Vehicle>> = loadedVehicles.filterNotNull()

    override suspend fun refreshVehicles(): Result<Unit> {
        refreshCount++
        delay(responseDelayMillis)
        return vehiclesResult.map { loadedVehicles.value = it }
    }

    override suspend fun getVehicleDetails(id: String): Result<VehicleDetails> {
        requestedVehicleIds += id
        delay(responseDelayMillis)
        return detailsResult
    }
}
