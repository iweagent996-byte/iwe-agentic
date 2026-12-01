package com.iwe.agentic.domain.usecase

import com.iwe.agentic.automation.core.AccountPhaseManager
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase
import com.iwe.agentic.domain.repository.BotAccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ManageBotAccountUseCase — Account Manager Tahap 2.
 *
 * Tambah / edit / hapus akun bot, jeda / lanjutkan akun, dan naik
 * fase otomatis untuk akun yang memenuhi syarat. Akun yang pernah
 * kena peringatan TIDAK naik otomatis (lihat AccountPhaseManager)
 * — iwe yang memutuskan manual.
 *
 * TIDAK ADA password / email / OTP di sini: akun bot dicatat hanya
 * dengan username + pengaturan operasional. Kredensial tetap di
 * Google Sheets inventaris iwe, di luar aplikasi.
 */
@Singleton
class ManageBotAccountUseCase @Inject constructor(
    private val botAccountRepository: BotAccountRepository,
    private val phaseManager: AccountPhaseManager,
    private val recordWarningUseCase: RecordWarningUseCase
) {

    fun getAllAccounts(): Flow<List<BotAccount>> =
        botAccountRepository.getAllAccounts()

    /**
     * Tambah akun bot baru (fase Persiapan, belum ada aksi otomatis).
     * Username harus unik di pasukan. Jam aktif dan sesi bisa diubah
     * setelahnya di layar detail akun.
     */
    suspend fun addAccount(
        username: String,
        activeStartHour: Int = 9,
        activeEndHour: Int = 21,
        sessionsPerDay: Int = 2
    ): BotAccount {
        val cleanUsername = username.trim().removePrefix("@")
        require(cleanUsername.isNotBlank()) { "Username TikTok tidak boleh kosong" }
        require(activeStartHour in 0..23 && activeEndHour in 0..23) {
            "Jam aktif harus 0-23"
        }
        require(sessionsPerDay in 1..5) { "Sesi per hari 1-5" }
        val existing = botAccountRepository.getAccountByUsername(cleanUsername)
        require(existing == null) { "Akun @$cleanUsername sudah ada di pasukan" }
        val account = BotAccount(
            id = UUID.randomUUID().toString(),
            username = cleanUsername,
            phase = BotAccountPhase.PREPARATION,
            health = BotAccountHealth.HEALTHY,
            activeStartHour = activeStartHour,
            activeEndHour = activeEndHour,
            sessionsPerDay = sessionsPerDay
        )
        botAccountRepository.saveAccount(account)
        return account
    }

    /** Ubah pengaturan akun (jam aktif, sesi). Fase / kesehatan diubah lewat fungsi khusus. */
    suspend fun updateAccount(account: BotAccount) {
        botAccountRepository.saveAccount(account.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteAccount(id: String) {
        botAccountRepository.deleteAccount(id)
    }

    /** Jeda akun manual (ISTIRAHAT) — scheduler tidak akan memakainya. */
    suspend fun pauseAccount(id: String): BotAccount? {
        val account = botAccountRepository.getAccountById(id) ?: return null
        val paused = account.copy(
            health = BotAccountHealth.RESTING,
            updatedAt = System.currentTimeMillis()
        )
        botAccountRepository.saveAccount(paused)
        return paused
    }

    /** Lanjutkan akun yang dijeda manual. Akun yang cooldown peringatan tidak bisa dipaksa lanjut. */
    suspend fun resumeAccount(id: String): BotAccount? {
        val account = botAccountRepository.getAccountById(id) ?: return null
        if (account.health == BotAccountHealth.WARNING) {
            val cooldownUntil = account.cooldownUntil
            if (cooldownUntil != null && System.currentTimeMillis() < cooldownUntil) {
                return account
            }
        }
        if (account.health == BotAccountHealth.INACTIVE) return account
        val resumed = account.copy(
            health = BotAccountHealth.HEALTHY,
            cooldownUntil = null,
            updatedAt = System.currentTimeMillis()
        )
        botAccountRepository.saveAccount(resumed)
        return resumed
    }

    /** Tandai akun tidak aktif (diblokir / tidak bisa login) — dikeluarkan dari pasukan. */
    suspend fun deactivateAccount(id: String, reason: String): BotAccount? {
        val account = botAccountRepository.getAccountById(id) ?: return null
        val deactivated = account.copy(
            health = BotAccountHealth.INACTIVE,
            updatedAt = System.currentTimeMillis()
        )
        botAccountRepository.saveAccount(deactivated)
        recordWarningUseCase.record(id, "Akun dinonaktifkan manual: $reason")
        return deactivated
    }

    /** Naikkan fase semua akun yang memenuhi syarat. Mengembalikan jumlah akun yang naik. */
    suspend fun promoteEligibleAccounts(nowMs: Long = System.currentTimeMillis()): Int {
        val accounts = botAccountRepository.getAllAccounts().first()
        var promoted = 0
        for (account in accounts) {
            val next = phaseManager.promoteIfEligible(account, nowMs)
            if (next.phase != account.phase) {
                botAccountRepository.saveAccount(next)
                promoted++
            }
        }
        return promoted
    }
}
