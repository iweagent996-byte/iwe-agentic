package com.iwe.agentic.automation.model

/**
 * TaskPlan — rencana eksplisit satu tugas agen (Blueprint Prinsip 1:
 * rencana dulu, eksekusi kemudian).
 *
 * Hermes (planner) menyusun TaskPlan, menyimpannya, dan baru
 * mengeksekusinya langkah demi langkah lewat PlanExecutor. Rencana bisa
 * ditampilkan ke pengguna, di-approve, dilanjutkan setelah HP restart
 * (lewat checkpointStepId di AgentTaskEntity), dan diaudit.
 *
 * Catatan penempatan: blueprint menempatkan TaskPlan di domain/model,
 * tetapi di Tahap 1 ini ia tinggal di automation/model karena PlanStep
 * memegang AutomationAction (lapisan automation). Domain tetap tidak
 * tahu soal Android; pemindahan ke domain lewat interface port adalah
 * pekerjaan Tahap 5 (ToolRegistry).
 */
data class TaskPlan(
    val id: String,
    val goalId: String = "",
    val agentId: String = "",
    val title: String,
    val platform: String,
    val steps: List<PlanStep> = emptyList(),
    val status: TaskPlanStatus = TaskPlanStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /** Langkah-langkah dalam urutan eksekusi. */
    val sortedSteps: List<PlanStep> get() = steps.sortedBy { it.order }

    fun stepById(stepId: String): PlanStep? = steps.firstOrNull { it.id == stepId }

    fun isEmpty(): Boolean = steps.isEmpty()
}

/**
 * Status rencana. Satu himpunan status dipakai konsisten di semua
 * lapisan (Blueprint Bab 5). UNVERIFIED artinya eksekusi berhenti
 * karena hasil suatu langkah belum terbukti — bukan berarti gagal.
 */
enum class TaskPlanStatus {
    PENDING,
    RUNNING,
    DONE,
    FAILED,
    UNVERIFIED,
    WAITING_APPROVAL
}
