package com.iwe.agentic.automation.platform.tiktok

import com.iwe.agentic.automation.accessibility.ServiceManager
import com.iwe.agentic.automation.core.PlanExecutionResult
import com.iwe.agentic.automation.core.PlanExecutor
import com.iwe.agentic.automation.core.SafetyEngine
import com.iwe.agentic.automation.model.AutomationAction
import com.iwe.agentic.automation.model.ElementSelector
import com.iwe.agentic.automation.model.PlanStep
import com.iwe.agentic.automation.model.TaskPlan
import com.iwe.agentic.automation.model.TaskPlanStatus
import com.iwe.agentic.automation.model.VerificationRule
import com.iwe.agentic.automation.model.VerificationType
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotActionType
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * TikTokEngagementAutomator — automator follow / like TikTok
 * berbasis TaskPlan (Tahap 1, #22), menggantikan urutan klik
 * hardcode untuk engagement.
 *
 * Berbeda dengan [TikTokAutomator.postPhotoStory] (posting Story,
 * tetap dipertahankan apa adanya), kelas ini hanya DUA hal:
 * 1. [buildFollowPlan] / [buildLikePlan]: menyusun rencana yang
 *    bisa ditampilkan dan di-approve dulu — dan sudah dipotong
 *    Safety Engine (delay acak dimasukkan sebagai langkah Wait).
 * 2. [executeFollow] / [executeLike]: menjalankan rencana itu
 *    lewat PlanExecutor, dengan checkpoint.
 *
 * STATUS: [isValidated] = false. Automator ini BELUM terbukti
 * berhasil di HP mana pun sampai iwe memvalidasi semua nilai TODO
 * di [TikTokPlanConfig] dari dumpTree nyata dan menjalankan tes di
 * Android Studio. Selama belum tervalidasi, [executeFollow] dan
 * [executeLike] MENOLAK menjalankan rencana (FAILED) — supaya
 * tidak ada aksi follow/like yang jalan dengan selector tebakan.
 */
@Singleton
class TikTokEngagementAutomator @Inject constructor(
    private val planExecutor: PlanExecutor,
    private val serviceManager: ServiceManager,
    private val safetyEngine: SafetyEngine
) {

    /** Automator ini belum tervalidasi di perangkat nyata. */
    val isValidated: Boolean = false

    /**
     * Susun TaskPlan follow satu target.
     * [safetyDelayMs] berasal dari SafetyEngine (delay acak) dan
     * dimasukkan sebagai langkah Wait sebelum klik Follow.
     */
    fun buildFollowPlan(
        account: BotAccount,
        targetUsername: String,
        safetyDelayMs: Long
    ): TaskPlan {
        Timber.w("TikTokEngagementAutomator: rencana dibuat dengan selector TODO yang belum tervalidasi")
        val planId = "tt-follow-" + System.currentTimeMillis()
        return TaskPlan(
            id = planId,
            goalId = "",
            agentId = account.id,
            title = "Follow TikTok @$targetUsername oleh @${account.username}",
            platform = "tiktok",
            steps = listOf(
                PlanStep(
                    id = planId + "-step-1",
                    order = 1,
                    toolId = "ui_tiktok",
                    action = AutomationAction.OpenApp(TikTokPlanConfig.PACKAGE_NAME),
                    successRule = VerificationRule(
                        VerificationType.PACKAGE_IN_FOREGROUND,
                        TikTokPlanConfig.PACKAGE_NAME
                    )
                ),
                PlanStep(
                    id = planId + "-step-2",
                    order = 2,
                    toolId = "ui_tiktok",
                    action = AutomationAction.WaitForScreen(TikTokPlanConfig.PACKAGE_NAME, 5000),
                    successRule = VerificationRule(
                        VerificationType.PACKAGE_IN_FOREGROUND,
                        TikTokPlanConfig.PACKAGE_NAME
                    )
                ),
                // DIBLOKIR sampai TODO_OPEN_PROFILE terverifikasi:
                // membuka profil target butuh selector pencarian yang
                // hanya bisa diambil dari dumpTree di HP iwe. Jangan
                // ganti langkah ini dengan ClickAt koordinat tebakan.
                // Sampai selector itu ditemukan, rencana berhenti di
                // sini (hanya Wait) dan TIDAK bisa lanjut ke Follow.
                PlanStep(
                    id = planId + "-step-3",
                    order = 3,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Wait(2000),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-4",
                    order = 4,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Wait(safetyDelayMs),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-5",
                    order = 5,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Click(
                        selector = ElementSelector.ByText(TikTokPlanConfig.TODO_FOLLOW_BUTTON_TEXT),
                        timeout = 5000
                    ),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-6",
                    order = 6,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Wait(2000),
                    successRule = VerificationRule(
                        VerificationType.SCREEN_TEXT_CONTAINS,
                        TikTokPlanConfig.TODO_FOLLOWING_PROOF_TEXT
                    )
                )
            )
        )
    }

    /**
     * Susun TaskPlan like satu video target.
     * [targetVideo] adalah username pemilik video atau URL/id video
     * yang dipakai pemanggil untuk membuka video itu.
     */
    fun buildLikePlan(
        account: BotAccount,
        targetVideo: String,
        safetyDelayMs: Long
    ): TaskPlan {
        Timber.w("TikTokEngagementAutomator: rencana dibuat dengan selector TODO yang belum tervalidasi")
        val planId = "tt-like-" + System.currentTimeMillis()
        return TaskPlan(
            id = planId,
            goalId = "",
            agentId = account.id,
            title = "Like video TikTok $targetVideo oleh @${account.username}",
            platform = "tiktok",
            steps = listOf(
                PlanStep(
                    id = planId + "-step-1",
                    order = 1,
                    toolId = "ui_tiktok",
                    action = AutomationAction.OpenApp(TikTokPlanConfig.PACKAGE_NAME),
                    successRule = VerificationRule(
                        VerificationType.PACKAGE_IN_FOREGROUND,
                        TikTokPlanConfig.PACKAGE_NAME
                    )
                ),
                PlanStep(
                    id = planId + "-step-2",
                    order = 2,
                    toolId = "ui_tiktok",
                    action = AutomationAction.WaitForScreen(TikTokPlanConfig.PACKAGE_NAME, 5000),
                    successRule = VerificationRule(
                        VerificationType.PACKAGE_IN_FOREGROUND,
                        TikTokPlanConfig.PACKAGE_NAME
                    )
                ),
                // DIBLOKIR seperti langkah 3 follow: membuka video
                // target butuh selector dari dumpTree, bukan tebakan.
                PlanStep(
                    id = planId + "-step-3",
                    order = 3,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Wait(2000),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-4",
                    order = 4,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Wait(safetyDelayMs),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-5",
                    order = 5,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Click(
                        selector = ElementSelector.ByContentDescription(TikTokPlanConfig.TODO_LIKE_BUTTON_DESC),
                        timeout = 5000
                    ),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-6",
                    order = 6,
                    toolId = "ui_tiktok",
                    action = AutomationAction.Wait(2000),
                    successRule = VerificationRule(
                        VerificationType.SCREEN_TEXT_CONTAINS,
                        TikTokPlanConfig.TODO_LIKED_PROOF_TEXT
                    )
                )
            )
        )
    }

    /** Jalankan satu follow. Ditolak bila selector belum tervalidasi. */
    suspend fun executeFollow(
        account: BotAccount,
        targetUsername: String,
        onCheckpoint: suspend (PlanStep) -> Unit = {}
    ): PlanExecutionResult {
        if (!isValidated) {
            return PlanExecutionResult(
                planId = "tt-follow-blocked",
                status = TaskPlanStatus.FAILED,
                message = "Selector TikTok belum tervalidasi (TikTokPlanConfig masih TODO_VALIDATE) — " +
                    "validasi dulu dengan ScreenReader.dumpTree() di HP iwe, jangan jalankan follow sungguhan"
            )
        }
        val delayMs = safetyEngine.randomDelay(BotActionType.FOLLOW)
        val plan = buildFollowPlan(account, targetUsername, delayMs)
        return planExecutor.execute(
            plan = plan,
            getService = { serviceManager.getService() },
            onCheckpoint = onCheckpoint
        )
    }

    /** Jalankan satu like. Ditolak bila selector belum tervalidasi. */
    suspend fun executeLike(
        account: BotAccount,
        targetVideo: String,
        onCheckpoint: suspend (PlanStep) -> Unit = {}
    ): PlanExecutionResult {
        if (!isValidated) {
            return PlanExecutionResult(
                planId = "tt-like-blocked",
                status = TaskPlanStatus.FAILED,
                message = "Selector TikTok belum tervalidasi (TikTokPlanConfig masih TODO_VALIDATE) — " +
                    "validasi dulu dengan ScreenReader.dumpTree() di HP iwe, jangan jalankan like sungguhan"
            )
        }
        val delayMs = safetyEngine.randomDelay(BotActionType.LIKE)
        val plan = buildLikePlan(account, targetVideo, delayMs)
        return planExecutor.execute(
            plan = plan,
            getService = { serviceManager.getService() },
            onCheckpoint = onCheckpoint
        )
    }
}
