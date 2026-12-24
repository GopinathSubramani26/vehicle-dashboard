package com.vehicledashboard.core.database.di

import android.content.Context
import androidx.room.Room
import com.vehicledashboard.core.database.VehicleDatabase
import com.vehicledashboard.core.database.dao.VehicleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    // The database only holds copies of server data, so a new version may start empty.
    @Provides
    @Singleton
    fun providesVehicleDatabase(@ApplicationContext context: Context): VehicleDatabase =
        Room.databaseBuilder(context, VehicleDatabase::class.java, "vehicles.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun providesVehicleDao(database: VehicleDatabase): VehicleDao = database.vehicleDao()
}
