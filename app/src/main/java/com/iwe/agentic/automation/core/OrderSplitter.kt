package com.iwe.agentic.automation.core

import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.BotOrder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Satu potong order yang ditugaskan ke satu akun bot.
 *
 * [delayBeforeMs] adalah jeda antar akun (stagger): akun kedua
 * mulai sekian detik setelah akun pertama, supaya banyak akun
 * tidak mulai di detik yang sama persis (pola yang mudah ditebak).
 */
data class TaskAssignment(
    val botAccountId: String,
    val botAccountUsername: String,
    val quantity: Int,
    val sessionIndex: Int,
    val delayBeforeMs: Long
)

/**
 * OrderSplitter — memecah satu BotOrder besar ke banyak akun bot
 * (Tahap 3-4, blueprint Bab Mesin Keamanan contoh hitungan).
 *
 * Aturan pecah:
 * 1. Hanya akun SEHAT, fase di atas Persiapan, di dalam jam aktif,
 *    dan tidak sedang cooldown yang kebagian tugas.
 * 2. Setiap akun kebagian maksimal sisa cap hariannya (Safety Engine)
 *    DAN maksimal cap per jam untuk follow — tidak pernah dipaksa
 *    melewati cap. Bila total kapasitas pasukan < jumlah order,
 *    yang dibagikan hanya sebesar kapasitas itu; sisanya tetap
 *    PENDING untuk sesi/hari berikutnya (order jadi PARTIAL,
 *    bukan cap-nya yang dinaikkan).
 * 3. Setiap tugas dibatasi [BotOrder.perSessionQuantity] (drip-feed):
 *    satu akun tidak mengerjakan 200 follow sekaligus dalam satu sesi.
 * 4. Pembagian round-robin supaya beban tersebar merata, dengan
 *    jeda antar akun yang diacak.
 *
 * Murni logika — bisa diuji tanpa Android / database.
 */
@Singleton
class OrderSplitter @Inject constructor(
    private val safetyEngine: SafetyEngine
) {

    /** Sisa kapasitas follow/like akun ini hari ini (tidak pernah negatif). */
    fun remainingDailyCapacity(
        account: BotAccount,
        order: BotOrder,
        nowMs: Long
    ): Int {
        val (today, _) = safetyEngine.countsFor(account, order.action, nowMs)
        return (safetyEngine.dailyCap(account, order.action) - today).coerceAtLeast(0)
    }

    /** Total kapasitas pasukan yang memenuhi syarat untuk order ini. */
    fun totalCapacity(
        order: BotOrder,
        accounts: List<BotAccount>,
        nowMs: Long = System.currentTimeMillis()
    ): Int = accounts
        .filter { isEligible(it, nowMs) }
        .sumOf { remainingDailyCapacity(it, order, nowMs) }

    /** Apakah akun ini boleh kebagian tugas sekarang. */
    fun isEligible(account: BotAccount, nowMs: Long): Boolean {
        if (account.health != BotAccountHealth.HEALTHY) return false
        if (account.phase == BotAccountPhase.PREPARATION) return false
        val cooldownUntil = account.cooldownUntil
        if (cooldownUntil != null && nowMs < cooldownUntil) return false
        return safetyEngine.isWithinActiveHours(account, nowMs)
    }

    /**
     * Pecah [order] menjadi tugas-tugas per akun. [sessionIndex]
     * adalah nomor sesi drip-feed tugas-tugas ini.
     */
    fun split(
        order: BotOrder,
        accounts: List<BotAccount>,
        nowMs: Long = System.currentTimeMillis(),
        sessionIndex: Int = 0,
        random: Random = Random.Default
    ): List<TaskAssignment> {
        var remaining = order.quantity - order.completedVerified
        if (remaining <= 0) return emptyList()
        val perSession = order.perSessionQuantity.coerceAtLeast(1)

        val eligible = accounts.filter { isEligible(it, nowMs) }
        if (eligible.isEmpty()) return emptyList()

        val capacities = eligible.associateWith { account ->
            var cap = remainingDailyCapacity(account, order, nowMs)
            // Follow juga dibatasi cap per jam.
            if (order.action == BotActionType.FOLLOW) {
                val (_, thisHour) = safetyEngine.countsFor(account, order.action, nowMs)
                val hourlyLeft = (safetyEngine.hourlyFollowCap(account) - thisHour)
                    .coerceAtLeast(0)
                cap = minOf(cap, hourlyLeft)
            }
            cap
        }.filterValues { it > 0 }
        if (capacities.isEmpty()) return emptyList()

        // Round-robin: satu putaran = satu unit per sesi per akun,
        // supaya beban tersebar dan tidak ada akun yang dibebani penuh
        // sementara akun lain menganggur.
        val assignments = mutableListOf<TaskAssignment>()
        val remainingCap = capacities.toMutableMap()
        var accountIndex = 0
        val accountList = capacities.keys.toList()
        while (remaining > 0 && remainingCap.values.any { it > 0 }) {
            val account = accountList[accountIndex % accountList.size]
            accountIndex++
            val left = remainingCap.getValue(account)
            if (left <= 0) continue
            val qty = minOf(perSession, left, remaining)
            assignments.add(
                TaskAssignment(
                    botAccountId = account.id,
                    botAccountUsername = account.username,
                    quantity = qty,
                    sessionIndex = sessionIndex,
                    delayBeforeMs = (assignments.size * 60_000L) +
                        random.nextLong(0, 30_001)
                )
            )
            remainingCap[account] = left - qty
            remaining -= qty
        }
        return assignments
    }
}
