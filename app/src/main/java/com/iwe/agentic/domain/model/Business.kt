package com.iwe.agentic.domain.model

data class Business(
    val id: String,
    val name: String,
    val description: String,
    val businessType: String,
    val waContact: String,
    val waGroupName: String? = null,
    val daysPlan: Int = 30,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)