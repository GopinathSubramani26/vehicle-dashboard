package com.vehicledashboard.core.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vehicledashboard.core.database.VehicleDatabase
import com.vehicledashboard.core.database.model.VehicleDetailsEntity
import com.vehicledashboard.core.database.model.VehicleEntity
import com.vehicledashboard.core.model.ConnectivityStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VehicleDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        VehicleDatabase::class.java,
    ).build()
    private val dao = database.vehicleDao()

    @After
    fun closeDatabase() = database.close()

    @Test
    fun replaceVehicles_keepsSavedDetailsUnchanged() = runTest {
        val details = details(vehicle("1", batteryPercent = 80))
        dao.saveVehicleDetails(details)

        dao.replaceVehicles(listOf(vehicle("1", batteryPercent = 70)))

        assertEquals(listOf(70), dao.getVehicles().first().map { it.batteryPercent })
        assertEquals(details, dao.getVehicleDetails("1").first())
    }

    @Test
    fun replaceVehicles_removesMissingVehiclesAndTheirDetails() = runTest {
        dao.saveVehicleDetails(details(vehicle("1")))

        dao.replaceVehicles(listOf(vehicle("2")))

        assertEquals(listOf("2"), dao.getVehicles().first().map { it.id })
        assertNull(dao.getVehicleDetails("1").first())
    }

    @Test
    fun saveVehicleDetails_updatesVehicleInList() = runTest {
        dao.replaceVehicles(listOf(vehicle("1", batteryPercent = 80), vehicle("2")))

        dao.saveVehicleDetails(details(vehicle("1", batteryPercent = 79)))

        assertEquals(
            mapOf("1" to 79, "2" to 80),
            dao.getVehicles().first().associate { it.id to it.batteryPercent },
        )
    }

    private fun vehicle(id: String, batteryPercent: Int = 80) = VehicleEntity(
        id = id,
        name = "City Rider",
        model = "CR",
        batteryPercent = batteryPercent,
        rangeKm = 144,
        connectivity = ConnectivityStatus.Online,
    )

    private fun details(vehicle: VehicleEntity) = VehicleDetailsEntity(
        vehicle = vehicle,
        speedKmh = 30,
        odometerKm = 4210.5,
        lastUpdatedMillis = 1_767_261_600_000,
    )
}
