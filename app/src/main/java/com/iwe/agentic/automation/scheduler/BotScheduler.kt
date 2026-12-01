package com.iwe.agentic.automation.scheduler

import com.iwe.agentic.automation.core.KillSwitch
import com.iwe.agentic.automation.core.OrderProgressTracker
import com.iwe.agentic.automation.model.TaskPlanStatus
import com.iwe.agentic.domain.model.BotOrderStatus
import com.iwe.agentic.domain.model.BotTask
import com.iwe.agentic.domain.model.BotTaskStatus
import com.iwe.agentic.domain.model.SessionReport
import com.iwe.agentic.domain.repository.BotOrderRepository
import com.iwe.agentic.domain.repository.BotTaskRepository
import com.iwe.agentic.domain.usecase.RunBotEngagementUseCase
import com.iwe.agentic.domain.usecase.SplitOrderUseCase
import kotlinx.coroutines.delay
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * BotScheduler — scheduler multi-akun Tahap 3.
 *
 * Satu sesi = satu order yang dipecah ke akun-akun SEHAT saja
 * (OrderSplitter), dikerjakan akun demi akun dengan jeda antar
 * akun, dan dilaporkan di akhir sesi (diproses / terverifikasi /
 * gagal / UNVERIFIED).
 *
 * Aturan sesi:
 * - Kill switch diperiksa sebelum setiap unit: bila aktif, sesi
 *   berhenti dan tugas yang tersisa dibatalkan (CANCELLED).
 * - Tugas yang tertunda dari sesi sebelumnya DILANJUTKAN dulu
 *   (resume dari jumlah yang sudah terverifikasi, bukan dari nol)
 *   sebelum order dipecah lagi — checkpoint ada di BotTask.
 * - Hanya DONE terverifikasi yang menambah hitungan (itu sudah
 *   dijamin RunBotEngagementUseCase). UNVERIFIED dicatat jujur
 *   dan tidak dihitung sukses.
 * - Bila Safety Engine menolak (cap habis), tugas itu berhenti —
 *   cap tidak pernah dipaksa.
 *
 * CATATAN: selama TikTokEngagementAutomator belum tervalidasi
 * (isValidated = false), setiap unit akan FAILED dengan pesan
 * "selector belum tervalidasi" — itu perilaku yang benar: sesi
 * berjalan sebagai latihan kering (dry-run) tanpa aksi sungguhan
 * sampai iwe memvalidasi selector dari dumpTree.
 */
@Singleton
class BotScheduler @Inject constructor(
    private val botOrderRepository: BotOrderRepository,
    private val botTaskRepository: BotTaskRepository,
    private val splitOrderUseCase: SplitOrderUseCase,
    private val orderProgressTracker: OrderProgressTracker,
    private val killSwitch: KillSwitch,
    private val runBotEngagementUseCase: RunBotEngagementUseCase
) {

    companion object {
        /** Jeda antar akun dalam satu sesi (ms) — akun tidak mulai bersamaan. */
        const val INTER_ACCOUNT_DELAY_MS = 15_000L
    }

    /**
     * Jalankan satu sesi untuk satu order. Mengembalikan laporan sesi.
     * Aman dipanggil berulang: tugas yang sudah COMPLETED tidak
     * dikerjakan lagi.
     */
    suspend fun runOrder(
        orderId: String,
        nowMs: Long = System.currentTimeMillis()
    ): SessionReport {
        if (killSwitch.isStopped()) {
            return SessionReport(
                orderId = orderId,
                stoppedByKillSwitch = true,
                message = "Kill switch aktif — sesi tidak dimulai"
            )
        }
        val order = botOrderRepository.getOrderById(orderId)
            ?: return SessionReport(orderId = orderId, message = "Order tidak ditemukan: $orderId")
        if (order.status == BotOrderStatus.COMPLETED ||
            order.status == BotOrderStatus.FAILED ||
            order.status == BotOrderStatus.REFUNDED
        ) {
            return SessionReport(orderId = orderId, message = "Order sudah ${order.status} — tidak dijalankan")
        }

        // Resume dulu: tugas PENDING / RUNNING dari sesi sebelumnya.
        val existing = botTaskRepository.getTasksByOrderOnce(orderId)
            .filter { it.status == BotTaskStatus.PENDING || it.status == BotTaskStatus.RUNNING }
        val tasks: List<BotTask> = if (existing.isNotEmpty()) {
            existing
        } else {
            val nextSession = (botTaskRepository.getTasksByOrderOnce(orderId)
                .maxOfOrNull { it.sessionIndex } ?: -1) + 1
            splitOrderUseCase.splitOrder(orderId, sessionIndex = nextSession, nowMs = nowMs)
        }
        if (tasks.isEmpty()) {
            return SessionReport(
                orderId = orderId,
                message = "Tidak ada akun SEHAT / kapasitas pasukan habis — " +
                    "order tetap ${order.status}, coba lagi di sesi berikut"
            )
        }

        var verified = 0
        var failed = 0
        var unverified = 0
        var stopped = false

        for ((taskIndex, task) in tasks.withIndex()) {
            if (killSwitch.isStopped()) {
                cancelRemaining(tasks, taskIndex)
                stopped = true
                break
            }
            // Jeda antar akun (kecuali akun pertama).
            if (taskIndex > 0) delay(INTER_ACCOUNT_DELAY_MS)

            var current = task.copy(status = BotTaskStatus.RUNNING, updatedAt = nowMs)
            botTaskRepository.saveTask(current)
            var remaining = current.quantity - current.completedVerified
            var taskFailed = 0
            var taskUnverified = 0

            while (remaining > 0) {
                if (killSwitch.isStopped()) {
                    stopped = true
                    break
                }
                val result = when (current.action) {
                    com.iwe.agentic.domain.model.BotActionType.FOLLOW ->
                        runBotEngagementUseCase.follow(current.botAccountId, current.target)
                    com.iwe.agentic.domain.model.BotActionType.LIKE ->
                        runBotEngagementUseCase.like(current.botAccountId, current.target)
                }
                when (result.status) {
                    TaskPlanStatus.DONE -> {
                        verified++
                        remaining--
                        current = current.copy(
                            completedVerified = current.completedVerified + 1,
                            checkpointStepId = result.lastCheckpointStepId,
                            updatedAt = System.currentTimeMillis()
                        )
                        botTaskRepository.saveTask(current)
                    }
                    TaskPlanStatus.UNVERIFIED -> {
                        unverified++
                        taskUnverified++
                        remaining--
                        Timber.w("BotScheduler: UNVERIFIED di tugas ${current.id} — dicatat, bukan sukses")
                    }
                    else -> {
                        failed++
                        taskFailed++
                        // FAILED karena cap / ditolak Safety Engine / kill
                        // switch: berhenti di tugas ini, jangan dipaksa.
                        remaining = 0
                        Timber.w("BotScheduler: FAILED di tugas ${current.id} — ${result.message}")
                    }
                }
            }

            current = when {
                stopped -> current.copy(status = BotTaskStatus.CANCELLED)
                current.completedVerified >= current.quantity -> current.copy(status = BotTaskStatus.COMPLETED)
                current.completedVerified > 0 -> current.copy(status = BotTaskStatus.PARTIAL)
                taskUnverified > 0 && taskFailed == 0 -> current.copy(status = BotTaskStatus.UNVERIFIED)
                taskFailed > 0 -> current.copy(status = BotTaskStatus.FAILED)
                else -> current.copy(status = BotTaskStatus.PENDING)
            }.copy(updatedAt = System.currentTimeMillis())
            botTaskRepository.saveTask(current)

            if (stopped) {
                cancelRemaining(tasks, taskIndex + 1)
                break
            }
        }

        // Hitung ulang progres order dari semua tugasnya.
        val allTasks = botTaskRepository.getTasksByOrderOnce(orderId)
        val updatedOrder = orderProgressTracker.recompute(order, allTasks)
        botOrderRepository.saveOrder(updatedOrder.copy(updatedAt = System.currentTimeMillis()))

        return SessionReport(
            orderId = orderId,
            processed = verified + failed + unverified,
            verified = verified,
            failed = failed,
            unverified = unverified,
            stoppedByKillSwitch = stopped,
            message = "Sesi selesai: order ${updatedOrder.target} " +
                "terverifikasi ${updatedOrder.completedVerified}/${updatedOrder.quantity} " +
                "(status ${updatedOrder.status})"
        )
    }

    /** Batalkan tugas-tugas yang belum dikerjakan (mis. kill switch ditekan). */
    private suspend fun cancelRemaining(tasks: List<BotTask>, fromIndex: Int) {
        for (i in fromIndex until tasks.size) {
            val task = tasks[i]
            if (task.status == BotTaskStatus.PENDING || task.status == BotTaskStatus.RUNNING) {
                botTaskRepository.saveTask(
                    task.copy(status = BotTaskStatus.CANCELLED, updatedAt = System.currentTimeMillis())
                )
            }
        }
    }
}
