package com.vehicledashboard.core.data.repository

import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import kotlinx.coroutines.flow.Flow

interface VehicleRepository {
    /**
     * The last loaded vehicles. Emits nothing until the first successful refresh.
     */
    val vehicles: Flow<List<Vehicle>>

    /**
     * Loads the vehicles again. On failure, [vehicles] keeps the last loaded ones.
     */
    suspend fun refreshVehicles(): Result<Unit>

    /**
     * Loads the details of one vehicle and updates that vehicle in [vehicles].
     */
    suspend fun getVehicleDetails(id: String): Result<VehicleDetails>
}
