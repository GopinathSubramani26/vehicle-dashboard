package com.vehicledashboard.core.data.repository

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.common.result.map
import com.vehicledashboard.core.data.model.asEntity
import com.vehicledashboard.core.data.model.asSummaryEntity
import com.vehicledashboard.core.data.model.asVehicle
import com.vehicledashboard.core.data.model.asVehicleDetails
import com.vehicledashboard.core.database.dao.VehicleDao
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import com.vehicledashboard.core.network.VehicleNetworkDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class OfflineFirstVehicleRepository @Inject constructor(
    private val network: VehicleNetworkDataSource,
    private val vehicleDao: VehicleDao,
) : VehicleRepository {

    override val vehicles: Flow<List<Vehicle>> =
        vehicleDao.getVehicles().map { entities -> entities.map { it.asVehicle() } }

    override fun getVehicleDetails(id: String): Flow<VehicleDetails?> =
        vehicleDao.getVehicleDetails(id).map { it?.asVehicleDetails() }

    override suspend fun refreshVehicles(): Result<Unit> =
        network.getVehicles().map { networkVehicles ->
            val vehicles = networkVehicles.mapNotNull { it.asVehicle() }.distinctBy { it.id }
            vehicleDao.replaceSummaries(vehicles.map { it.asSummaryEntity() })
        }

    override suspend fun refreshVehicleDetails(id: String): Result<Unit> =
        when (val result = network.getVehicle(id)) {
            is Result.Error -> result
            is Result.Success -> {
                // Another vehicle's readings must never be shown for this one.
                val details = result.data.asVehicleDetails()?.takeIf { it.vehicle.id == id }
                if (details == null) {
                    Result.Error(DataError.InvalidData)
                } else {
                    vehicleDao.upsertVehicle(details.asEntity())
                    Result.Success(Unit)
                }
            }
        }
}
