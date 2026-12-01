package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderSource
import com.iwe.agentic.domain.model.BotOrderStatus

/**
 * Entity order (fondasi #23, lihat [BotOrder]).
 * Belum ada UI / pembayaran / API di Tahap 0-1.
 */
@Entity(tableName = "bot_orders")
data class BotOrderEntity(
    @PrimaryKey
    val id: String,
    val target: String,
    val action: String = BotActionType.FOLLOW.name,
    val quantity: Int = 0,
    val completedVerified: Int = 0,
    val status: String = BotOrderStatus.PENDING.name,
    val source: String = BotOrderSource.MANUAL.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): BotOrder = BotOrder(
        id = id,
        target = target,
        action = runCatching { BotActionType.valueOf(action) }
            .getOrDefault(BotActionType.FOLLOW),
        quantity = quantity,
        completedVerified = completedVerified,
        status = runCatching { BotOrderStatus.valueOf(status) }
            .getOrDefault(BotOrderStatus.PENDING),
        source = runCatching { BotOrderSource.valueOf(source) }
            .getOrDefault(BotOrderSource.MANUAL),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(order: BotOrder): BotOrderEntity = BotOrderEntity(
            id = order.id,
            target = order.target,
            action = order.action.name,
            quantity = order.quantity,
            completedVerified = order.completedVerified,
            status = order.status.name,
            source = order.source.name,
            createdAt = order.createdAt,
            updatedAt = order.updatedAt
        )
    }
}
