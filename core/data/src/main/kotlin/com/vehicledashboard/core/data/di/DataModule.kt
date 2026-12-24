package com.vehicledashboard.core.data.di

import com.vehicledashboard.core.data.repository.DefaultVehicleRepository
import com.vehicledashboard.core.data.repository.VehicleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds
    abstract fun bindsVehicleRepository(repository: DefaultVehicleRepository): VehicleRepository
}
