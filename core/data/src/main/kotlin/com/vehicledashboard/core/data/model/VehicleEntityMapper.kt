package com.vehicledashboard.core.data.model

import com.vehicledashboard.core.database.model.VehicleEntity
import com.vehicledashboard.core.database.model.VehicleSummaryEntity
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import java.time.Instant

internal fun Vehicle.asSummaryEntity() = VehicleSummaryEntity(
    id = id,
    name = name,
    model = model,
    batteryPercent = batteryPercent,
    rangeKm = rangeKm,
    connectivity = connectivity,
)

internal fun VehicleDetails.asEntity() = VehicleEntity(
    id = vehicle.id,
    name = vehicle.name,
    model = vehicle.model,
    batteryPercent = vehicle.batteryPercent,
    rangeKm = vehicle.rangeKm,
    connectivity = vehicle.connectivity,
    speedKmh = speedKmh,
    odometerKm = odometerKm,
    lastUpdatedMillis = lastUpdated?.toEpochMilli(),
    hasDetails = true,
)

internal fun VehicleEntity.asVehicle() = Vehicle(
    id = id,
    name = name,
    model = model,
    batteryPercent = batteryPercent,
    rangeKm = rangeKm,
    connectivity = connectivity,
)

internal fun VehicleEntity.asVehicleDetails() = VehicleDetails(
    vehicle = asVehicle(),
    speedKmh = speedKmh,
    odometerKm = odometerKm,
    lastUpdated = lastUpdatedMillis?.let(Instant::ofEpochMilli),
)
