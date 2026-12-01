package com.iwe.agentic.presentation.ui.dashboard23

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iwe.agentic.automation.scheduler.BotScheduler
import com.iwe.agentic.data.local.db.dao.ActionLogDao
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.BotOrderStatus
import com.iwe.agentic.domain.model.BotTask
import com.iwe.agentic.domain.model.DashboardSettings
import com.iwe.agentic.domain.model.Deposit
import com.iwe.agentic.domain.model.DepositStatus
import com.iwe.agentic.domain.model.ServiceCatalogItem
import com.iwe.agentic.domain.repository.BotOrderRepository
import com.iwe.agentic.domain.repository.BotTaskRepository
import com.iwe.agentic.domain.repository.DashboardSettingsRepository
import com.iwe.agentic.domain.repository.DepositRepository
import com.iwe.agentic.domain.repository.ServiceCatalogRepository
import com.iwe.agentic.domain.usecase.CreateDashboardOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel dashboard #23 (Tahap 4).
 *
 * Katalog layanan, order, deposit manual, dan pengaturan harga /
 * kebijakan (semua harga CONTOH — lihat ServiceCatalogItem).
 * Deposit di sini MANUAL: tidak ada payment gateway; admin yang
 * mengonfirmasi transfer setelah memeriksa mutasi.
 */
@HiltViewModel
class Dashboard23ViewModel @Inject constructor(
    private val serviceCatalogRepository: ServiceCatalogRepository,
    private val botOrderRepository: BotOrderRepository,
    private val botTaskRepository: BotTaskRepository,
    private val depositRepository: DepositRepository,
    private val dashboardSettingsRepository: DashboardSettingsRepository,
    private val createDashboardOrderUseCase: CreateDashboardOrderUseCase,
    private val botScheduler: BotScheduler,
    private val actionLogDao: ActionLogDao
) : ViewModel() {

    val catalog: StateFlow<List<ServiceCatalogItem>> =
        serviceCatalogRepository.getAllServices()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<BotOrder>> =
        botOrderRepository.getAllOrders()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deposits: StateFlow<List<Deposit>> =
        depositRepository.getAllDeposits()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _balance = MutableStateFlow(0L)
    val balance: StateFlow<Long> = _balance.asStateFlow()

    private val _settings = MutableStateFlow<DashboardSettings?>(null)
    val settings: StateFlow<DashboardSettings?> = _settings.asStateFlow()

    private val _selectedOrder = MutableStateFlow<BotOrder?>(null)
    val selectedOrder: StateFlow<BotOrder?> = _selectedOrder.asStateFlow()

    private val _orderTasks = MutableStateFlow<List<BotTask>>(emptyList())
    val orderTasks: StateFlow<List<BotTask>> = _orderTasks.asStateFlow()

    private val _orderLogs = MutableStateFlow<List<String>>(emptyList())
    val orderLogs: StateFlow<List<String>> = _orderLogs.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private var tasksJob: Job? = null

    init {
        viewModelScope.launch {
            // Seed katalog contoh bila masih kosong.
            val existing = serviceCatalogRepository.getAllServices().first()
            if (existing.isEmpty()) {
                ServiceCatalogItem.defaultCatalog().forEach {
                    serviceCatalogRepository.saveService(it)
                }
            }
            // Seed pengaturan bila belum ada.
            if (dashboardSettingsRepository.getSettings() == null) {
                dashboardSettingsRepository.saveSettings(DashboardSettings())
            }
            _settings.value = dashboardSettingsRepository.getSettings()
            refreshBalance()
        }
    }

    fun refreshBalance() {
        viewModelScope.launch {
            _balance.value = createDashboardOrderUseCase.confirmedBalance()
        }
    }

    fun createOrder(serviceId: String, target: String, quantity: Int, perSession: Int, intervalHours: Int) {
        viewModelScope.launch {
            try {
                val service = serviceCatalogRepository.getServiceById(serviceId)
                    ?: run { _message.value = "Layanan tidak ditemukan"; return@launch }
                val order = createDashboardOrderUseCase.createOrder(
                    service = service,
                    target = target,
                    quantity = quantity,
                    perSessionQuantity = perSession,
                    sessionIntervalHours = intervalHours
                )
                val afford = createDashboardOrderUseCase.canAfford(order)
                _message.value = "Order dibuat: ${order.action} ${order.target} x${order.quantity} " +
                    "(estimasi CONTOH Rp${order.estimatedCostExample})." +
                    if (!afford) " PERINGATAN: saldo deposit terkonfirmasi (Rp${_balance.value}) kurang dari estimasi — cek deposit sebelum menjalankan." else ""
                refreshBalance()
            } catch (e: Exception) {
                _message.value = "Gagal buat order: ${e.message}"
            }
        }
    }

    fun selectOrder(order: BotOrder) {
        _selectedOrder.value = order
        tasksJob?.cancel()
        tasksJob = viewModelScope.launch {
            botTaskRepository.getTasksByOrder(order.id).collect { tasks ->
                _orderTasks.value = tasks
            }
        }
        viewModelScope.launch {
            val logs = actionLogDao.getRecentLogs(200).first()
            _orderLogs.value = logs
                .filter { it.target == order.target }
                .take(50)
                .map { "${it.botAccountUsername}: ${it.action} ${it.target} — ${it.result}" }
        }
    }

    fun runOrder(orderId: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val report = botScheduler.runOrder(orderId)
                _message.value = report.message
                    ?: "Sesi selesai: terverifikasi ${report.verified}, gagal ${report.failed}, UNVERIFIED ${report.unverified}"
                _selectedOrder.value = botOrderRepository.getOrderById(orderId)
            } catch (e: Exception) {
                _message.value = "Sesi gagal: ${e.message}"
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun addDeposit(amount: Long, note: String) {
        viewModelScope.launch {
            if (amount <= 0) {
                _message.value = "Jumlah deposit harus lebih dari 0"
                return@launch
            }
            depositRepository.saveDeposit(
                Deposit(id = UUID.randomUUID().toString(), amount = amount, note = note)
            )
            _message.value = "Deposit Rp$amount dicatat sebagai PENDING — konfirmasi manual setelah cek mutasi transfer"
        }
    }

    /** Konfirmasi manual admin: deposit baru bisa dipakai setelah ini. */
    fun confirmDeposit(id: String) {
        viewModelScope.launch {
            val deposit = depositRepository.getDepositById(id) ?: return@launch
            depositRepository.saveDeposit(
                deposit.copy(status = DepositStatus.CONFIRMED, confirmedAt = System.currentTimeMillis())
            )
            refreshBalance()
            _message.value = "Deposit Rp${deposit.amount} dikonfirmasi — saldo bertambah"
        }
    }

    fun rejectDeposit(id: String) {
        viewModelScope.launch {
            val deposit = depositRepository.getDepositById(id) ?: return@launch
            depositRepository.saveDeposit(deposit.copy(status = DepositStatus.REJECTED))
            _message.value = "Deposit ditolak"
        }
    }

    fun saveSettings(settings: DashboardSettings) {
        viewModelScope.launch {
            dashboardSettingsRepository.saveSettings(
                settings.copy(updatedAt = System.currentTimeMillis())
            )
            _settings.value = settings
            _message.value = "Pengaturan dashboard disimpan"
        }
    }

    /** Ubah harga CONTOH satu layanan (admin). Bukan harga final. */
    fun updateServicePrice(serviceId: String, newPriceExample: Long) {
        viewModelScope.launch {
            val service = serviceCatalogRepository.getServiceById(serviceId) ?: return@launch
            serviceCatalogRepository.saveService(
                service.copy(pricePerUnitExample = newPriceExample.coerceAtLeast(0))
            )
            _message.value = "Harga CONTOH ${service.name} diubah menjadi Rp$newPriceExample / unit"
        }
    }

    /** Tandai order REFUNDED (dana kembali proporsional unit yang belum terverifikasi). */
    fun markOrderRefunded(orderId: String) {
        viewModelScope.launch {
            val order = botOrderRepository.getOrderById(orderId) ?: return@launch
            if (order.status == BotOrderStatus.COMPLETED) {
                _message.value = "Order COMPLETED tidak bisa di-refund"
                return@launch
            }
            botOrderRepository.saveOrder(
                order.copy(status = BotOrderStatus.REFUNDED, updatedAt = System.currentTimeMillis())
            )
            _message.value = "Order ditandai REFUNDED — kembalikan dana untuk ${order.quantity - order.completedVerified} unit yang belum terverifikasi"
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
