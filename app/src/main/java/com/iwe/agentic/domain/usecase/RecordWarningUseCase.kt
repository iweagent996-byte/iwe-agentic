package com.iwe.agentic.domain.usecase

import com.iwe.agentic.automation.core.SafetyEngine
import com.iwe.agentic.data.local.db.dao.WarningLogDao
import com.iwe.agentic.data.local.db.entity.WarningLogEntity
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.repository.BotAccountRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * RecordWarningUseCase — mencatat satu peringatan TikTok untuk
 * satu akun bot (Tahap 2).
 *
 * Satu panggilan = satu paket lengkap (blueprint Bab Mesin Keamanan):
 * kesehatan jadi WARNING, cooldown minimal 24 jam, fase turun satu
 * tingkat (SafetyEngine.applyWarning), dan WarningLog tersimpan
 * supaya iwe bisa mengauditnya. Order yang sedang dikerjakan akun
 * itu TIDAK otomatis dihapus — statusnya diserahkan ke scheduler /
 * dashboard (WAITING_APPROVAL), karena keputusan lanjut atau
 * refund ada di tangan iwe.
 */
@Singleton
class RecordWarningUseCase @Inject constructor(
    private val botAccountRepository: BotAccountRepository,
    private val warningLogDao: WarningLogDao,
    private val safetyEngine: SafetyEngine
) {

    /**
     * Catat peringatan. Mengembalikan akun yang sudah diperbarui,
     * atau null bila akun tidak ditemukan.
     */
    suspend fun record(
        botAccountId: String,
        message: String,
        nowMs: Long = System.currentTimeMillis()
    ): BotAccount? {
        val account = botAccountRepository.getAccountById(botAccountId)
            ?: return null
        val warned = safetyEngine.applyWarning(account, nowMs)
        botAccountRepository.saveAccount(warned)
        warningLogDao.insertWarning(
            WarningLogEntity(
                id = UUID.randomUUID().toString(),
                botAccountId = warned.id,
                botAccountUsername = warned.username,
                message = message,
                cooldownUntilMs = warned.cooldownUntil ?: (nowMs + SafetyEngine.COOLDOWN_MS),
                createdAt = nowMs
            )
        )
        return warned
    }
}
