package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity agen (Agent Posting, Agent CS, Agent Riset — Blueprint
 * Kelebihan 7).
 *
 * [allowedTools] dan [systemPrompt] ditambahkan di Tahap 1 sesuai
 * blueprint: setiap agen menyatakan tool yang boleh dipakainya
 * (misalnya "ui_instagram,ui_tiktok" — dipisah koma) dan prompt
 * sistem yang menentukan perannya. Agent CS misalnya tidak boleh
 * memegang tool posting.
 */
@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val type: String,
    val status: String,
    val currentTaskId: String? = null,
    val totalTasksCompleted: Int = 0,
    val totalTasksFailed: Int = 0,
    val allowedTools: String = "",
    val systemPrompt: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
