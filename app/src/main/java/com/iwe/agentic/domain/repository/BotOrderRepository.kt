package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.BotOrder
import kotlinx.coroutines.flow.Flow

/** Repository order #23. */
interface BotOrderRepository {
    fun getAllOrders(): Flow<List<BotOrder>>
    suspend fun getOrderById(id: String): BotOrder?
    fun getOrdersByStatus(status: String): Flow<List<BotOrder>>
    suspend fun getActiveOrdersOnce(): List<BotOrder>
    suspend fun saveOrder(order: BotOrder)
    suspend fun deleteOrder(id: String)
}
