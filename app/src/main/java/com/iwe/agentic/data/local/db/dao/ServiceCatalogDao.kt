package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iwe.agentic.data.local.db.entity.ServiceCatalogEntity
import kotlinx.coroutines.flow.Flow

/** DAO katalog layanan #23. */
@Dao
interface ServiceCatalogDao {
    @Query("SELECT * FROM service_catalog ORDER BY createdAt ASC")
    fun getAllServices(): Flow<List<ServiceCatalogEntity>>

    @Query("SELECT * FROM service_catalog WHERE id = :id")
    suspend fun getServiceById(id: String): ServiceCatalogEntity?

    @Query("SELECT * FROM service_catalog WHERE active = 1 ORDER BY createdAt ASC")
    fun getActiveServices(): Flow<List<ServiceCatalogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceCatalogEntity)

    @Update
    suspend fun updateService(service: ServiceCatalogEntity)

    @Query("DELETE FROM service_catalog WHERE id = :id")
    suspend fun deleteService(id: String)
}
