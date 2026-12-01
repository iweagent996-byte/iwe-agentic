package com.iwe.agentic.domain.usecase

import com.iwe.agentic.automation.core.PlanExecutionResult
import com.iwe.agentic.automation.core.SafetyDecision
import com.iwe.agentic.automation.core.SafetyEngine
import com.iwe.agentic.automation.model.TaskPlanStatus
import com.iwe.agentic.automation.platform.tiktok.TikTokEngagementAutomator
import com.iwe.agentic.data.local.db.dao.ActionLogDao
import com.iwe.agentic.data.local.db.entity.ActionLogEntity
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.repository.BotAccountRepository
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * RunBotEngagementUseCase — pintu masuk Tahap 1 untuk satu aksi
 * pasukan bot: follow atau like dari satu akun bot ke satu target.
 *
 * Urutan yang dipegang teguh (blueprint):
 * 1. Muat akun bot, lalu tanya Safety Engine dulu — cap habis,
 *    di luar jam aktif, cooldown, atau akun tidak aktif berarti
 *    aksi DITOLAK dan dicatat, bukan dipaksa.
 * 2. Jalankan rencana lewat TikTokEngagementAutomator (TaskPlan +
 *    PlanExecutor + ResultVerifier).
 * 3. Hanya aksi DONE (terverifikasi) yang menambah hitungan
 *    pemakaian akun. UNVERIFIED / FAILED tidak dihitung sebagai
 *    sukses dan tidak menambah cap.
 *
 * TODO (setelah dump TikTok tervalidasi): deteksi teks peringatan
 * TikTok di layar setelah aksi ("Anda mengikuti terlalu cepat",
 * "Try again later", captcha, dan sejenisnya) dan panggil
 * [SafetyEngine.applyWarning] + simpan WarningLog. Sampai deteksi
 * itu ada, peringatan hanya bisa dicatat manual oleh iwe — sistem
 * TIDAK boleh mengklaim sudah mendeteksi peringatan yang belum
 * bisa dibacanya.
 */
@Singleton
class RunBotEngagementUseCase @Inject constructor(
    private val botAccountRepository: BotAccountRepository,
    private val safetyEngine: SafetyEngine,
    private val engagementAutomator: TikTokEngagementAutomator,
    private val actionLogDao: ActionLogDao
) {

    suspend fun follow(botAccountId: String, targetUsername: String): PlanExecutionResult =
        run(botAccountId, BotActionType.FOLLOW, targetUsername)

    suspend fun like(botAccountId: String, targetVideo: String): PlanExecutionResult =
        run(botAccountId, BotActionType.LIKE, targetVideo)

    private suspend fun run(
        botAccountId: String,
        action: BotActionType,
        target: String
    ): PlanExecutionResult {
        val account = botAccountRepository.getAccountById(botAccountId)
            ?: return PlanExecutionResult(
                planId = "bot-engagement-no-account",
                status = TaskPlanStatus.FAILED,
                message = "Akun bot tidak ditemukan: $botAccountId"
            )

        when (val decision = safetyEngine.check(account, action)) {
            is SafetyDecision.Stop -> {
                log(account, action, target, "FAILED", reason = decision.reason)
                return PlanExecutionResult(
                    planId = "bot-engagement-stopped",
                    status = TaskPlanStatus.FAILED,
                    message = decision.reason
                )
            }
            is SafetyDecision.Denied -> {
                Timber.w("RunBotEngagementUseCase: aksi ditolak Safety Engine — ${decision.reason}")
                log(account, action, target, "FAILED", reason = decision.reason)
                return PlanExecutionResult(
                    planId = "bot-engagement-denied",
                    status = TaskPlanStatus.FAILED,
                    message = decision.reason
                )
            }
            is SafetyDecision.Allowed -> {
                // Delay acak dari keputusan ini bersifat informatif;
                // delay yang benar-benar dipakai digulung ulang di
                // dalam automator saat rencana disusun.
                Timber.d("RunBotEngagementUseCase: diizinkan, delay acak ${decision.delayMs} ms")
            }
        }

        val result = when (action) {
            BotActionType.FOLLOW -> engagementAutomator.executeFollow(account, target)
            BotActionType.LIKE -> engagementAutomator.executeLike(account, target)
        }

        when (result.status) {
            TaskPlanStatus.DONE -> {
                botAccountRepository.saveAccount(
                    safetyEngine.afterVerifiedAction(account, action)
                )
                log(account, action, target, "DONE", evidenceText = result.evidenceText)
            }
            else -> {
                log(
                    account, action, target,
                    result.status.name,
                    evidenceText = result.evidenceText,
                    reason = result.message
                )
            }
        }
        return result
    }

    private suspend fun log(
        account: BotAccount,
        action: BotActionType,
        target: String,
        result: String,
        evidenceText: String? = null,
        reason: String? = null
    ) {
        actionLogDao.insertLog(
            ActionLogEntity(
                id = UUID.randomUUID().toString(),
                botAccountId = account.id,
                botAccountUsername = account.username,
                action = action.name,
                target = target,
                result = result,
                evidenceText = evidenceText,
                reason = reason
            )
        )
    }
}
