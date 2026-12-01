package com.iwe.agentic.automation.core

import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderStatus
import com.iwe.agentic.domain.model.BotTask
import com.iwe.agentic.domain.model.BotTaskStatus
import com.iwe.agentic.domain.model.SessionReport
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OrderProgressTracker — menghitung ulang progres order dari
 * tugas-tugasnya (Tahap 3). Murni logika.
 *
 * Aturan yang dipegang teguh (blueprint Bab Data dan Status):
 * - [BotOrder.completedVerified] HANYA jumlah dari
 *   [BotTask.completedVerified] tugas-tugasnya — dan tugas hanya
 *   menambah angka itu untuk aksi DONE yang terverifikasi.
 * - UNVERIFIED tidak pernah dihitung sukses, tidak di order,
 *   tidak di laporan, tidak di tagihan pelanggan.
 * - Status order dihitung dari tugas, bukan ditebak:
 *   COMPLETED bila semua unit terverifikasi; PARTIAL bila ada
 *   progres tapi belum penuh dan tidak ada tugas berjalan;
 *   UNVERIFIED bila tidak ada satu pun unit terverifikasi dan
 *   semua tugas UNVERIFIED; FAILED bila semua tugas FAILED;
 *   RUNNING bila masih ada tugas PENDING / RUNNING.
 */
@Singleton
class OrderProgressTracker @Inject constructor() {

    /** Hitung ulang order dari tugas-tugasnya saat ini. */
    fun recompute(order: BotOrder, tasks: List<BotTask>): BotOrder {
        val verified = tasks.sumOf { it.completedVerified }
        val status = deriveStatus(order, tasks, verified)
        return order.copy(completedVerified = verified, status = status)
    }

    fun deriveStatus(
        order: BotOrder,
        tasks: List<BotTask>,
        verified: Int = tasks.sumOf { it.completedVerified }
    ): BotOrderStatus {
        if (order.quantity <= 0) return BotOrderStatus.PENDING
        if (verified >= order.quantity) return BotOrderStatus.COMPLETED
        if (tasks.isEmpty()) return BotOrderStatus.PENDING
        val hasRunning = tasks.any {
            it.status == BotTaskStatus.PENDING || it.status == BotTaskStatus.RUNNING
        }
        if (hasRunning) return BotOrderStatus.RUNNING
        if (verified > 0) return BotOrderStatus.PARTIAL
        if (tasks.all { it.status == BotTaskStatus.UNVERIFIED }) {
            return BotOrderStatus.UNVERIFIED
        }
        if (tasks.all { it.status == BotTaskStatus.FAILED }) {
            return BotOrderStatus.FAILED
        }
        if (tasks.all { it.status == BotTaskStatus.CANCELLED }) {
            return BotOrderStatus.FAILED
        }
        return BotOrderStatus.PARTIAL
    }

    /** Ringkasan satu sesi dari tugas-tugas order itu. */
    fun sessionReport(orderId: String, tasks: List<BotTask>): SessionReport {
        val processed = tasks.sumOf { it.completedVerified } +
            tasks.count { it.status == BotTaskStatus.FAILED } +
            tasks.count { it.status == BotTaskStatus.UNVERIFIED }
        return SessionReport(
            orderId = orderId,
            processed = processed,
            verified = tasks.sumOf { it.completedVerified },
            failed = tasks.count { it.status == BotTaskStatus.FAILED },
            unverified = tasks.count { it.status == BotTaskStatus.UNVERIFIED }
        )
    }
}
