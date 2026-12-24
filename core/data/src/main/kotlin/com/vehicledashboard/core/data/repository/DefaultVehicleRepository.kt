package com.vehicledashboard.core.data.repository

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.common.result.map
import com.vehicledashboard.core.data.model.asVehicle
import com.vehicledashboard.core.data.model.asVehicleDetails
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import com.vehicledashboard.core.network.VehicleNetworkDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DefaultVehicleRepository @Inject constructor(
    private val network: VehicleNetworkDataSource,
) : VehicleRepository {

    private val loadedVehicles = MutableStateFlow<List<Vehicle>?>(null)

    override val vehicles: Flow<List<Vehicle>> = loadedVehicles.filterNotNull()

    override suspend fun refreshVehicles(): Result<Unit> =
        network.getVehicles().map { networkVehicles ->
            loadedVehicles.value = networkVehicles
                .mapNotNull { it.asVehicle() }
                .distinctBy { it.id }
        }

    override suspend fun getVehicleDetails(id: String): Result<VehicleDetails> =
        when (val result = network.getVehicle(id)) {
            is Result.Error -> result
            is Result.Success -> {
                val details = result.data.asVehicleDetails()
                if (details == null) {
                    Result.Error(DataError.InvalidData)
                } else {
                    updateLoadedVehicle(details.vehicle)
                    Result.Success(details)
                }
            }
        }

    private fun updateLoadedVehicle(vehicle: Vehicle) {
        loadedVehicles.update { vehicles ->
            vehicles?.map { if (it.id == vehicle.id) vehicle else it }
        }
    }
}
