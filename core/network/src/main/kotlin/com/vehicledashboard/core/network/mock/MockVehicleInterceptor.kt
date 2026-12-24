package com.vehicledashboard.core.network.mock

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Clock
import java.time.temporal.ChronoUnit
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration

private const val KM_PER_BATTERY_PERCENT = 1.8

/**
 * Answers API requests on the device, so that the app works without a server. Each time the
 * details of an online vehicle are requested, the vehicle has moved on a little.
 */
internal class MockVehicleInterceptor(
    private val scenario: MockScenario,
    private val latency: Duration,
    private val clock: Clock = Clock.systemUTC(),
) : Interceptor {

    private val refreshCounts = ConcurrentHashMap<String, Int>()

    override fun intercept(chain: Interceptor.Chain): Response {
        Thread.sleep(latency.inWholeMilliseconds)
        val request = chain.request()
        return when (scenario) {
            MockScenario.Normal -> respond(request)
            MockScenario.EmptyList -> request.response(200, "[]")
            MockScenario.NoInternet -> throw UnknownHostException("Mock: no internet")
            MockScenario.Timeout -> throw SocketTimeoutException("Mock: timeout")
            MockScenario.ServerError -> request.response(500, "{}")
            MockScenario.InvalidJson -> request.response(200, "not json")
        }
    }

    private fun respond(request: Request): Response {
        val path = request.url.pathSegments
        if (path == listOf("v1", "vehicles")) {
            val vehicles = buildJsonArray { mockVehicles.forEach { add(it.toSummaryJson()) } }
            return request.response(200, vehicles.toString())
        }
        val vehicle = mockVehicles.find { path == listOf("v1", "vehicles", it.id) }
            ?: return request.response(404, "{}")
        refreshCounts.merge(vehicle.id, 1, Int::plus)
        return request.response(200, vehicle.toDetailsJson().toString())
    }

    private fun MockVehicle.toSummaryJson(): JsonObject = buildJsonObject {
        val battery = currentBattery()
        put("id", id)
        put("name", name)
        put("model", model)
        put("battery_percent", battery)
        put("range_km", battery?.let { (it * KM_PER_BATTERY_PERCENT).toInt() })
        put("status", status)
    }

    private fun MockVehicle.toDetailsJson(): JsonObject = buildJsonObject {
        toSummaryJson().forEach { (key, value) -> put(key, value) }
        val refreshes = refreshes()
        put("speed_kmh", batteryPercent?.let { if (isOnline) 24 + (refreshes * 7) % 40 else 0 })
        put("odometer_km", odometerKm?.let { it + refreshes * 0.5 })
        put(
            "last_updated",
            minutesSinceUpdate?.let { clock.instant().minus(it, ChronoUnit.MINUTES).toString() },
        )
    }

    private val MockVehicle.isOnline get() = status == "online"

    private fun MockVehicle.refreshes(): Int = if (isOnline) refreshCounts[id] ?: 0 else 0

    private fun MockVehicle.currentBattery(): Int? =
        batteryPercent?.let { (it - refreshes()).coerceAtLeast(1) }

    private fun Request.response(code: Int, body: String): Response = Response.Builder()
        .request(this)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("Mock")
        .body(body.toResponseBody("application/json".toMediaType()))
        .build()
}
