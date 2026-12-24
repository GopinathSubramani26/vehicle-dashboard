package com.vehicledashboard.core.data.model

import com.vehicledashboard.core.database.model.VehicleDetailsEntity
import com.vehicledashboard.core.database.model.VehicleEntity
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import java.time.Instant

internal fun Vehicle.asEntity() = VehicleEntity(
    id = id,
    name = name,
    model = model,
    batteryPercent = batteryPercent,
    rangeKm = rangeKm,
    connectivity = connectivity,
)

internal fun VehicleDetails.asEntity() = VehicleDetailsEntity(
    vehicle = vehicle.asEntity(),
    speedKmh = speedKmh,
    odometerKm = odometerKm,
    lastUpdatedMillis = lastUpdated?.toEpochMilli(),
)

internal fun VehicleEntity.asVehicle() = Vehicle(
    id = id,
    name = name,
    model = model,
    batteryPercent = batteryPercent,
    rangeKm = rangeKm,
    connectivity = connectivity,
)

internal fun VehicleDetailsEntity.asVehicleDetails() = VehicleDetails(
    vehicle = vehicle.asVehicle(),
    speedKmh = speedKmh,
    odometerKm = odometerKm,
    lastUpdated = lastUpdatedMillis?.let(Instant::ofEpochMilli),
)
