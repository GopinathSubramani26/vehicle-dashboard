package com.vehicledashboard.core.network.di

import com.vehicledashboard.core.network.VehicleNetworkDataSource
import com.vehicledashboard.core.network.mock.MockScenario
import com.vehicledashboard.core.network.mock.MockVehicleInterceptor
import com.vehicledashboard.core.network.retrofit.RetrofitVehicleNetwork
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.OkHttpClient
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkModule {
    @Binds
    abstract fun bindsVehicleNetworkDataSource(
        network: RetrofitVehicleNetwork,
    ): VehicleNetworkDataSource

    companion object {
        @Provides
        @Singleton
        fun providesJson(): Json = Json { ignoreUnknownKeys = true }

        // Remove the interceptor and set the base URL to use a real server.
        @Provides
        @Singleton
        fun providesCallFactory(): Call.Factory = OkHttpClient.Builder()
            .addInterceptor(MockVehicleInterceptor(MockScenario.Normal, latency = 600.milliseconds))
            .build()
    }
}
