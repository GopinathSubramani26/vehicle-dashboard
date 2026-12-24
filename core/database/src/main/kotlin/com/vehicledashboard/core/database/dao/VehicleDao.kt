package com.vehicledashboard.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.vehicledashboard.core.database.model.VehicleDetailsEntity
import com.vehicledashboard.core.database.model.VehicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles")
    fun getVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicle_details WHERE id = :id")
    fun getVehicleDetails(id: String): Flow<VehicleDetailsEntity?>

    @Upsert
    suspend fun upsertVehicles(vehicles: List<VehicleEntity>)

    @Upsert
    suspend fun upsertVehicleDetails(details: VehicleDetailsEntity)

    @Query("DELETE FROM vehicles WHERE id NOT IN (:ids)")
    suspend fun deleteVehiclesExcept(ids: List<String>)

    @Query("DELETE FROM vehicle_details WHERE id NOT IN (:ids)")
    suspend fun deleteVehicleDetailsExcept(ids: List<String>)

    /**
     * Saves the vehicle list and removes vehicles that are no longer in it.
     */
    @Transaction
    suspend fun replaceVehicles(vehicles: List<VehicleEntity>) {
        val ids = vehicles.map { it.id }
        deleteVehiclesExcept(ids)
        deleteVehicleDetailsExcept(ids)
        upsertVehicles(vehicles)
    }

    /**
     * Saves the details of one vehicle, and its newer readings in the vehicle list.
     */
    @Transaction
    suspend fun saveVehicleDetails(details: VehicleDetailsEntity) {
        upsertVehicles(listOf(details.vehicle))
        upsertVehicleDetails(details)
    }
}
