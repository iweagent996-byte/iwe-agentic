package com.iwe.agentic.data.local.db.dao

import androidx.room.*
import com.iwe.agentic.data.local.db.entity.AgentTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentTaskDao {
    @Query("SELECT * FROM agent_tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<AgentTaskEntity>>

    @Query("SELECT * FROM agent_tasks WHERE businessId = :businessId ORDER BY createdAt DESC")
    fun getTasksByBusinessId(businessId: String): Flow<List<AgentTaskEntity>>

    @Query("SELECT * FROM agent_tasks WHERE id = :id")
    suspend fun getTaskById(id: String): AgentTaskEntity?

    @Query("SELECT * FROM agent_tasks WHERE status = :status ORDER BY createdAt DESC")
    fun getTasksByStatus(status: String): Flow<List<AgentTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: AgentTaskEntity)

    @Update
    suspend fun updateTask(task: AgentTaskEntity)

    @Query("UPDATE agent_tasks SET status = :status, startedAt = :startedAt WHERE id = :id")
    suspend fun updateTaskStatus(id: String, status: String, startedAt: Long? = null)

    @Query("UPDATE agent_tasks SET status = :status, completedAt = :completedAt, result = :result WHERE id = :id")
    suspend fun completeTask(id: String, status: String, completedAt: Long, result: String? = null)

    @Query("UPDATE agent_tasks SET status = :status, errorMessage = :errorMessage WHERE id = :id")
    suspend fun failTask(id: String, status: String, errorMessage: String)

    @Query("DELETE FROM agent_tasks WHERE createdAt < :timestamp")
    suspend fun deleteOldTasks(timestamp: Long)
}