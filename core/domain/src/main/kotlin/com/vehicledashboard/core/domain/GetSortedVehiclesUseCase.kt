package com.vehicledashboard.core.domain

import com.vehicledashboard.core.data.repository.VehicleRepository
import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Returns the loaded vehicles with online ones first, then by name.
 */
class GetSortedVehiclesUseCase @Inject constructor(
    private val vehicleRepository: VehicleRepository,
) {
    operator fun invoke(): Flow<List<Vehicle>> = vehicleRepository.vehicles.map { vehicles ->
        vehicles.sortedWith(
            compareByDescending<Vehicle> { it.connectivity == ConnectivityStatus.Online }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name },
        )
    }
}
