package com.iwe.agentic.domain.usecase

import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderSource
import com.iwe.agentic.domain.model.BotOrderStatus
import com.iwe.agentic.domain.model.DepositStatus
import com.iwe.agentic.domain.model.ServiceCatalogItem
import com.iwe.agentic.domain.repository.BotOrderRepository
import com.iwe.agentic.domain.repository.DashboardSettingsRepository
import com.iwe.agentic.domain.repository.DepositRepository
import com.iwe.agentic.domain.repository.ServiceCatalogRepository
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CreateDashboardOrderUseCase — membuat order dari dashboard #23.
 *
 * Validasi: target tidak kosong, jumlah dalam batas layanan
 * (min/max katalog), dan dashboard sedang menerima order baru
 * (pengaturan admin). Harga yang dipakai adalah harga CONTOH dari
 * katalog — BUKAN harga final (lihat ServiceCatalogItem).
 *
 * Deposit: saldo dihitung dari deposit CONFIRMED (manual) dikurangi
 * estimasi biaya order aktif. [canAfford] hanya memberi tahu —
 * pembuatan order TIDAK diblokir otomatis di v1 ini, karena
 * deposit masih manual dan iwe yang memutuskan. UI dashboard
 * menampilkan peringatan saldo tidak cukup supaya iwe sadar.
 */
@Singleton
class CreateDashboardOrderUseCase @Inject constructor(
    private val botOrderRepository: BotOrderRepository,
    private val serviceCatalogRepository: ServiceCatalogRepository,
    private val depositRepository: DepositRepository,
    private val dashboardSettingsRepository: DashboardSettingsRepository
) {

    suspend fun createOrder(
        service: ServiceCatalogItem,
        target: String,
        quantity: Int,
        perSessionQuantity: Int? = null,
        sessionIntervalHours: Int? = null
    ): BotOrder {
        val settings = dashboardSettingsRepository.getSettings()
        require(settings?.allowNewOrders != false) {
            "Dashboard sedang tidak menerima order baru (pengaturan admin)"
        }
        val cleanTarget = target.trim().removePrefix("@")
        require(cleanTarget.isNotBlank()) { "Target (username / video) tidak boleh kosong" }
        require(quantity in service.minQuantity..service.maxQuantity) {
            "Jumlah harus ${service.minQuantity}-${service.maxQuantity} untuk layanan ini"
        }
        val perSession = (perSessionQuantity ?: service.defaultPerSession).coerceAtLeast(1)
        val interval = (sessionIntervalHours ?: service.defaultIntervalHours).coerceAtLeast(1)
        val order = BotOrder(
            id = UUID.randomUUID().toString(),
            target = cleanTarget,
            action = service.action,
            quantity = quantity,
            completedVerified = 0,
            status = BotOrderStatus.PENDING,
            source = BotOrderSource.DASHBOARD_23,
            perSessionQuantity = perSession,
            sessionIntervalHours = interval,
            pricePerUnitExample = service.pricePerUnitExample
        )
        botOrderRepository.saveOrder(order)
        return order
    }

    /** Saldo deposit yang sudah dikonfirmasi manual (Rp). */
    suspend fun confirmedBalance(): Long {
        val deposits = depositRepository.getAllDeposits().first()
        return deposits
            .filter { it.status == DepositStatus.CONFIRMED }
            .sumOf { it.amount }
    }

    /** Estimasi biaya order dari harga CONTOH (Rp). Bukan tagihan final. */
    fun estimateCost(order: BotOrder): Long = order.estimatedCostExample

    /** Apakah saldo deposit terkonfirmasi cukup untuk estimasi biaya order ini. */
    suspend fun canAfford(order: BotOrder): Boolean =
        confirmedBalance() >= estimateCost(order)

    /** Buat order manual iwe (tanpa katalog) — dipakai Account Manager / tes. */
    suspend fun createManualOrder(
        target: String,
        action: BotActionType,
        quantity: Int,
        perSessionQuantity: Int = 50,
        sessionIntervalHours: Int = 6
    ): BotOrder {
        val cleanTarget = target.trim().removePrefix("@")
        require(cleanTarget.isNotBlank()) { "Target tidak boleh kosong" }
        require(quantity > 0) { "Jumlah harus lebih dari 0" }
        val order = BotOrder(
            id = UUID.randomUUID().toString(),
            target = cleanTarget,
            action = action,
            quantity = quantity,
            status = BotOrderStatus.PENDING,
            source = BotOrderSource.MANUAL,
            perSessionQuantity = perSessionQuantity.coerceAtLeast(1),
            sessionIntervalHours = sessionIntervalHours.coerceAtLeast(1)
        )
        botOrderRepository.saveOrder(order)
        return order
    }
}
