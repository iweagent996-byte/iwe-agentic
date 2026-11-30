package com.iwe.agentic.automation.core

import android.accessibilityservice.AccessibilityService
import com.iwe.agentic.automation.model.TaskPlan
import com.iwe.agentic.automation.model.TaskPlanStatus
import com.iwe.agentic.automation.model.PlanStep
import com.iwe.agentic.automation.model.VerificationType
import kotlinx.coroutines.delay
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hasil eksekusi satu TaskPlan.
 *
 * [status] DONE hanya bila semua langkah selesai dan langkah terakhir
 * terverifikasi. UNVERIFIED bila eksekusi berhenti di suatu langkah
 * yang tidak terverifikasi setelah semua percobaan. FAILED hanya untuk
 * kegagalan sistem (service tidak tersedia / exception), bukan untuk
 * kegagalan verifikasi.
 *
 * [lastCheckpointStepId] adalah id langkah terakhir yang selesai —
 * pemanggil wajib menyimpannya ke AgentTaskEntity.checkpointStepId
 * agar eksekusi bisa dilanjutkan dari sana, bukan dari awal.
 */
data class PlanExecutionResult(
    val planId: String,
    val status: TaskPlanStatus,
    val completedStepIds: List<String> = emptyList(),
    val unverifiedStepIds: List<String> = emptyList(),
    val lastCheckpointStepId: String? = null,
    val failedStepId: String? = null,
    val message: String? = null,
    val evidenceText: String? = null
)

/**
 * PlanExecutor — menjalankan TaskPlan langkah demi langkah
 * (Blueprint Kelebihan 1 dan 3).
 *
 * Executor hanya menjalankan langkah; ia tidak memutuskan langkah
 * berikutnya (itu tugas Hermes/planner). Setiap langkah yang selesai
 * menulis checkpoint lewat [onCheckpoint] dan mengembalikan
 * [PlanExecutionResult] berisi checkpoint terakhir.
 *
 * Aturan retry (Blueprint Bab 8): maksimal [PlanStep.maxRetry]
 * (default 3) per langkah, dengan jeda antar percobaan. Sebelum
 * percobaan ulang, ResultVerifier memeriksa dulu apakah postingan
 * sebenarnya sudah terbit — mencegah duplikat.
 */
@Singleton
class PlanExecutor @Inject constructor(
    private val actionPerformer: ActionPerformer,
    private val resultVerifier: ResultVerifier
) {

    /**
     * Eksekusi rencana.
     *
     * @param startFromCheckpoint id langkah terakhir yang sudah selesai.
     *  Bila diisi, eksekusi dilanjutkan dari langkah setelahnya.
     *  Bila id tidak ditemukan, eksekusi dimulai dari awal dan dicatat
     *  di log (checkpoint dianggap hilang, bukan error fatal).
     * @param onCheckpoint dipanggil setiap kali satu langkah selesai,
     *  supaya pemanggil bisa menyimpan checkpointStepId ke database.
     */
    suspend fun execute(
        plan: TaskPlan,
        getService: () -> AccessibilityService?,
        startFromCheckpoint: String? = null,
        onCheckpoint: suspend (PlanStep) -> Unit = {}
    ): PlanExecutionResult {
        if (plan.isEmpty()) {
            return PlanExecutionResult(
                planId = plan.id,
                status = TaskPlanStatus.FAILED,
                message = "TaskPlan tidak punya langkah"
            )
        }

        if (getService() == null) {
            return PlanExecutionResult(
                planId = plan.id,
                status = TaskPlanStatus.FAILED,
                message = "AccessibilityService tidak tersedia"
            )
        }

        val sortedSteps = plan.sortedSteps
        val startIndex = if (startFromCheckpoint == null) {
            0
        } else {
            val index = sortedSteps.indexOfFirst { it.id == startFromCheckpoint }
            if (index == -1) {
                Timber.w("PlanExecutor: checkpoint tidak ditemukan, mulai dari awal")
                0
            } else {
                index + 1
            }
        }

        val completedStepIds = mutableListOf<String>()
        val unverifiedStepIds = mutableListOf<String>()
        var lastCheckpointStepId: String? = startFromCheckpoint
        var lastEvidence: String? = null

        for (stepIndex in startIndex until sortedSteps.size) {
            val step = sortedSteps[stepIndex]
            Timber.d("PlanExecutor: langkah order=${step.order} tool=${step.toolId}")

            val stepResult = executeStepWithRetry(step, getService) { outcome ->
                if (outcome is VerificationOutcome.Verified) lastEvidence = outcome.evidenceText
            }

            if (!stepResult.first) {
                return PlanExecutionResult(
                    planId = plan.id,
                    status = TaskPlanStatus.UNVERIFIED,
                    completedStepIds = completedStepIds,
                    unverifiedStepIds = unverifiedStepIds,
                    lastCheckpointStepId = lastCheckpointStepId,
                    failedStepId = step.id,
                    message = stepResult.second,
                    evidenceText = lastEvidence
                )
            }

            if (stepResult.third) {
                // Dijalankan tanpa bukti (NO_PROOF): lanjut, tapi dicatat.
                unverifiedStepIds.add(step.id)
            }
            completedStepIds.add(step.id)
            lastCheckpointStepId = step.id
            onCheckpoint(step)
        }

        // DONE hanya bila langkah terakhir terverifikasi (bukan NO_PROOF).
        val finalStep = sortedSteps.last()
        val finalVerified = finalStep.id !in unverifiedStepIds
        return if (finalVerified) {
            PlanExecutionResult(
                planId = plan.id,
                status = TaskPlanStatus.DONE,
                completedStepIds = completedStepIds,
                unverifiedStepIds = unverifiedStepIds,
                lastCheckpointStepId = lastCheckpointStepId,
                message = "Rencana selesai dan terverifikasi",
                evidenceText = lastEvidence
            )
        } else {
            PlanExecutionResult(
                planId = plan.id,
                status = TaskPlanStatus.UNVERIFIED,
                completedStepIds = completedStepIds,
                unverifiedStepIds = unverifiedStepIds,
                lastCheckpointStepId = lastCheckpointStepId,
                message = "Semua langkah dijalankan tetapi langkah terakhir tidak terverifikasi",
                evidenceText = lastEvidence
            )
        }
    }

    /**
     * Menjalankan satu langkah dengan retry.
     * @return Triple(selesai, pesan bila gagal, tanpaBukti)
     */
    private suspend fun executeStepWithRetry(
        step: PlanStep,
        getService: () -> AccessibilityService?,
        onVerified: (VerificationOutcome) -> Unit
    ): Triple<Boolean, String?, Boolean> {
        val maxAttempts = step.maxRetry.coerceAtLeast(1)
        var lastMessage: String? = null
        var noProof = false

        for (attempt in 1..maxAttempts) {
            val actionResult = try {
                actionPerformer.execute(getService, step.action)
            } catch (e: Exception) {
                Timber.e(e, "PlanExecutor: exception saat menjalankan langkah")
                return Triple(false, "Exception saat menjalankan langkah", false)
            }

            if (actionResult.isError || actionResult.isTimeout) {
                lastMessage = "Aksi gagal"
                Timber.w("PlanExecutor: langkah percobaan gagal")
                if (attempt < maxAttempts) {
                    delay(1000L * attempt)
                    continue
                }
                return Triple(false, lastMessage, false)
            }

            val outcome = resultVerifier.verify(getService, step.successRule)
            when (outcome) {
                is VerificationOutcome.Verified -> {
                    onVerified(outcome)
                    return Triple(true, null, false)
                }
                is VerificationOutcome.Unverified -> {
                    if (step.successRule.type == VerificationType.NO_PROOF) {
                        // Langkah navigasi perantara tanpa bukti: lanjut dengan catatan.
                        Timber.w("PlanExecutor: langkah tanpa bukti (NO_PROOF), lanjut")
                        noProof = true
                        return Triple(true, null, true)
                    }
                    // Sebelum retry: periksa dulu apakah sebenarnya sudah terbit.
                    delay(500)
                    if (resultVerifier.checkAlreadyPublished(getService, step.successRule)) {
                        val recheck = resultVerifier.verify(getService, step.successRule)
                        if (recheck is VerificationOutcome.Verified) {
                            onVerified(recheck)
                            return Triple(true, null, false)
                        }
                    }
                    lastMessage = "Belum terverifikasi"
                    Timber.w("PlanExecutor: langkah belum terverifikasi")
                    if (attempt < maxAttempts) delay(1000L * attempt)
                }
                is VerificationOutcome.Failed -> {
                    lastMessage = "Verifikasi gagal"
                    if (attempt < maxAttempts) delay(1000L * attempt)
                }
            }
        }

        return Triple(false, lastMessage ?: "Langkah tidak terverifikasi setelah percobaan", noProof)
    }
}
