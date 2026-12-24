package com.vehicledashboard.core.data.model

import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import com.vehicledashboard.core.network.model.NetworkVehicle
import org.junit.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VehicleMapperTest {

    @Test
    fun asVehicleDetails_mapsAllFields() {
        val networkVehicle = NetworkVehicle(
            id = "1",
            name = "City Rider",
            model = "CR",
            batteryPercent = 80,
            rangeKm = 120,
            status = "ONLINE",
            speedKmh = 30,
            odometerKm = 10.5,
            lastUpdated = "2026-01-01T10:00:00Z",
        )

        assertEquals(
            VehicleDetails(
                vehicle = Vehicle("1", "City Rider", "CR", 80, 120, ConnectivityStatus.Online),
                speedKmh = 30,
                odometerKm = 10.5,
                lastUpdated = Instant.parse("2026-01-01T10:00:00Z"),
            ),
            networkVehicle.asVehicleDetails(),
        )
    }

    @Test
    fun asVehicleDetails_dropsImpossibleReadings() {
        val networkVehicle = NetworkVehicle(
            id = "1",
            batteryPercent = 140,
            rangeKm = -1,
            status = "sleeping",
            speedKmh = -5,
            odometerKm = -0.1,
            lastUpdated = "yesterday",
        )

        assertEquals(
            VehicleDetails(
                vehicle = Vehicle("1", "1", "", null, null, ConnectivityStatus.Unknown),
                speedKmh = null,
                odometerKm = null,
                lastUpdated = null,
            ),
            networkVehicle.asVehicleDetails(),
        )
    }

    @Test
    fun asVehicle_withoutId_returnsNull() {
        assertNull(NetworkVehicle(id = " ", name = "City Rider").asVehicle())
    }
}
