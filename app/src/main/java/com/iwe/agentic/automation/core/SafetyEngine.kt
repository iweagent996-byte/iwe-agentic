package com.iwe.agentic.automation.core

import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase
import com.iwe.agentic.domain.model.BotActionType
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Keputusan Safety Engine sebelum satu aksi dijalankan.
 */
sealed class SafetyDecision {
    /** Boleh jalan; [delayMs] adalah jeda acak yang harus ditunggu dulu. */
    data class Allowed(val delayMs: Long) : SafetyDecision()

    /** Tidak boleh jalan sekarang (cap habis / di luar jam aktif / cooldown). */
    data class Denied(val reason: String) : SafetyDecision()

    /** Berhenti total untuk akun ini (akun tidak aktif / diblokir). */
    data class Stop(val reason: String) : SafetyDecision()
}

/**
 * Safety Engine — penjaga gerbang pasukan bot #22, Tahap 0-1
 * (Blueprint Bab Mesin Keamanan dan Siklus Hidup Akun).
 *
 * Lima rem bekerja bersamaan: delay acak, cap per jam, cap per hari,
 * jam aktif + sesi, dan cooldown setelah peringatan. Jika satu rem
 * menahan, rencana berhenti — bukan dipaksa.
 *
 * ANGKA CAP DI SINI ADALAH PATOKAN AWAL V1 YANG KONSERVATIF, bukan
 * batas resmi TikTok (TikTok tidak menerbitkan cap resmi untuk bot).
 * Patokan laporan kreator yang dibahas di chat: akun <48 jam hanya
 * sekitar 20-30 follow/hari, akun matang sekitar 200 follow/hari
 * dan 10-15 follow/jam. Semua cap v1 sengaja dipasang DI BAWAH
 * patokan itu. Bila iwe mengukur di HP-nya bahwa angka ini masih
 * memicu peringatan, cap-nya yang diturunkan — bukan dinaikkan.
 *
 * Kelas ini murni logika (tanpa Android / database) supaya bisa
 * diuji dengan unit test biasa — lihat SafetyEngineTest.
 */
@Singleton
class SafetyEngine @Inject constructor() {

    companion object {
        /** Cooldown minimal setelah satu peringatan (blueprint). */
        val COOLDOWN_MS: Long = TimeUnit.HOURS.toMillis(24)

        // --- Cap follow per fase (v1, konservatif) ---
        const val WARMUP_DAILY_FOLLOW_CAP = 15
        const val WARMUP_HOURLY_FOLLOW_CAP = 5
        const val LIGHT_DAILY_FOLLOW_CAP = 50
        const val LIGHT_HOURLY_FOLLOW_CAP = 8
        const val NORMAL_DAILY_FOLLOW_CAP = 150
        const val NORMAL_HOURLY_FOLLOW_CAP = 10

        // --- Cap like per fase (v1, konservatif) ---
        const val WARMUP_DAILY_LIKE_CAP = 20
        const val LIGHT_DAILY_LIKE_CAP = 100
        const val NORMAL_DAILY_LIKE_CAP = 300

        // --- Rentang delay acak antar aksi (v1) ---
        const val FOLLOW_DELAY_MIN_MS = 45_000L
        const val FOLLOW_DELAY_MAX_MS = 180_000L
        const val LIKE_DELAY_MIN_MS = 20_000L
        const val LIKE_DELAY_MAX_MS = 90_000L
    }

    /** Cap harian untuk satu aksi di fase akun ini. */
    fun dailyCap(account: BotAccount, action: BotActionType): Int =
        when (account.phase) {
            BotAccountPhase.PREPARATION -> 0
            BotAccountPhase.WARMUP -> if (action == BotActionType.FOLLOW) WARMUP_DAILY_FOLLOW_CAP else WARMUP_DAILY_LIKE_CAP
            BotAccountPhase.LIGHT -> if (action == BotActionType.FOLLOW) LIGHT_DAILY_FOLLOW_CAP else LIGHT_DAILY_LIKE_CAP
            BotAccountPhase.NORMAL -> if (action == BotActionType.FOLLOW) NORMAL_DAILY_FOLLOW_CAP else NORMAL_DAILY_LIKE_CAP
        }

    /** Cap per jam untuk follow di fase akun ini (like tidak dibatasi per jam di v1). */
    fun hourlyFollowCap(account: BotAccount): Int =
        when (account.phase) {
            BotAccountPhase.PREPARATION -> 0
            BotAccountPhase.WARMUP -> WARMUP_HOURLY_FOLLOW_CAP
            BotAccountPhase.LIGHT -> LIGHT_HOURLY_FOLLOW_CAP
            BotAccountPhase.NORMAL -> NORMAL_HOURLY_FOLLOW_CAP
        }

    /**
     * Periksa apakah satu aksi boleh dijalankan sekarang.
     * [nowMs] dan [random] disuntikkan supaya unit test deterministik.
     */
    fun check(
        account: BotAccount,
        action: BotActionType,
        nowMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default
    ): SafetyDecision {
        if (account.health == BotAccountHealth.INACTIVE) {
            return SafetyDecision.Stop("Akun ${account.username} tidak aktif — dikeluarkan dari pasukan")
        }
        if (account.health == BotAccountHealth.RESTING) {
            return SafetyDecision.Denied("Akun ${account.username} sedang dijeda (RESTING)")
        }
        if (account.health == BotAccountHealth.WARNING) {
            val cooldownUntil = account.cooldownUntil
            if (cooldownUntil != null && nowMs < cooldownUntil) {
                return SafetyDecision.Denied(
                    "Akun ${account.username} masih cooldown sampai $cooldownUntil"
                )
            }
            // Cooldown habis: akun boleh jalan lagi, tapi status
            // WARNING-nya dihapus oleh pemanggil (lihat applyWarningExpired).
        }
        if (account.phase == BotAccountPhase.PREPARATION) {
            return SafetyDecision.Denied(
                "Akun ${account.username} masih fase Persiapan — belum ada aksi otomatis"
            )
        }
        if (!isWithinActiveHours(account, nowMs)) {
            return SafetyDecision.Denied(
                "Di luar jam aktif akun ${account.username} (${account.activeStartHour}.00-${account.activeEndHour}.00)"
            )
        }

        val (today, thisHour) = countsFor(account, action, nowMs)
        if (today >= dailyCap(account, action)) {
            return SafetyDecision.Denied("Cap harian $action akun ${account.username} sudah habis ($today)")
        }
        if (action == BotActionType.FOLLOW && thisHour >= hourlyFollowCap(account)) {
            return SafetyDecision.Denied("Cap per jam follow akun ${account.username} sudah habis ($thisHour)")
        }

        return SafetyDecision.Allowed(randomDelay(action, random))
    }

    /** Jeda acak dari rentang, bukan angka tetap (blueprint). */
    fun randomDelay(action: BotActionType, random: Random = Random.Default): Long {
        val (min, max) = if (action == BotActionType.FOLLOW) {
            FOLLOW_DELAY_MIN_MS to FOLLOW_DELAY_MAX_MS
        } else {
            LIKE_DELAY_MIN_MS to LIKE_DELAY_MAX_MS
        }
        return random.nextLong(min, max + 1)
    }

    /** Apakah [nowMs] berada di dalam jendela jam aktif akun. */
    fun isWithinActiveHours(account: BotAccount, nowMs: Long): Boolean {
        val hour = Calendar.getInstance().apply { timeInMillis = nowMs }
            .get(Calendar.HOUR_OF_DAY)
        return if (account.activeStartHour <= account.activeEndHour) {
            hour in account.activeStartHour until account.activeEndHour
        } else {
            // Jendela yang melewati tengah malam, misal 21.00-02.00.
            hour >= account.activeStartHour || hour < account.activeEndHour
        }
    }

    /**
     * Hitung pemakaian hari ini / jam ini, dengan reset jendela yang
     * sudah lewat. Dipakai [check] dan pemanggil saat mencatat aksi.
     */
    fun countsFor(
        account: BotAccount,
        action: BotActionType,
        nowMs: Long
    ): Pair<Int, Int> {
        val dayStart = startOfDayMs(nowMs)
        val hourStart = nowMs - TimeUnit.HOURS.toMillis(1)
        val today = if (account.dayWindowStart >= dayStart) {
            if (action == BotActionType.FOLLOW) account.followsToday else account.likesToday
        } else {
            0
        }
        val thisHour = if (account.hourWindowStart >= hourStart) {
            if (action == BotActionType.FOLLOW) account.followsThisHour else account.likesThisHour
        } else {
            0
        }
        return today to thisHour
    }

    /** Akun baru setelah satu aksi berhasil terverifikasi. */
    fun afterVerifiedAction(
        account: BotAccount,
        action: BotActionType,
        nowMs: Long = System.currentTimeMillis()
    ): BotAccount {
        val dayStart = startOfDayMs(nowMs)
        val hourStart = nowMs - TimeUnit.HOURS.toMillis(1)
        val followsToday = if (account.dayWindowStart >= dayStart) account.followsToday else 0
        val likesToday = if (account.dayWindowStart >= dayStart) account.likesToday else 0
        val followsHour = if (account.hourWindowStart >= hourStart) account.followsThisHour else 0
        val likesHour = if (account.hourWindowStart >= hourStart) account.likesThisHour else 0
        return account.copy(
            followsToday = followsToday + if (action == BotActionType.FOLLOW) 1 else 0,
            likesToday = likesToday + if (action == BotActionType.LIKE) 1 else 0,
            followsThisHour = followsHour + if (action == BotActionType.FOLLOW) 1 else 0,
            likesThisHour = likesHour + if (action == BotActionType.LIKE) 1 else 0,
            dayWindowStart = if (account.dayWindowStart >= dayStart) account.dayWindowStart else dayStart,
            hourWindowStart = nowMs,
            lastActionAt = nowMs,
            updatedAt = nowMs
        )
    }

    /**
     * Terapkan satu peringatan TikTok: kesehatan jadi WARNING,
     * cooldown minimal 24 jam, dan fase turun satu tingkat
     * (NORMAL -> LIGHT -> WARMUP -> PREPARATION).
     */
    fun applyWarning(
        account: BotAccount,
        nowMs: Long = System.currentTimeMillis()
    ): BotAccount {
        val demoted = when (account.phase) {
            BotAccountPhase.NORMAL -> BotAccountPhase.LIGHT
            BotAccountPhase.LIGHT -> BotAccountPhase.WARMUP
            BotAccountPhase.WARMUP -> BotAccountPhase.PREPARATION
            BotAccountPhase.PREPARATION -> BotAccountPhase.PREPARATION
        }
        return account.copy(
            health = BotAccountHealth.WARNING,
            phase = demoted,
            warningCount = account.warningCount + 1,
            cooldownUntil = nowMs + COOLDOWN_MS,
            updatedAt = nowMs
        )
    }

    /** Hapus status WARNING setelah cooldown habis (pemanggil yang memutuskan). */
    fun applyWarningExpired(
        account: BotAccount,
        nowMs: Long = System.currentTimeMillis()
    ): BotAccount = account.copy(
        health = BotAccountHealth.HEALTHY,
        cooldownUntil = null,
        updatedAt = nowMs
    )

    private fun startOfDayMs(nowMs: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
