package com.vehicledashboard.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity

/**
 * All readings of a vehicle from one moment. They are saved apart from the vehicle list, so that a
 * newer list does not mix its readings with an older [lastUpdatedMillis].
 */
@Entity(tableName = "vehicle_details", primaryKeys = ["id"])
data class VehicleDetailsEntity(
    @Embedded val vehicle: VehicleEntity,
    @ColumnInfo(name = "speed_kmh") val speedKmh: Int?,
    @ColumnInfo(name = "odometer_km") val odometerKm: Double?,
    @ColumnInfo(name = "last_updated_millis") val lastUpdatedMillis: Long?,
)
