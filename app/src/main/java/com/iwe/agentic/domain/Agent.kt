package com.iwe.agentic.domain

data class Agent(
    val id: Int = 0,
    val name: String = "",
    val platform: String = "",
    val isActive: Boolean = true
)