package com.vehicledashboard.core.data.repository

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.database.dao.VehicleDao
import com.vehicledashboard.core.database.model.VehicleDetailsEntity
import com.vehicledashboard.core.database.model.VehicleEntity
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
    private val vehicles = MutableStateFlow<Map<String, VehicleEntity>>(emptyMap())
    private val details = MutableStateFlow<Map<String, VehicleDetailsEntity>>(emptyMap())

    override fun getVehicles(): Flow<List<VehicleEntity>> = vehicles.map { it.values.toList() }

    override fun getVehicleDetails(id: String): Flow<VehicleDetailsEntity?> = details.map { it[id] }

    override suspend fun upsertVehicles(vehicles: List<VehicleEntity>) {
        this.vehicles.update { saved -> saved + vehicles.associateBy { it.id } }
    }

    override suspend fun upsertVehicleDetails(details: VehicleDetailsEntity) {
        this.details.update { it + (details.vehicle.id to details) }
    }

    override suspend fun deleteVehiclesExcept(ids: List<String>) {
        vehicles.update { it.filterKeys(ids::contains) }
    }

    override suspend fun deleteVehicleDetailsExcept(ids: List<String>) {
        details.update { it.filterKeys(ids::contains) }
    }
}
