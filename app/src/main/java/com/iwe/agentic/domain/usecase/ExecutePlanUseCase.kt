package com.iwe.agentic.domain.usecase

import com.iwe.agentic.automation.accessibility.ServiceManager
import com.iwe.agentic.automation.core.PlanExecutionResult
import com.iwe.agentic.automation.core.PlanExecutor
import com.iwe.agentic.automation.model.PlanStep
import com.iwe.agentic.automation.model.TaskPlan
import com.iwe.agentic.automation.model.TaskPlanStatus
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ExecutePlanUseCase — pintu masuk domain untuk menjalankan satu
 * TaskPlan (Blueprint Kelebihan 1).
 *
 * Catatan penempatan (jujur, Tahap 1): use case ini bergantung pada
 * [PlanExecutor] dan [ServiceManager] dari lapisan automation, karena
 * di repo saat ini AgentTaskRepository belum terikat di DI dan
 * implementasinya masih placeholder. Ini trade-off sadar untuk
 * Tahap 1. Pada Tahap 5 (ToolRegistry), dependensi ini diganti
 * dengan interface port di domain.
 *
 * Penyimpanan checkpoint TIDAK dilakukan di sini: pemanggil menerima
 * [PlanExecutionResult.lastCheckpointStepId] dan menyimpannya sendiri
 * ke AgentTaskEntity.checkpointStepId (misalnya lewat
 * AgentTaskDao.updateCheckpoint). [onCheckpoint] dipanggil setiap
 * langkah selesai, supaya pemanggil bisa menyimpan checkpoint
 * selangkah demi selangkah, bukan hanya di akhir.
 */
@Singleton
class ExecutePlanUseCase @Inject constructor(
    private val planExecutor: PlanExecutor,
    private val serviceManager: ServiceManager
) {

    /**
     * Jalankan rencana dari awal.
     */
    suspend operator fun invoke(
        plan: TaskPlan,
        onCheckpoint: suspend (PlanStep) -> Unit = {}
    ): PlanExecutionResult {
        if (!serviceManager.isServiceReady()) {
            Timber.e("ExecutePlanUseCase: AccessibilityService tidak siap")
            return PlanExecutionResult(
                planId = plan.id,
                status = TaskPlanStatus.FAILED,
                message = "AccessibilityService tidak siap — arahkan pengguna ke layar permission"
            )
        }
        return planExecutor.execute(
            plan = plan,
            getService = { serviceManager.getService() },
            onCheckpoint = onCheckpoint
        )
    }

    /**
     * Lanjutkan rencana dari checkpoint terakhir
     * (AgentTaskEntity.checkpointStepId), bukan dari awal.
     */
    suspend fun resume(
        plan: TaskPlan,
        checkpointStepId: String?,
        onCheckpoint: suspend (PlanStep) -> Unit = {}
    ): PlanExecutionResult {
        if (!serviceManager.isServiceReady()) {
            return PlanExecutionResult(
                planId = plan.id,
                status = TaskPlanStatus.FAILED,
                lastCheckpointStepId = checkpointStepId,
                message = "AccessibilityService tidak siap — arahkan pengguna ke layar permission"
            )
        }
        return planExecutor.execute(
            plan = plan,
            getService = { serviceManager.getService() },
            startFromCheckpoint = checkpointStepId,
            onCheckpoint = onCheckpoint
        )
    }
}
