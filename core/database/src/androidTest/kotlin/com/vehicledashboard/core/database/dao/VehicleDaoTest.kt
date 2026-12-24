package com.vehicledashboard.core.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vehicledashboard.core.database.VehicleDatabase
import com.vehicledashboard.core.database.model.VehicleEntity
import com.vehicledashboard.core.database.model.VehicleSummaryEntity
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
    fun replaceSummaries_keepsDetailsOfSavedVehicle() = runTest {
        dao.upsertVehicle(details("1", batteryPercent = 80))

        dao.replaceSummaries(listOf(summary("1", batteryPercent = 70)))

        assertEquals(details("1", batteryPercent = 70), dao.getVehicleDetails("1").first())
    }

    @Test
    fun replaceSummaries_removesMissingVehicles() = runTest {
        dao.replaceSummaries(listOf(summary("1"), summary("2")))

        dao.replaceSummaries(listOf(summary("2")))

        assertEquals(listOf("2"), dao.getVehicles().first().map { it.id })
    }

    @Test
    fun getVehicleDetails_withOnlySummarySaved_returnsNull() = runTest {
        dao.replaceSummaries(listOf(summary("1")))

        assertNull(dao.getVehicleDetails("1").first())
    }

    private fun summary(id: String, batteryPercent: Int = 80) = VehicleSummaryEntity(
        id = id,
        name = "City Rider",
        model = "CR",
        batteryPercent = batteryPercent,
        rangeKm = 144,
        connectivity = ConnectivityStatus.Online,
    )

    private fun details(id: String, batteryPercent: Int) = VehicleEntity(
        id = id,
        name = "City Rider",
        model = "CR",
        batteryPercent = batteryPercent,
        rangeKm = 144,
        connectivity = ConnectivityStatus.Online,
        speedKmh = 30,
        odometerKm = 4210.5,
        lastUpdatedMillis = 1_767_261_600_000,
        hasDetails = true,
    )
}
