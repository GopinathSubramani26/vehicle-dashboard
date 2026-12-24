package com.vehicledashboard.core.network.retrofit

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.network.mock.MockScenario
import com.vehicledashboard.core.network.mock.MockVehicleInterceptor
import com.vehicledashboard.core.network.model.NetworkVehicle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration

class RetrofitVehicleNetworkTest {

    private val now = Instant.parse("2026-01-01T10:00:00Z")

    @Test
    fun getVehicles_returnsAllVehicles() = runTest {
        val vehicles = network().getVehicles().data()

        assertEquals(listOf("v-101", "v-102", "v-103", "v-104", "v-105"), vehicles.map { it.id })
        assertEquals(
            NetworkVehicle(
                id = "v-101",
                name = "City Rider",
                model = "CR 2026",
                batteryPercent = 82,
                rangeKm = 147,
                status = "online",
            ),
            vehicles.first(),
        )
    }

    @Test
    fun getVehicle_offline_keepsLastReadings() = runTest {
        val network = network()

        val first = network.getVehicle("v-103").data()
        val second = network.getVehicle("v-103").data()

        assertEquals(first, second)
        assertEquals("2026-01-01T06:55:00Z", first.lastUpdated)
    }

    @Test
    fun getVehicle_online_changesOnEachRequest() = runTest {
        val network = network()

        val first = network.getVehicle("v-101").data()
        val second = network.getVehicle("v-101").data()

        assertEquals(81 to 4211.0, first.batteryPercent to first.odometerKm)
        assertEquals(80 to 4211.5, second.batteryPercent to second.odometerKm)
    }

    @Test
    fun getVehicle_withoutReadings_returnsNulls() = runTest {
        assertEquals(
            NetworkVehicle(id = "v-105", name = "Night Hawk", model = "NH 1"),
            network().getVehicle("v-105").data(),
        )
    }

    @Test
    fun getVehicle_unknownId_returnsNotFound() = runTest {
        assertEquals(Result.Error(DataError.NotFound), network().getVehicle("missing"))
    }

    @Test
    fun getVehicles_failure_returnsMatchingError() = runTest {
        val expectedErrors = mapOf(
            MockScenario.NoInternet to DataError.NoInternet,
            MockScenario.Timeout to DataError.Timeout,
            MockScenario.ServerError to DataError.Server,
            MockScenario.InvalidJson to DataError.InvalidData,
        )

        expectedErrors.forEach { (scenario, error) ->
            assertEquals(Result.Error(error), network(scenario).getVehicles(), scenario.name)
        }
    }

    private fun network(scenario: MockScenario = MockScenario.Normal) = RetrofitVehicleNetwork(
        json = Json { ignoreUnknownKeys = true },
        callFactory = OkHttpClient.Builder()
            .addInterceptor(
                MockVehicleInterceptor(scenario, Duration.ZERO, Clock.fixed(now, ZoneOffset.UTC)),
            )
            .build(),
    )

    private fun <T> Result<T>.data(): T = assertIs<Result.Success<T>>(this).data
}
