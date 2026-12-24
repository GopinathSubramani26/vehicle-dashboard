package com.vehicledashboard.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vehicledashboard.core.database.dao.VehicleDao
import com.vehicledashboard.core.database.model.VehicleEntity

@Database(entities = [VehicleEntity::class], version = 1, exportSchema = false)
internal abstract class VehicleDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
}
