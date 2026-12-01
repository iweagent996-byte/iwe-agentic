package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderSource
import com.iwe.agentic.domain.model.BotOrderStatus

/**
 * Entity order #23. Kolom drip-feed + harga contoh ditambah di
 * migrasi 3 -> 4 (lihat AppDatabase.MIGRATION_3_4).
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
    val perSessionQuantity: Int = 50,
    val sessionIntervalHours: Int = 6,
    val pricePerUnitExample: Long = 0L,
    val notes: String = "",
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
        perSessionQuantity = perSessionQuantity,
        sessionIntervalHours = sessionIntervalHours,
        pricePerUnitExample = pricePerUnitExample,
        notes = notes,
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
            perSessionQuantity = order.perSessionQuantity,
            sessionIntervalHours = order.sessionIntervalHours,
            pricePerUnitExample = order.pricePerUnitExample,
            notes = order.notes,
            createdAt = order.createdAt,
            updatedAt = order.updatedAt
        )
    }
}
