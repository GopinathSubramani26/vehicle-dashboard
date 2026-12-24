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
import kotlinx.coroutines.flow.onStart

/**
 * A repository whose saved data and server answers are set by the test.
 */
class TestVehicleRepository : VehicleRepository {
    val savedVehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val savedDetails = MutableStateFlow<VehicleDetails?>(null)

    var vehiclesResult: Result<List<Vehicle>> = Result.Error(DataError.Unknown)
    var detailsResult: Result<VehicleDetails> = Result.Error(DataError.Unknown)
    var responseDelayMillis = 0L
    var savedDataDelayMillis = 0L

    var refreshCount = 0
        private set
    val requestedVehicleIds = mutableListOf<String>()

    override val vehicles: Flow<List<Vehicle>> =
        savedVehicles.onStart { delay(savedDataDelayMillis) }

    override fun getVehicleDetails(id: String): Flow<VehicleDetails?> =
        savedDetails.onStart { delay(savedDataDelayMillis) }

    override suspend fun refreshVehicles(): Result<Unit> {
        refreshCount++
        delay(responseDelayMillis)
        return vehiclesResult.map { savedVehicles.value = it }
    }

    override suspend fun refreshVehicleDetails(id: String): Result<Unit> {
        requestedVehicleIds += id
        delay(responseDelayMillis)
        return detailsResult.map { savedDetails.value = it }
    }
}
