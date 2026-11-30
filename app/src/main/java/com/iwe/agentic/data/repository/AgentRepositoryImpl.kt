package com.iwe.agentic.data.repository

import com.iwe.agentic.domain.Agent
import com.iwe.agentic.domain.repository.AgentRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementasi dummy AgentRepository
 * TODO: Ganti dengan Room database implementation
 */
@Singleton
class AgentRepositoryImpl @Inject constructor() : AgentRepository {

    // Data dummy sementara
    private val agents = mutableListOf<Agent>()

    override suspend fun getAllAgents(): List<Agent> {
        return agents.toList()
    }

    override suspend fun getAgentById(id: Int): Agent? {
        return agents.find { it.id == id }
    }

    override suspend fun insertAgent(agent: Agent) {
        agents.add(agent)
    }

    override suspend fun deleteAgent(id: Int) {
        agents.removeAll { it.id == id }
    }

    override suspend fun updateAgent(agent: Agent) {
        val index = agents.indexOfFirst { it.id == agent.id }
        if (index != -1) {
            agents[index] = agent
        }
    }
}