package com.vehicledashboard.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vehicledashboard.core.model.ConnectivityStatus

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val model: String,
    @ColumnInfo(name = "battery_percent") val batteryPercent: Int?,
    @ColumnInfo(name = "range_km") val rangeKm: Int?,
    val connectivity: ConnectivityStatus,
    @ColumnInfo(name = "speed_kmh") val speedKmh: Int?,
    @ColumnInfo(name = "odometer_km") val odometerKm: Double?,
    @ColumnInfo(name = "last_updated_millis") val lastUpdatedMillis: Long?,
    // False until the details have been loaded once, because the list does not include them.
    @ColumnInfo(name = "has_details", defaultValue = "0") val hasDetails: Boolean,
)

/**
 * The columns that the vehicle list provides. Saving it leaves the other columns unchanged.
 */
data class VehicleSummaryEntity(
    val id: String,
    val name: String,
    val model: String,
    @ColumnInfo(name = "battery_percent") val batteryPercent: Int?,
    @ColumnInfo(name = "range_km") val rangeKm: Int?,
    val connectivity: ConnectivityStatus,
)
