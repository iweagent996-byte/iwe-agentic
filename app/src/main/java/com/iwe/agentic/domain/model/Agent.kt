package com.iwe.agentic.domain.model

data class Agent(
    val id: String,
    val name: String,
    val type: AgentType,
    val status: AgentStatus = AgentStatus.IDLE,
    val currentTask: AgentTask? = null,
    val totalTasksCompleted: Int = 0,
    val totalTasksFailed: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class AgentType {
    POSTING,      // Naryo/Cimlay
    CUSTOMER_SERVICE, // Laqley
    CONTENT_GENERATION,
    CUSTOM
}

enum class AgentStatus {
    IDLE,
    WORKING,
    PAUSED,
    ERROR,
    OFFLINE
}