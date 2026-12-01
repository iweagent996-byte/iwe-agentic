package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.iwe.agentic.data.local.db.entity.DashboardSettingsEntity

/** DAO pengaturan dashboard #23 (satu baris). */
@Dao
interface DashboardSettingsDao {
    @Query("SELECT * FROM dashboard_settings WHERE id = :id LIMIT 1")
    suspend fun getSettings(id: String = "default"): DashboardSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: DashboardSettingsEntity)
}
