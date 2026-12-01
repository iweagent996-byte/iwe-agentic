package com.iwe.agentic.domain.usecase

import com.iwe.agentic.automation.accessibility.ServiceManager
import com.iwe.agentic.automation.core.KillSwitch
import com.iwe.agentic.automation.core.PlanExecutionResult
import com.iwe.agentic.automation.core.SafetyDecision
import com.iwe.agentic.automation.core.SafetyEngine
import com.iwe.agentic.automation.core.ScreenReader
import com.iwe.agentic.automation.core.WarningDetector
import com.iwe.agentic.automation.model.TaskPlanStatus
import com.iwe.agentic.automation.platform.tiktok.TikTokEngagementAutomator
import com.iwe.agentic.data.local.db.dao.ActionLogDao
import com.iwe.agentic.data.local.db.dao.WarningLogDao
import com.iwe.agentic.data.local.db.entity.ActionLogEntity
import com.iwe.agentic.data.local.db.entity.WarningLogEntity
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.repository.BotAccountRepository
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * RunBotEngagementUseCase — pintu masuk untuk satu aksi pasukan
 * bot: follow atau like dari satu akun bot ke satu target.
 *
 * Urutan yang dipegang teguh (blueprint):
 * 1. Kill switch dulu: bila STOP SEMUA aktif, aksi DITOLAK.
 * 2. Tanya Safety Engine — cap habis, di luar jam aktif, cooldown,
 *    atau akun tidak aktif berarti aksi DITOLAK dan dicatat, bukan
 *    dipaksa.
 * 3. Jalankan rencana lewat TikTokEngagementAutomator (TaskPlan +
 *    PlanExecutor + ResultVerifier).
 * 4. Hanya aksi DONE (terverifikasi) yang menambah hitungan
 *    pemakaian akun. UNVERIFIED / FAILED tidak dihitung sebagai
 *    sukses dan tidak menambah cap.
 * 5. Setelah aksi, layar dibaca untuk deteksi peringatan TikTok
 *    (WarningDetector — pola umum, TODO_VALIDATE). Bila pola
 *    peringatan cocok: akun langsung cooldown 24 jam + turun satu
 *    fase + WarningLog, dan order menunggu keputusan iwe
 *    (WAITING_APPROVAL). Bila yang terdeteksi CAPTCHA / verifikasi
 *    identitas: berhenti dan lapor — TIDAK PERNAH diakali.
 */
@Singleton
class RunBotEngagementUseCase @Inject constructor(
    private val botAccountRepository: BotAccountRepository,
    private val safetyEngine: SafetyEngine,
    private val engagementAutomator: TikTokEngagementAutomator,
    private val actionLogDao: ActionLogDao,
    private val warningLogDao: WarningLogDao,
    private val killSwitch: KillSwitch,
    private val warningDetector: WarningDetector,
    private val screenReader: ScreenReader,
    private val serviceManager: ServiceManager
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
        if (killSwitch.isStopped()) {
            val reason = "Kill switch aktif (${killSwitch.stopReason ?: "ditekan manual"}) — aksi dibatalkan"
            Timber.w("RunBotEngagementUseCase: $reason")
            return PlanExecutionResult(
                planId = "bot-engagement-killswitch",
                status = TaskPlanStatus.FAILED,
                message = reason
            )
        }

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

        // Deteksi peringatan TikTok di layar setelah aksi. Pola yang
        // dipakai adalah pola umum (TODO_VALIDATE) — kecocokan di sini
        // adalah pemicu pengaman, bukan vonis final; iwe yang
        // mengonfirmasi lewat WarningLog dan Account Manager.
        checkForWarning(account, action, target)

        return result
    }

    /**
     * Baca layar saat ini dan cocokkan dengan pola peringatan.
     * Bila cocok: terapkan peringatan ke akun (cooldown + turun
     * fase + WarningLog). CAPTCHA / verifikasi identitas hanya
     * dilaporkan — tidak pernah diakali.
     */
    private suspend fun checkForWarning(account: BotAccount, action: BotActionType, target: String) {
        val screenText = try {
            val screen = screenReader.readCurrentScreen { serviceManager.getService() }
            screen.elements.joinToString(" ") { it.displayText }
        } catch (e: Exception) {
            Timber.w(e, "RunBotEngagementUseCase: gagal membaca layar untuk deteksi peringatan")
            return
        }
        val pattern = warningDetector.detect(screenText) ?: return
        val nowMs = System.currentTimeMillis()
        val freshAccount = botAccountRepository.getAccountById(account.id) ?: account
        val warned = safetyEngine.applyWarning(freshAccount, nowMs)
        botAccountRepository.saveAccount(warned)
        warningLogDao.insertWarning(
            WarningLogEntity(
                id = UUID.randomUUID().toString(),
                botAccountId = warned.id,
                botAccountUsername = warned.username,
                message = "Peringatan terdeteksi di layar setelah $action ke $target: " +
                    "${pattern.label} (pola umum, TODO_VALIDATE — konfirmasi iwe). " +
                    if (pattern.isCaptchaLike) {
                        "CAPTCHA / verifikasi identitas terdeteksi — sistem BERHENTI, tidak diakali."
                    } else {
                        "Akun masuk cooldown 24 jam + turun satu fase."
                    },
                cooldownUntilMs = warned.cooldownUntil ?: (nowMs + SafetyEngine.COOLDOWN_MS),
                createdAt = nowMs
            )
        )
        log(
            warned, action, target, "WARNING",
            reason = "Peringatan TikTok terdeteksi: ${pattern.label}"
        )
        if (pattern.isCaptchaLike) {
            killSwitch.stopAll(
                "CAPTCHA / verifikasi identitas terdeteksi di akun @${warned.username} — " +
                    "semua rencana dihentikan, menunggu iwe"
            )
        }
        Timber.w("RunBotEngagementUseCase: peringatan ${pattern.id} di akun @${warned.username}")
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
