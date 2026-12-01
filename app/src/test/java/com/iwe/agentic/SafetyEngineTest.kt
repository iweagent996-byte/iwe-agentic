package com.iwe.agentic

import com.iwe.agentic.automation.core.SafetyDecision
import com.iwe.agentic.automation.core.SafetyEngine
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase
import com.iwe.agentic.domain.model.BotActionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.random.Random

/**
 * Unit test Safety Engine (Tahap 0). Murni logika — tanpa Android,
 * tanpa database, tanpa AccessibilityService.
 *
 * Waktu "sekarang" dipatok ke jam 12 siang supaya selalu di dalam
 * jam aktif default akun tes (09.00-21.00).
 */
class SafetyEngineTest {

    private val engine = SafetyEngine()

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
        phase: BotAccountPhase = BotAccountPhase.NORMAL,
        health: BotAccountHealth = BotAccountHealth.HEALTHY,
        followsToday: Int = 0,
        followsThisHour: Int = 0,
        cooldownUntil: Long? = null
    ) = BotAccount(
        id = "test-1",
        username = "testbot",
        phase = phase,
        health = health,
        followsToday = followsToday,
        followsThisHour = followsThisHour,
        hourWindowStart = noonMs(),
        dayWindowStart = noonMs(),
        cooldownUntil = cooldownUntil
    )

    @Test
    fun `akun fase Persiapan tidak boleh aksi otomatis`() {
        val decision = engine.check(account(phase = BotAccountPhase.PREPARATION), BotActionType.FOLLOW, noonMs())
        assertTrue(decision is SafetyDecision.Denied)
    }

    @Test
    fun `akun tidak aktif berhenti total`() {
        val decision = engine.check(account(health = BotAccountHealth.INACTIVE), BotActionType.FOLLOW, noonMs())
        assertTrue(decision is SafetyDecision.Stop)
    }

    @Test
    fun `akun normal di dalam cap diizinkan dengan delay acak dalam rentang`() {
        val decision = engine.check(account(), BotActionType.FOLLOW, noonMs(), Random(42))
        assertTrue(decision is SafetyDecision.Allowed)
        val delay = (decision as SafetyDecision.Allowed).delayMs
        assertTrue(delay in SafetyEngine.FOLLOW_DELAY_MIN_MS..SafetyEngine.FOLLOW_DELAY_MAX_MS)
    }

    @Test
    fun `cap harian habis ditolak`() {
        val decision = engine.check(
            account(followsToday = SafetyEngine.NORMAL_DAILY_FOLLOW_CAP),
            BotActionType.FOLLOW, noonMs()
        )
        assertTrue(decision is SafetyDecision.Denied)
    }

    @Test
    fun `cap per jam habis ditolak`() {
        val decision = engine.check(
            account(followsThisHour = SafetyEngine.NORMAL_HOURLY_FOLLOW_CAP),
            BotActionType.FOLLOW, noonMs()
        )
        assertTrue(decision is SafetyDecision.Denied)
    }

    @Test
    fun `cooldown yang masih berjalan ditolak`() {
        val now = noonMs()
        val decision = engine.check(
            account(health = BotAccountHealth.WARNING, cooldownUntil = now + 3_600_000),
            BotActionType.FOLLOW, now
        )
        assertTrue(decision is SafetyDecision.Denied)
    }

    @Test
    fun `peringatan menurunkan satu fase dan cooldown 24 jam`() {
        val now = noonMs()
        val warned = engine.applyWarning(account(phase = BotAccountPhase.NORMAL), now)
        assertEquals(BotAccountHealth.WARNING, warned.health)
        assertEquals(BotAccountPhase.LIGHT, warned.phase)
        assertEquals(now + SafetyEngine.COOLDOWN_MS, warned.cooldownUntil)
        assertEquals(1, warned.warningCount)
    }

    @Test
    fun `aksi terverifikasi menambah hitungan pemakaian`() {
        val now = noonMs()
        val after = engine.afterVerifiedAction(account(followsToday = 2, followsThisHour = 1), BotActionType.FOLLOW, now)
        assertEquals(3, after.followsToday)
        assertEquals(2, after.followsThisHour)
    }
}
