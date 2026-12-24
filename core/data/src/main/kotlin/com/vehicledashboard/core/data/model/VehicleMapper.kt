package com.vehicledashboard.core.data.model

import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import com.vehicledashboard.core.network.model.NetworkVehicle
import java.time.Instant
import java.time.format.DateTimeParseException

/**
 * Returns null when the vehicle has no id, because it could not be opened. Impossible readings
 * are treated as missing.
 */
internal fun NetworkVehicle.asVehicle(): Vehicle? {
    val vehicleId = id?.takeIf { it.isNotBlank() } ?: return null
    return Vehicle(
        id = vehicleId,
        name = name?.takeIf { it.isNotBlank() } ?: vehicleId,
        model = model.orEmpty(),
        batteryPercent = batteryPercent?.takeIf { it in 0..100 },
        rangeKm = rangeKm?.takeIf { it >= 0 },
        connectivity = when (status?.lowercase()) {
            "online" -> ConnectivityStatus.Online
            "offline" -> ConnectivityStatus.Offline
            else -> ConnectivityStatus.Unknown
        },
    )
}

internal fun NetworkVehicle.asVehicleDetails(): VehicleDetails? {
    return VehicleDetails(
        vehicle = asVehicle() ?: return null,
        speedKmh = speedKmh?.takeIf { it >= 0 },
        odometerKm = odometerKm?.takeIf { it >= 0 },
        lastUpdated = lastUpdated?.toInstantOrNull(),
    )
}

private fun String.toInstantOrNull(): Instant? = try {
    Instant.parse(this)
} catch (_: DateTimeParseException) {
    null
}
