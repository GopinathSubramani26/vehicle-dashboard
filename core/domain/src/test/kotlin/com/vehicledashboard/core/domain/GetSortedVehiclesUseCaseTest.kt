package com.vehicledashboard.core.domain

import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.ConnectivityStatus.Offline
import com.vehicledashboard.core.model.ConnectivityStatus.Online
import com.vehicledashboard.core.model.ConnectivityStatus.Unknown
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.testing.repository.TestVehicleRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals

class GetSortedVehiclesUseCaseTest {

    private val repository = TestVehicleRepository()
    private val getSortedVehicles = GetSortedVehiclesUseCase(repository)

    @Test
    fun onlineVehiclesComeFirst_thenByName() = runTest {
        repository.vehiclesResult = Result.Success(
            listOf(
                vehicle("Delta", Offline),
                vehicle("bravo", Online),
                vehicle("Alpha", Unknown),
                vehicle("Charlie", Online),
            ),
        )
        repository.refreshVehicles()

        assertEquals(
            listOf("bravo", "Charlie", "Alpha", "Delta"),
            getSortedVehicles().first().map { it.name },
        )
    }

    private fun vehicle(name: String, connectivity: ConnectivityStatus) = Vehicle(
        id = name,
        name = name,
        model = "Model",
        batteryPercent = 50,
        rangeKm = 90,
        connectivity = connectivity,
    )
}
