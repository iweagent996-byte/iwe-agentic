package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.BotOrderDao
import com.iwe.agentic.data.local.db.entity.BotOrderEntity
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderStatus
import com.iwe.agentic.domain.repository.BotOrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BotOrderRepositoryImpl @Inject constructor(
    private val botOrderDao: BotOrderDao
) : BotOrderRepository {

    override fun getAllOrders(): Flow<List<BotOrder>> =
        botOrderDao.getAllOrders().map { list -> list.map { it.toDomain() } }

    override suspend fun getOrderById(id: String): BotOrder? =
        botOrderDao.getOrderById(id)?.toDomain()

    override fun getOrdersByStatus(status: String): Flow<List<BotOrder>> =
        botOrderDao.getOrdersByStatus(status).map { list -> list.map { it.toDomain() } }

    override suspend fun getActiveOrdersOnce(): List<BotOrder> =
        botOrderDao.getOrdersByStatusesOnce(
            listOf(
                BotOrderStatus.PENDING.name,
                BotOrderStatus.RUNNING.name,
                BotOrderStatus.PARTIAL.name
            )
        ).map { it.toDomain() }

    override suspend fun saveOrder(order: BotOrder) {
        botOrderDao.insertOrder(BotOrderEntity.fromDomain(order))
    }

    override suspend fun deleteOrder(id: String) {
        botOrderDao.deleteOrder(id)
    }
}
