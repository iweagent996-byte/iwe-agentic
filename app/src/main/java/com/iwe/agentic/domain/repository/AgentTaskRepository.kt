package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.AgentTask
import kotlinx.coroutines.flow.Flow

interface AgentTaskRepository {
    fun getAllTasks(): Flow<List<AgentTask>>
    fun getTasksByBusinessId(businessId: String): Flow<List<AgentTask>>
    fun getTasksByStatus(status: String): Flow<List<AgentTask>>
    suspend fun getTaskById(id: String): AgentTask?
    suspend fun insertTask(task: AgentTask)
    suspend fun updateTaskStatus(id: String, status: String)
    suspend fun completeTask(id: String, result: String? = null)
    suspend fun failTask(id: String, errorMessage: String)
    suspend fun deleteOldTasks(timestamp: Long)
}