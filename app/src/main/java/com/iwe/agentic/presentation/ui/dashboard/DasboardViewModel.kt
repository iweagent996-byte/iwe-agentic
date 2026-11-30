package com.iwe.agentic.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iwe.agentic.domain.Agent
import com.iwe.agentic.domain.Business
import com.iwe.agentic.domain.repository.AgentRepository
import com.iwe.agentic.domain.repository.BusinessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Dashboard ViewModel
 * Mengelola state untuk Dashboard Screen
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val agentRepository: AgentRepository,
    private val businessRepository: BusinessRepository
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
}