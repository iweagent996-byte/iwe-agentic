package com.iwe.agentic.domain.usecase

import com.iwe.agentic.automation.core.OrderSplitter
import com.iwe.agentic.automation.core.TaskAssignment
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderStatus
import com.iwe.agentic.domain.model.BotTask
import com.iwe.agentic.domain.model.BotTaskStatus
import com.iwe.agentic.domain.repository.BotAccountRepository
import com.iwe.agentic.domain.repository.BotOrderRepository
import com.iwe.agentic.domain.repository.BotTaskRepository
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SplitOrderUseCase — memecah order #23 menjadi BotTask per akun
 * bot (Tahap 3-4). Dipakai dashboard #23 saat order dibuat dan
 * scheduler saat sesi berikutnya dimulai.
 *
 * Bila kapasitas pasukan hari ini lebih kecil dari sisa order,
 * yang dibuat hanya sebesar kapasitas itu — sisanya tetap
 * PENDING dan dipecah lagi di sesi berikut (order berstatus
 * PARTIAL). Cap tidak pernah dinaikkan untuk mengejar order.
 */
@Singleton
class SplitOrderUseCase @Inject constructor(
    private val botOrderRepository: BotOrderRepository,
    private val botTaskRepository: BotTaskRepository,
    private val botAccountRepository: BotAccountRepository,
    private val orderSplitter: OrderSplitter
) {

    /**
     * Pecah sisa order menjadi tugas-tugas baru. Mengembalikan
     * tugas yang dibuat (bisa kosong bila tidak ada akun yang
     * memenuhi syarat / kapasitas habis).
     */
    suspend fun splitOrder(
        orderId: String,
        sessionIndex: Int = 0,
        nowMs: Long = System.currentTimeMillis()
    ): List<BotTask> {
        val order = botOrderRepository.getOrderById(orderId) ?: return emptyList()
        if (order.status == BotOrderStatus.COMPLETED ||
            order.status == BotOrderStatus.FAILED ||
            order.status == BotOrderStatus.REFUNDED
        ) {
            return emptyList()
        }
        val accounts = botAccountRepository.getAllAccounts().first()
        val assignments: List<TaskAssignment> =
            orderSplitter.split(order, accounts, nowMs, sessionIndex)
        if (assignments.isEmpty()) return emptyList()

        val tasks = assignments.map { assignment ->
            BotTask(
                id = UUID.randomUUID().toString(),
                orderId = order.id,
                botAccountId = assignment.botAccountId,
                botAccountUsername = assignment.botAccountUsername,
                target = order.target,
                action = order.action,
                quantity = assignment.quantity,
                status = BotTaskStatus.PENDING,
                sessionIndex = assignment.sessionIndex,
                createdAt = nowMs,
                updatedAt = nowMs
            )
        }
        for (task in tasks) botTaskRepository.saveTask(task)
        if (order.status == BotOrderStatus.PENDING) {
            botOrderRepository.saveOrder(
                order.copy(status = BotOrderStatus.RUNNING, updatedAt = nowMs)
            )
        }
        return tasks
    }

    /** Kapasitas pasukan hari ini untuk order ini (unit). */
    suspend fun remainingCapacity(order: BotOrder, nowMs: Long = System.currentTimeMillis()): Int {
        val accounts = botAccountRepository.getAllAccounts().first()
        return orderSplitter.totalCapacity(order, accounts, nowMs)
    }
}
