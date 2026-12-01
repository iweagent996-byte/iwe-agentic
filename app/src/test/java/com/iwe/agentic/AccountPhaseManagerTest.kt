package com.iwe.agentic

import com.iwe.agentic.automation.core.AccountPhaseManager
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Unit test AccountPhaseManager (Tahap 2). Murni logika.
 */
class AccountPhaseManagerTest {

    private val manager = AccountPhaseManager()

    private fun noonMs(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun account(
        phase: BotAccountPhase,
        ageDays: Long,
        health: BotAccountHealth = BotAccountHealth.HEALTHY,
        warningCount: Int = 0
    ): BotAccount {
        val now = noonMs()
        return BotAccount(
            id = "test-1",
            username = "testbot",
            phase = phase,
            health = health,
            warningCount = warningCount,
            createdAt = now - TimeUnit.DAYS.toMillis(ageDays)
        )
    }

    @Test
    fun `umur 0 hari tetap Persiapan`() {
        val now = noonMs()
        val promoted = manager.promoteIfEligible(account(BotAccountPhase.PREPARATION, 0), now)
        assertEquals(BotAccountPhase.PREPARATION, promoted.phase)
    }

    @Test
    fun `umur 2 hari naik ke Warmup`() {
        val now = noonMs()
        val promoted = manager.promoteIfEligible(account(BotAccountPhase.PREPARATION, 2), now)
        assertEquals(BotAccountPhase.WARMUP, promoted.phase)
    }

    @Test
    fun `umur 5 hari naik ke Ringan`() {
        val now = noonMs()
        val promoted = manager.promoteIfEligible(account(BotAccountPhase.WARMUP, 5), now)
        assertEquals(BotAccountPhase.LIGHT, promoted.phase)
    }

    @Test
    fun `umur 10 hari naik ke Normal`() {
        val now = noonMs()
        val promoted = manager.promoteIfEligible(account(BotAccountPhase.LIGHT, 10), now)
        assertEquals(BotAccountPhase.NORMAL, promoted.phase)
    }

    @Test
    fun `akun yang pernah kena peringatan tidak naik otomatis`() {
        val now = noonMs()
        val promoted = manager.promoteIfEligible(
            account(BotAccountPhase.LIGHT, 10, warningCount = 1), now
        )
        assertEquals(BotAccountPhase.LIGHT, promoted.phase)
    }

    @Test
    fun `akun WARNING tidak naik fase`() {
        val now = noonMs()
        val promoted = manager.promoteIfEligible(
            account(BotAccountPhase.WARMUP, 5, health = BotAccountHealth.WARNING), now
        )
        assertEquals(BotAccountPhase.WARMUP, promoted.phase)
    }

    @Test
    fun `fase Normal tidak punya promosi berikutnya`() {
        assertNull(manager.nextPromotionAt(account(BotAccountPhase.NORMAL, 10)))
    }
}
