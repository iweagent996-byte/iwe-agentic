package com.iwe.agentic.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iwe.agentic.automation.accessibility.ServiceManager
import com.iwe.agentic.automation.core.ScreenReader
import com.iwe.agentic.domain.Agent
import com.iwe.agentic.domain.Business
import com.iwe.agentic.domain.repository.AgentRepository
import com.iwe.agentic.domain.repository.BusinessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

/**
 * Dashboard ViewModel
 * Mengelola state untuk Dashboard Screen
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val agentRepository: AgentRepository,
    private val businessRepository: BusinessRepository,
    private val screenReader: ScreenReader,
    private val serviceManager: ServiceManager
) : ViewModel() {

    // State untuk agents
    private val _agents = MutableStateFlow<List<Agent>>(emptyList())
    val agents: StateFlow<List<Agent>> = _agents.asStateFlow()

    // State untuk businesses
    private val _businesses = MutableStateFlow<List<Business>>(emptyList())
    val businesses: StateFlow<List<Business>> = _businesses.asStateFlow()

    // State untuk loading
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // State untuk error
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // ============ DEBUG SEMENTARA (Tahap 1) — HAPUS SEBELUM RILIS ============
    // Hasil dump tree layar (ScreenReader.dumpTree) untuk validasi selector
    // Instagram. Hanya dipakai Itik saat testing; tidak untuk pengguna akhir.
    private val _dumpResult = MutableStateFlow<String?>(null)
    val dumpResult: StateFlow<String?> = _dumpResult.asStateFlow()

    private val _isDumping = MutableStateFlow(false)
    val isDumping: StateFlow<Boolean> = _isDumping.asStateFlow()

    private val _dumpStatus = MutableStateFlow<String?>(null)
    val dumpStatus: StateFlow<String?> = _dumpStatus.asStateFlow()

    init {
        loadData()
    }

    /**
     * Load semua data dari repository
     */
    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                // Load agents
                val agentsList = agentRepository.getAllAgents()
                _agents.value = agentsList

                // Load businesses
                val businessesList = businessRepository.getAllBusinesses()
                _businesses.value = businessesList

            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Tambah agent baru
     */
    fun addAgent(agent: Agent) {
        viewModelScope.launch {
            try {
                agentRepository.insertAgent(agent)
                loadData() // Refresh data
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to add agent"
            }
        }
    }

    /**
     * Hapus agent
     */
    fun deleteAgent(id: Int) {
        viewModelScope.launch {
            try {
                agentRepository.deleteAgent(id)
                loadData() // Refresh data
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete agent"
            }
        }
    }

    /**
     * Tambah business baru
     */
    fun addBusiness(business: Business) {
        viewModelScope.launch {
            try {
                businessRepository.insertBusiness(business)
                loadData() // Refresh data
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to add business"
            }
        }
    }

    /**
     * Hapus business
     */
    fun deleteBusiness(id: Int) {
        viewModelScope.launch {
            try {
                businessRepository.deleteBusiness(id)
                loadData() // Refresh data
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete business"
            }
        }
    }

    // ============ DEBUG SEMENTARA (Tahap 1) — HAPUS SEBELUM RILIS ============

    /**
     * Dump tree layar yang sedang aktif untuk validasi selector Instagram.
     *
     * Kenapa tidak langsung dump saat tombol ditekan: dumpTree membaca
     * rootInActiveWindow dari AccessibilityService, yaitu jendela yang
     * SEDANG di depan. Kalau dump langsung ditekan dari aplikasi ini,
     * hasilnya adalah tree IWE Agentic sendiri, bukan Instagram.
     *
     * Karena itu fungsi ini TIDAK memakai jeda tetap (dulu 5 detik — selama
     * jeda itu Instagram sempat pindah layar / kembali ke Beranda, jadi dump
     * menangkap layar yang salah). Sebagai gantinya, fungsi ini polling:
     * setiap 500 ms dicek apakah Instagram sudah di depan lewat
     * ScreenReader.isScreenVisible(..., "com.instagram.android"), maksimal
     * 15 detik (30 kali). Begitu Instagram terdeteksi di depan, dump
     * dijalankan LANGSUNG saat itu juga, tanpa jeda tambahan. Kalau dalam
     * 15 detik Instagram tidak dibuka, dump dibatalkan.
     *
     * Hanya membaca layar — tidak menekan tombol apa pun dan tidak mengubah
     * data. Kalau AccessibilityService belum aktif, hasilnya adalah pesan
     * "Service not available".
     */
    fun dumpScreenTree() {
        if (_isDumping.value) return
        viewModelScope.launch {
            _isDumping.value = true
            _dumpStatus.value =
                "Buka Instagram sekarang — dump akan jalan begitu Instagram di depan…"
            try {
                var instagramVisible = false
                for (_attempt in 1..30) {
                    val visible = withContext(Dispatchers.Default) {
                        screenReader.isScreenVisible(
                            { serviceManager.getService() },
                            "com.instagram.android"
                        )
                    }
                    if (visible) {
                        instagramVisible = true
                        break
                    }
                    delay(500L)
                }
                if (!instagramVisible) {
                    _dumpResult.value = null
                    _dumpStatus.value = "Instagram tidak dibuka dalam 15 detik"
                    return@launch
                }
                val result = withContext(Dispatchers.Default) {
                    screenReader.dumpTree({ serviceManager.getService() })
                }
                Timber.d("DEBUG Dump Screen Tree:\n$result")
                _dumpResult.value = result
                _dumpStatus.value = if (result.startsWith("===")) {
                    "Dump selesai. Salin hasilnya dan kirim ke chat."
                } else {
                    "Dump gagal: $result"
                }
            } catch (e: Exception) {
                Timber.e(e, "DEBUG Dump Screen Tree gagal")
                _dumpResult.value = null
                _dumpStatus.value = "Dump gagal: ${e.message}"
            } finally {
                _isDumping.value = false
            }
        }
    }

    /**
     * Hapus hasil dump dari layar.
     */
    fun clearDumpResult() {
        _dumpResult.value = null
        _dumpStatus.value = null
    }
}