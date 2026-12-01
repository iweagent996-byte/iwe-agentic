package com.iwe.agentic

import com.iwe.agentic.automation.core.OrderSplitter
import com.iwe.agentic.automation.core.SafetyEngine
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.BotOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.random.Random

/**
 * Unit test OrderSplitter (Tahap 3). Murni logika — tanpa Android,
 * tanpa database. Waktu "sekarang" dipatok jam 12 siang supaya
 * selalu di dalam jam aktif default akun tes (09.00-21.00).
 */
class OrderSplitterTest {

    private val splitter = OrderSplitter(SafetyEngine())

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
        id: String = "acc-1",
        username: String = "bot1",
        phase: BotAccountPhase = BotAccountPhase.NORMAL,
        health: BotAccountHealth = BotAccountHealth.HEALTHY,
        followsToday: Int = 0,
        followsThisHour: Int = 0
    ) = BotAccount(
        id = id,
        username = username,
        phase = phase,
        health = health,
        followsToday = followsToday,
        followsThisHour = followsThisHour,
        hourWindowStart = noonMs(),
        dayWindowStart = noonMs()
    )

    private fun order(
        quantity: Int = 100,
        action: BotActionType = BotActionType.FOLLOW,
        completedVerified: Int = 0,
        perSession: Int = 50
    ) = BotOrder(
        id = "order-1",
        target = "worthit.nih",
        action = action,
        quantity = quantity,
        completedVerified = completedVerified,
        perSessionQuantity = perSession
    )

    @Test
    fun `follow dibatasi cap per jam bukan cap harian`() {
        // Akun NORMAL: cap harian 150, cap per jam 10 — yang mengikat jam.
        val assignments = splitter.split(order(quantity = 100), listOf(account()), noonMs(), random = Random(1))
        assertEquals(1, assignments.size)
        assertEquals(10, assignments[0].quantity)
    }

    @Test
    fun `like dipecah per sesi drip-feed`() {
        // Like tanpa cap per jam: 100 unit, 50 per sesi = 2 tugas.
        val assignments = splitter.split(
            order(quantity = 100, action = BotActionType.LIKE),
            listOf(account()), noonMs(), random = Random(1)
        )
        assertEquals(2, assignments.size)
        assertTrue(assignments.all { it.quantity == 50 })
    }

    @Test
    fun `akun fase Persiapan tidak kebagian tugas`() {
        val assignments = splitter.split(
            order(action = BotActionType.LIKE),
            listOf(account(phase = BotAccountPhase.PREPARATION)),
            noonMs(), random = Random(1)
        )
        assertTrue(assignments.isEmpty())
    }

    @Test
    fun `akun tidak sehat tidak kebagian tugas`() {
        val assignments = splitter.split(
            order(action = BotActionType.LIKE),
            listOf(account(health = BotAccountHealth.WARNING)),
            noonMs(), random = Random(1)
        )
        assertTrue(assignments.isEmpty())
    }

    @Test
    fun `order dipecah ke banyak akun sesuai kapasitas`() {
        // 2 akun NORMAL, like 100/sesi 50: masing-masing 50 di putaran pertama.
        val accounts = listOf(account(id = "a1", username = "bot1"), account(id = "a2", username = "bot2"))
        val assignments = splitter.split(
            order(quantity = 100, action = BotActionType.LIKE),
            accounts, noonMs(), random = Random(1)
        )
        assertEquals(2, assignments.size)
        assertEquals(setOf("a1", "a2"), assignments.map { it.botAccountId }.toSet())
        assertEquals(100, assignments.sumOf { it.quantity })
    }

    @Test
    fun `kapasitas habis berarti tidak ada tugas baru`() {
        val full = account(followsToday = SafetyEngine.NORMAL_DAILY_FOLLOW_CAP)
        val assignments = splitter.split(order(), listOf(full), noonMs(), random = Random(1))
        assertTrue(assignments.isEmpty())
        assertEquals(0, splitter.totalCapacity(order(), listOf(full), noonMs()))
    }

    @Test
    fun `sisa order yang sudah sebagian terverifikasi hanya dipecah sisanya`() {
        val assignments = splitter.split(
            order(quantity = 100, action = BotActionType.LIKE, completedVerified = 80),
            listOf(account()), noonMs(), random = Random(1)
        )
        assertEquals(20, assignments.sumOf { it.quantity })
    }
}
