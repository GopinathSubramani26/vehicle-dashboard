package com.vehicledashboard.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import com.vehicledashboard.core.model.ConnectivityStatus

@Entity(tableName = "vehicles", primaryKeys = ["id"])
data class VehicleEntity(
    val id: String,
    val name: String,
    val model: String,
    @ColumnInfo(name = "battery_percent") val batteryPercent: Int?,
    @ColumnInfo(name = "range_km") val rangeKm: Int?,
    val connectivity: ConnectivityStatus,
)
