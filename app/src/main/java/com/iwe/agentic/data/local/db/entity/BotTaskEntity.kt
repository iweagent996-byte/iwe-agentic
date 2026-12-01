package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.BotTask
import com.iwe.agentic.domain.model.BotTaskStatus

/** Entity tugas pasukan bot (Tahap 3). Lihat [BotTask]. */
@Entity(tableName = "bot_tasks")
data class BotTaskEntity(
    @PrimaryKey
    val id: String,
    val orderId: String = "",
    val botAccountId: String,
    val botAccountUsername: String,
    val target: String,
    val action: String = BotActionType.FOLLOW.name,
    val quantity: Int = 0,
    val completedVerified: Int = 0,
    val status: String = BotTaskStatus.PENDING.name,
    val checkpointStepId: String? = null,
    val sessionIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): BotTask = BotTask(
        id = id,
        orderId = orderId,
        botAccountId = botAccountId,
        botAccountUsername = botAccountUsername,
        target = target,
        action = runCatching { BotActionType.valueOf(action) }
            .getOrDefault(BotActionType.FOLLOW),
        quantity = quantity,
        completedVerified = completedVerified,
        status = runCatching { BotTaskStatus.valueOf(status) }
            .getOrDefault(BotTaskStatus.PENDING),
        checkpointStepId = checkpointStepId,
        sessionIndex = sessionIndex,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(task: BotTask): BotTaskEntity = BotTaskEntity(
            id = task.id,
            orderId = task.orderId,
            botAccountId = task.botAccountId,
            botAccountUsername = task.botAccountUsername,
            target = task.target,
            action = task.action.name,
            quantity = task.quantity,
            completedVerified = task.completedVerified,
            status = task.status.name,
            checkpointStepId = task.checkpointStepId,
            sessionIndex = task.sessionIndex,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt
        )
    }
}
