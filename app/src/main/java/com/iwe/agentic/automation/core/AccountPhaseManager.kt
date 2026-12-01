package com.iwe.agentic.automation.core

import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AccountPhaseManager — naik fase otomatis (Tahap 2, blueprint Bab
 * Siklus Hidup Akun). Murni logika, tanpa database.
 *
 * Aturan naik fase (hanya naik, tidak pernah turun otomatis —
 * turun hanya lewat peringatan, lihat SafetyEngine.applyWarning):
 * - Hari 0 (umur < 1 hari): PREPARATION (profil dilengkapi manual).
 * - Hari 1-3: WARMUP.
 * - Hari 4-7 tanpa peringatan: LIGHT.
 * - Setelah hari ke-7 tanpa peringatan: NORMAL.
 *
 * Syarat naik: kesehatan HEALTHY, tidak sedang cooldown, dan umur
 * akun sudah melewati ambang fase berikutnya. Akun yang pernah
 * kena peringatan (warningCount > 0) TIDAK naik otomatis — iwe
 * yang memutuskan manual lewat Account Manager, supaya akun yang
 * baru kena batasi tidak langsung dipaksa kerja penuh lagi.
 */
@Singleton
class AccountPhaseManager @Inject constructor() {

    companion object {
        val WARMUP_START_MS: Long = TimeUnit.DAYS.toMillis(1)
        val LIGHT_START_MS: Long = TimeUnit.DAYS.toMillis(4)
        val NORMAL_START_MS: Long = TimeUnit.DAYS.toMillis(8)
    }

    /** Fase yang seharusnya dicapai akun berumur [ageMs] (tanpa syarat lain). */
    fun phaseForAge(ageMs: Long): BotAccountPhase = when {
        ageMs < WARMUP_START_MS -> BotAccountPhase.PREPARATION
        ageMs < LIGHT_START_MS -> BotAccountPhase.WARMUP
        ageMs < NORMAL_START_MS -> BotAccountPhase.LIGHT
        else -> BotAccountPhase.NORMAL
    }

    /**
     * Naikkan fase akun bila memenuhi syarat. Mengembalikan akun baru
     * bila naik, atau akun yang sama bila tidak ada perubahan.
     */
    fun promoteIfEligible(
        account: BotAccount,
        nowMs: Long = System.currentTimeMillis()
    ): BotAccount {
        if (account.health != BotAccountHealth.HEALTHY) return account
        val cooldownUntil = account.cooldownUntil
        if (cooldownUntil != null && nowMs < cooldownUntil) return account
        // Akun yang pernah kena peringatan naiknya manual oleh iwe.
        if (account.warningCount > 0) return account
        val target = phaseForAge(nowMs - account.createdAt)
        if (target.ordinal <= account.phase.ordinal) return account
        return account.copy(phase = target, updatedAt = nowMs)
    }

    /** Kapan akun ini berhak naik fase berikutnya (epoch ms), atau null bila sudah NORMAL. */
    fun nextPromotionAt(account: BotAccount): Long? {
        val nextStart = when (account.phase) {
            BotAccountPhase.PREPARATION -> account.createdAt + WARMUP_START_MS
            BotAccountPhase.WARMUP -> account.createdAt + LIGHT_START_MS
            BotAccountPhase.LIGHT -> account.createdAt + NORMAL_START_MS
            BotAccountPhase.NORMAL -> return null
        }
        return nextStart
    }
}
