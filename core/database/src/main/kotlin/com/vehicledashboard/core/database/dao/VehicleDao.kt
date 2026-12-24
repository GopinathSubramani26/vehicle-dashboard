package com.vehicledashboard.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.vehicledashboard.core.database.model.VehicleEntity
import com.vehicledashboard.core.database.model.VehicleSummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles")
    fun getVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE id = :id AND has_details = 1")
    fun getVehicleDetails(id: String): Flow<VehicleEntity?>

    @Upsert
    suspend fun upsertVehicle(vehicle: VehicleEntity)

    @Upsert(entity = VehicleEntity::class)
    suspend fun upsertSummaries(vehicles: List<VehicleSummaryEntity>)

    @Query("DELETE FROM vehicles WHERE id NOT IN (:ids)")
    suspend fun deleteVehiclesExcept(ids: List<String>)

    /**
     * Saves the vehicle list and removes vehicles that are no longer in it.
     */
    @Transaction
    suspend fun replaceSummaries(vehicles: List<VehicleSummaryEntity>) {
        deleteVehiclesExcept(vehicles.map { it.id })
        upsertSummaries(vehicles)
    }
}
