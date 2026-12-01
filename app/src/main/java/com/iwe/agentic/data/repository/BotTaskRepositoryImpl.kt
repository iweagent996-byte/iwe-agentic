package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.BotTaskDao
import com.iwe.agentic.data.local.db.entity.BotTaskEntity
import com.iwe.agentic.domain.model.BotTask
import com.iwe.agentic.domain.model.BotTaskStatus
import com.iwe.agentic.domain.repository.BotTaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BotTaskRepositoryImpl @Inject constructor(
    private val botTaskDao: BotTaskDao
) : BotTaskRepository {

    override fun getAllTasks(): Flow<List<BotTask>> =
        botTaskDao.getAllTasks().map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(id: String): BotTask? =
        botTaskDao.getTaskById(id)?.toDomain()

    override fun getTasksByOrder(orderId: String): Flow<List<BotTask>> =
        botTaskDao.getTasksByOrder(orderId).map { list -> list.map { it.toDomain() } }

    override suspend fun getTasksByOrderOnce(orderId: String): List<BotTask> =
        botTaskDao.getTasksByOrderOnce(orderId).map { it.toDomain() }

    override fun getTasksByAccount(botAccountId: String, limit: Int): Flow<List<BotTask>> =
        botTaskDao.getTasksByAccount(botAccountId, limit).map { list -> list.map { it.toDomain() } }

    override suspend fun getPendingOrRunningTasks(): List<BotTask> =
        botTaskDao.getTasksByStatuses(
            listOf(BotTaskStatus.PENDING.name, BotTaskStatus.RUNNING.name)
        ).map { it.toDomain() }

    override suspend fun saveTask(task: BotTask) {
        botTaskDao.insertTask(BotTaskEntity.fromDomain(task))
    }

    override suspend fun deleteTask(id: String) {
        botTaskDao.deleteTask(id)
    }

    override suspend fun deleteTasksByOrder(orderId: String) {
        botTaskDao.deleteTasksByOrder(orderId)
    }
}
