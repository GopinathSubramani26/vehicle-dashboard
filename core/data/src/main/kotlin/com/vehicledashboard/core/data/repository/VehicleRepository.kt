package com.vehicledashboard.core.data.repository

import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import kotlinx.coroutines.flow.Flow

/**
 * Reads come from the data saved on the device. Refreshing updates that data from the server, and
 * a failed refresh leaves it unchanged.
 */
interface VehicleRepository {
    /**
     * The saved vehicles, which are empty until the first successful refresh.
     */
    val vehicles: Flow<List<Vehicle>>

    /**
     * The saved details of one vehicle, or null when they were never loaded.
     */
    fun getVehicleDetails(id: String): Flow<VehicleDetails?>

    suspend fun refreshVehicles(): Result<Unit>

    suspend fun refreshVehicleDetails(id: String): Result<Unit>
}
