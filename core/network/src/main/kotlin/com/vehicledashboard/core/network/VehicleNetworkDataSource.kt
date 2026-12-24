package com.vehicledashboard.core.network

import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.network.model.NetworkVehicle

interface VehicleNetworkDataSource {
    suspend fun getVehicles(): Result<List<NetworkVehicle>>

    suspend fun getVehicle(id: String): Result<NetworkVehicle>
}
