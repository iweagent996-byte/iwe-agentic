package com.iwe.agentic

import com.iwe.agentic.automation.core.OrderProgressTracker
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderStatus
import com.iwe.agentic.domain.model.BotTask
import com.iwe.agentic.domain.model.BotTaskStatus
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit test OrderProgressTracker (Tahap 3). Murni logika.
 * Membuktikan aturan emas: UNVERIFIED tidak pernah dihitung sukses.
 */
class OrderProgressTrackerTest {

    private val tracker = OrderProgressTracker()

    private fun order(quantity: Int = 100) = BotOrder(
        id = "order-1",
        target = "worthit.nih",
        action = BotActionType.FOLLOW,
        quantity = quantity
    )

    private fun task(
        id: String,
        quantity: Int,
        verified: Int,
        status: BotTaskStatus
    ) = BotTask(
        id = id,
        orderId = "order-1",
        botAccountId = "acc-$id",
        botAccountUsername = "bot$id",
        target = "worthit.nih",
        action = BotActionType.FOLLOW,
        quantity = quantity,
        completedVerified = verified,
        status = status
    )

    @Test
    fun `semua unit terverifikasi berarti COMPLETED`() {
        val tasks = listOf(
            task("1", 50, 50, BotTaskStatus.COMPLETED),
            task("2", 50, 50, BotTaskStatus.COMPLETED)
        )
        val updated = tracker.recompute(order(), tasks)
        assertEquals(100, updated.completedVerified)
        assertEquals(BotOrderStatus.COMPLETED, updated.status)
    }

    @Test
    fun `tugas berjalan berarti RUNNING`() {
        val tasks = listOf(
            task("1", 50, 30, BotTaskStatus.RUNNING),
            task("2", 50, 0, BotTaskStatus.PENDING)
        )
        val updated = tracker.recompute(order(), tasks)
        assertEquals(30, updated.completedVerified)
        assertEquals(BotOrderStatus.RUNNING, updated.status)
    }

    @Test
    fun `progres sebagian tanpa tugas berjalan berarti PARTIAL`() {
        val tasks = listOf(
            task("1", 50, 50, BotTaskStatus.COMPLETED),
            task("2", 50, 0, BotTaskStatus.FAILED)
        )
        val updated = tracker.recompute(order(), tasks)
        assertEquals(50, updated.completedVerified)
        assertEquals(BotOrderStatus.PARTIAL, updated.status)
    }

    @Test
    fun `semua UNVERIFIED berarti UNVERIFIED dan nol sukses`() {
        val tasks = listOf(
            task("1", 50, 0, BotTaskStatus.UNVERIFIED),
            task("2", 50, 0, BotTaskStatus.UNVERIFIED)
        )
        val updated = tracker.recompute(order(), tasks)
        assertEquals(0, updated.completedVerified)
        assertEquals(BotOrderStatus.UNVERIFIED, updated.status)
    }

    @Test
    fun `semua FAILED berarti FAILED`() {
        val tasks = listOf(
            task("1", 50, 0, BotTaskStatus.FAILED),
            task("2", 50, 0, BotTaskStatus.FAILED)
        )
        val updated = tracker.recompute(order(), tasks)
        assertEquals(BotOrderStatus.FAILED, updated.status)
    }
}
