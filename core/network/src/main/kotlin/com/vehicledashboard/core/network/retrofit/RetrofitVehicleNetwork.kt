package com.vehicledashboard.core.network.retrofit

import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.network.VehicleNetworkDataSource
import com.vehicledashboard.core.network.model.NetworkVehicle
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Path
import javax.inject.Inject
import javax.inject.Singleton

private const val BASE_URL = "https://api.vehicledashboard.invalid/"

private interface VehicleApi {
    @GET("v1/vehicles")
    suspend fun getVehicles(): List<NetworkVehicle>

    @GET("v1/vehicles/{id}")
    suspend fun getVehicle(@Path("id") id: String): NetworkVehicle
}

@Singleton
internal class RetrofitVehicleNetwork @Inject constructor(
    json: Json,
    callFactory: Call.Factory,
) : VehicleNetworkDataSource {

    private val api = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .callFactory(callFactory)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create<VehicleApi>()

    override suspend fun getVehicles(): Result<List<NetworkVehicle>> =
        apiCall { api.getVehicles() }

    override suspend fun getVehicle(id: String): Result<NetworkVehicle> =
        apiCall { api.getVehicle(id) }
}
