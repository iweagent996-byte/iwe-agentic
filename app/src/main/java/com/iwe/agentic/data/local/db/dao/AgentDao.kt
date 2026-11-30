package com.iwe.agentic.data.local.db.dao

import androidx.room.*
import com.iwe.agentic.data.local.db.entity.AgentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentDao {
    @Query("SELECT * FROM agents ORDER BY createdAt ASC")
    fun getAllAgents(): Flow<List<AgentEntity>>

    @Query("SELECT * FROM agents WHERE id = :id")
    suspend fun getAgentById(id: String): AgentEntity?

    @Query("SELECT * FROM agents WHERE type = :type")
    fun getAgentsByType(type: String): Flow<List<AgentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgent(agent: AgentEntity)

    @Update
    suspend fun updateAgent(agent: AgentEntity)

    @Delete
    suspend fun deleteAgent(agent: AgentEntity)

    @Query("UPDATE agents SET status = :status WHERE id = :id")
    suspend fun updateAgentStatus(id: String, status: String)

    @Query("UPDATE agents SET currentTaskId = :taskId WHERE id = :id")
    suspend fun updateCurrentTask(id: String, taskId: String?)

    @Query("UPDATE agents SET totalTasksCompleted = totalTasksCompleted + 1 WHERE id = :id")
    suspend fun incrementCompletedTasks(id: String)

    @Query("UPDATE agents SET totalTasksFailed = totalTasksFailed + 1 WHERE id = :id")
    suspend fun incrementFailedTasks(id: String)
}