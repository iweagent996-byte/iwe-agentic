package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.iwe.agentic.data.local.db.entity.WarningLogEntity
import kotlinx.coroutines.flow.Flow

/** DAO riwayat peringatan / pembatasan dari TikTok. */
@Dao
interface WarningLogDao {
    @Query("SELECT * FROM bot_warning_logs ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentWarnings(limit: Int = 100): Flow<List<WarningLogEntity>>

    @Query("SELECT * FROM bot_warning_logs WHERE botAccountId = :botAccountId ORDER BY createdAt DESC")
    fun getWarningsByAccount(botAccountId: String): Flow<List<WarningLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWarning(warning: WarningLogEntity)
}
