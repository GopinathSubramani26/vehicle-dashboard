package com.vehicledashboard.core.model

/**
 * A vehicle as shown in the list. Readings are null when the vehicle has not reported them.
 */
data class Vehicle(
    val id: String,
    val name: String,
    val model: String,
    val batteryPercent: Int?,
    val rangeKm: Int?,
    val connectivity: ConnectivityStatus,
)
