package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.Agent

/**
 * Repository interface untuk Agent
 */
interface AgentRepository {
    suspend fun getAllAgents(): List<Agent>
    suspend fun getAgentById(id: Int): Agent?
    suspend fun insertAgent(agent: Agent)
    suspend fun deleteAgent(id: Int)
    suspend fun updateAgent(agent: Agent)
}