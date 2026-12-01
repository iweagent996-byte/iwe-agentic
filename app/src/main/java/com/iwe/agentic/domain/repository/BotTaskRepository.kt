package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.BotTask
import kotlinx.coroutines.flow.Flow

/** Repository tugas pasukan bot (Tahap 3). */
interface BotTaskRepository {
    fun getAllTasks(): Flow<List<BotTask>>
    suspend fun getTaskById(id: String): BotTask?
    fun getTasksByOrder(orderId: String): Flow<List<BotTask>>
    suspend fun getTasksByOrderOnce(orderId: String): List<BotTask>
    fun getTasksByAccount(botAccountId: String, limit: Int = 100): Flow<List<BotTask>>
    suspend fun getPendingOrRunningTasks(): List<BotTask>
    suspend fun saveTask(task: BotTask)
    suspend fun deleteTask(id: String)
    suspend fun deleteTasksByOrder(orderId: String)
}
