package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.iwe.agentic.data.local.db.entity.ActionLogEntity
import kotlinx.coroutines.flow.Flow

/** DAO riwayat aksi pasukan bot (blueprint Bab Data). */
@Dao
interface ActionLogDao {
    @Query("SELECT * FROM bot_action_logs ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 100): Flow<List<ActionLogEntity>>

    @Query("SELECT * FROM bot_action_logs WHERE botAccountId = :botAccountId ORDER BY createdAt DESC LIMIT :limit")
    fun getLogsByAccount(botAccountId: String, limit: Int = 100): Flow<List<ActionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActionLogEntity)

    @Query("DELETE FROM bot_action_logs WHERE createdAt < :timestamp")
    suspend fun deleteOldLogs(timestamp: Long)
}
