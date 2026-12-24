package com.vehicledashboard.core.data.repository

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.network.VehicleNetworkDataSource
import com.vehicledashboard.core.network.model.NetworkVehicle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DefaultVehicleRepositoryTest {

    private val network = FakeVehicleNetwork()
    private val repository = DefaultVehicleRepository(network)

    @Test
    fun refreshVehicles_skipsInvalidAndDuplicateVehicles() = runTest {
        network.vehicles = Result.Success(
            listOf(
                NetworkVehicle(id = "1", name = "First"),
                NetworkVehicle(id = null, name = "No id"),
                NetworkVehicle(id = "1", name = "Duplicate"),
                NetworkVehicle(id = "2", name = "Second"),
            ),
        )

        assertEquals(Result.Success(Unit), repository.refreshVehicles())
        assertEquals(listOf("First", "Second"), repository.vehicles.first().map { it.name })
    }

    @Test
    fun refreshVehicles_failure_keepsLastVehicles() = runTest {
        network.vehicles = Result.Success(listOf(NetworkVehicle(id = "1")))
        repository.refreshVehicles()
        network.vehicles = Result.Error(DataError.NoInternet)

        assertEquals(Result.Error(DataError.NoInternet), repository.refreshVehicles())
        assertEquals(listOf("1"), repository.vehicles.first().map { it.id })
    }

    @Test
    fun getVehicleDetails_updatesVehicleInList() = runTest {
        network.vehicles = Result.Success(
            listOf(
                NetworkVehicle(id = "1", batteryPercent = 80),
                NetworkVehicle(id = "2", batteryPercent = 50),
            ),
        )
        repository.refreshVehicles()
        network.vehicle = Result.Success(NetworkVehicle(id = "1", batteryPercent = 79))

        assertIs<Result.Success<*>>(repository.getVehicleDetails("1"))
        assertEquals(listOf(79, 50), repository.vehicles.first().map { it.batteryPercent })
    }

    @Test
    fun getVehicleDetails_withoutId_returnsInvalidData() = runTest {
        network.vehicle = Result.Success(NetworkVehicle(name = "No id"))

        assertEquals(
            Result.Error(DataError.InvalidData),
            repository.getVehicleDetails("1"),
        )
    }
}

private class FakeVehicleNetwork : VehicleNetworkDataSource {
    var vehicles: Result<List<NetworkVehicle>> = Result.Error(DataError.Unknown)
    var vehicle: Result<NetworkVehicle> = Result.Error(DataError.Unknown)

    override suspend fun getVehicles() = vehicles

    override suspend fun getVehicle(id: String) = vehicle
}
