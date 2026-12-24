package com.vehicledashboard.core.model

import java.time.Instant

/**
 * A vehicle with its latest telemetry. Readings are null when the vehicle has not reported them.
 */
data class VehicleDetails(
    val vehicle: Vehicle,
    val speedKmh: Int?,
    val odometerKm: Double?,
    val lastUpdated: Instant?,
)
