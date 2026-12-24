package com.vehicledashboard.core.data.repository

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.database.dao.VehicleDao
import com.vehicledashboard.core.database.model.VehicleEntity
import com.vehicledashboard.core.database.model.VehicleSummaryEntity
import com.vehicledashboard.core.network.VehicleNetworkDataSource
import com.vehicledashboard.core.network.model.NetworkVehicle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OfflineFirstVehicleRepositoryTest {

    private val network = FakeVehicleNetwork()
    private val repository = OfflineFirstVehicleRepository(network, FakeVehicleDao())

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
    fun refreshVehicles_failure_keepsSavedVehicles() = runTest {
        network.vehicles = Result.Success(listOf(NetworkVehicle(id = "1")))
        repository.refreshVehicles()
        network.vehicles = Result.Error(DataError.NoInternet)

        assertEquals(Result.Error(DataError.NoInternet), repository.refreshVehicles())
        assertEquals(listOf("1"), repository.vehicles.first().map { it.id })
    }

    @Test
    fun refreshVehicleDetails_savesDetailsAndUpdatesList() = runTest {
        network.vehicles = Result.Success(
            listOf(
                NetworkVehicle(id = "1", batteryPercent = 80),
                NetworkVehicle(id = "2", batteryPercent = 50),
            ),
        )
        repository.refreshVehicles()
        assertNull(repository.getVehicleDetails("1").first())
        network.vehicle =
            Result.Success(NetworkVehicle(id = "1", batteryPercent = 79, speedKmh = 30))

        assertEquals(Result.Success(Unit), repository.refreshVehicleDetails("1"))
        assertEquals(30, repository.getVehicleDetails("1").first()?.speedKmh)
        assertEquals(listOf(79, 50), repository.vehicles.first().map { it.batteryPercent })
    }

    @Test
    fun refreshVehicleDetails_forAnotherVehicle_returnsInvalidData() = runTest {
        network.vehicle = Result.Success(NetworkVehicle(id = "2"))

        assertEquals(
            Result.Error(DataError.InvalidData),
            repository.refreshVehicleDetails("1"),
        )
        assertEquals(emptyList(), repository.vehicles.first())
    }
}

private class FakeVehicleNetwork : VehicleNetworkDataSource {
    var vehicles: Result<List<NetworkVehicle>> = Result.Error(DataError.Unknown)
    var vehicle: Result<NetworkVehicle> = Result.Error(DataError.Unknown)

    override suspend fun getVehicles() = vehicles

    override suspend fun getVehicle(id: String) = vehicle
}

private class FakeVehicleDao : VehicleDao {
    private val saved = MutableStateFlow<Map<String, VehicleEntity>>(emptyMap())

    override fun getVehicles(): Flow<List<VehicleEntity>> = saved.map { it.values.toList() }

    override fun getVehicleDetails(id: String): Flow<VehicleEntity?> =
        saved.map { vehicles -> vehicles[id]?.takeIf { it.hasDetails } }

    override suspend fun upsertVehicle(vehicle: VehicleEntity) {
        saved.update { it + (vehicle.id to vehicle) }
    }

    override suspend fun upsertSummaries(vehicles: List<VehicleSummaryEntity>) {
        saved.update { saved -> saved + vehicles.associate { it.id to it.mergeInto(saved[it.id]) } }
    }

    override suspend fun deleteVehiclesExcept(ids: List<String>) {
        saved.update { it.filterKeys(ids::contains) }
    }

    private fun VehicleSummaryEntity.mergeInto(saved: VehicleEntity?) = VehicleEntity(
        id = id,
        name = name,
        model = model,
        batteryPercent = batteryPercent,
        rangeKm = rangeKm,
        connectivity = connectivity,
        speedKmh = saved?.speedKmh,
        odometerKm = saved?.odometerKm,
        lastUpdatedMillis = saved?.lastUpdatedMillis,
        hasDetails = saved?.hasDetails ?: false,
    )
}
