package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iwe.agentic.data.local.db.entity.BotTaskEntity
import kotlinx.coroutines.flow.Flow

/** DAO tugas pasukan bot (Tahap 3). */
@Dao
interface BotTaskDao {
    @Query("SELECT * FROM bot_tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<BotTaskEntity>>

    @Query("SELECT * FROM bot_tasks WHERE id = :id")
    suspend fun getTaskById(id: String): BotTaskEntity?

    @Query("SELECT * FROM bot_tasks WHERE orderId = :orderId ORDER BY sessionIndex ASC, createdAt ASC")
    fun getTasksByOrder(orderId: String): Flow<List<BotTaskEntity>>

    @Query("SELECT * FROM bot_tasks WHERE orderId = :orderId ORDER BY sessionIndex ASC, createdAt ASC")
    suspend fun getTasksByOrderOnce(orderId: String): List<BotTaskEntity>

    @Query("SELECT * FROM bot_tasks WHERE botAccountId = :botAccountId ORDER BY createdAt DESC LIMIT :limit")
    fun getTasksByAccount(botAccountId: String, limit: Int = 100): Flow<List<BotTaskEntity>>

    @Query("SELECT * FROM bot_tasks WHERE status IN (:statuses) ORDER BY createdAt ASC")
    suspend fun getTasksByStatuses(statuses: List<String>): List<BotTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: BotTaskEntity)

    @Update
    suspend fun updateTask(task: BotTaskEntity)

    @Query("DELETE FROM bot_tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("DELETE FROM bot_tasks WHERE orderId = :orderId")
    suspend fun deleteTasksByOrder(orderId: String)
}
