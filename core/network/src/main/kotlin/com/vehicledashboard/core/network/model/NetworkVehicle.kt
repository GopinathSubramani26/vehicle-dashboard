package com.vehicledashboard.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A vehicle as returned by the API. Every field is optional because the API may omit any of them.
 */
@Serializable
data class NetworkVehicle(
    val id: String? = null,
    val name: String? = null,
    val model: String? = null,
    @SerialName("battery_percent") val batteryPercent: Int? = null,
    @SerialName("range_km") val rangeKm: Int? = null,
    val status: String? = null,
    @SerialName("speed_kmh") val speedKmh: Int? = null,
    @SerialName("odometer_km") val odometerKm: Double? = null,
    @SerialName("last_updated") val lastUpdated: String? = null,
)
