package com.iwe.agentic.presentation.ui.botarmy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iwe.agentic.automation.core.KillSwitch
import com.iwe.agentic.automation.scheduler.BotScheduler
import com.iwe.agentic.data.local.db.dao.ActionLogDao
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.usecase.ManageBotAccountUseCase
import com.iwe.agentic.domain.usecase.RecordWarningUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/** Satu baris log aksi untuk layar detail akun. */
data class AccountLogItem(
    val text: String,
    val result: String,
    val time: String
)

/**
 * ViewModel layar Pasukan Bot #22 (Tahap 2-3).
 * Akun, fase, kesehatan, kill switch, dan laporan sesi.
 */
@HiltViewModel
class BotArmyViewModel @Inject constructor(
    private val manageBotAccountUseCase: ManageBotAccountUseCase,
    private val killSwitch: KillSwitch,
    private val botScheduler: BotScheduler,
    private val recordWarningUseCase: RecordWarningUseCase,
    private val actionLogDao: ActionLogDao
) : ViewModel() {

    val accounts: StateFlow<List<BotAccount>> =
        manageBotAccountUseCase.getAllAccounts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val killSwitchStopped: StateFlow<Boolean> = killSwitch.stopped

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _selectedAccount = MutableStateFlow<BotAccount?>(null)
    val selectedAccount: StateFlow<BotAccount?> = _selectedAccount.asStateFlow()

    private val _accountLogs = MutableStateFlow<List<AccountLogItem>>(emptyList())
    val accountLogs: StateFlow<List<AccountLogItem>> = _accountLogs.asStateFlow()

    private var logsJob: Job? = null

    fun addAccount(username: String) {
        viewModelScope.launch {
            try {
                val account = manageBotAccountUseCase.addAccount(username)
                _message.value = "Akun @${account.username} ditambahkan (fase Persiapan — lengkapi profil manual dulu)"
            } catch (e: Exception) {
                _message.value = "Gagal tambah akun: ${e.message}"
            }
        }
    }

    fun deleteAccount(id: String) {
        viewModelScope.launch {
            manageBotAccountUseCase.deleteAccount(id)
            if (_selectedAccount.value?.id == id) _selectedAccount.value = null
            _message.value = "Akun dihapus dari pasukan"
        }
    }

    fun pauseAccount(id: String) {
        viewModelScope.launch {
            manageBotAccountUseCase.pauseAccount(id)
            _message.value = "Akun dijeda (ISTIRAHAT) — scheduler tidak akan memakainya"
        }
    }

    fun resumeAccount(id: String) {
        viewModelScope.launch {
            val account = manageBotAccountUseCase.resumeAccount(id)
            _message.value = if (account?.health?.name == "WARNING") {
                "Akun masih cooldown peringatan — belum bisa dilanjutkan"
            } else {
                "Akun dilanjutkan (SEHAT)"
            }
        }
    }

    fun promoteEligible() {
        viewModelScope.launch {
            val count = manageBotAccountUseCase.promoteEligibleAccounts()
            _message.value = if (count > 0) "$count akun naik fase" else "Tidak ada akun yang berhak naik fase"
        }
    }

    fun stopAll() {
        killSwitch.stopAll("Ditekan manual oleh iwe di layar Pasukan Bot")
        _message.value = "STOP SEMUA aktif — semua rencana berhenti. Tekan Lanjutkan bila sudah siap."
    }

    fun resumeAll() {
        killSwitch.resume()
        _message.value = "Kill switch dimatikan — pasukan bisa bekerja lagi"
    }

    fun selectAccount(account: BotAccount) {
        _selectedAccount.value = account
        logsJob?.cancel()
        logsJob = viewModelScope.launch {
            actionLogDao.getLogsByAccount(account.id, 50).collect { logs ->
                val format = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                _accountLogs.value = logs.map { log ->
                    AccountLogItem(
                        text = "${log.action} ${log.target} — ${log.result}" +
                            (log.reason?.let { " ($it)" } ?: ""),
                        result = log.result,
                        time = format.format(Date(log.createdAt))
                    )
                }
            }
        }
    }

    fun recordWarning(id: String, message: String) {
        viewModelScope.launch {
            val warned = recordWarningUseCase.record(id, message)
            _message.value = if (warned != null) {
                "Peringatan dicatat: @${warned.username} cooldown 24 jam, turun ke fase ${warned.phase}"
            } else {
                "Akun tidak ditemukan"
            }
        }
    }

    /** Jalankan satu sesi untuk satu order (dipakai dari layar dashboard). */
    fun runOrder(orderId: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val report = botScheduler.runOrder(orderId)
                _message.value = report.message
                    ?: "Sesi selesai: terverifikasi ${report.verified}, gagal ${report.failed}, " +
                        "UNVERIFIED ${report.unverified}"
            } catch (e: Exception) {
                _message.value = "Sesi gagal: ${e.message}"
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
