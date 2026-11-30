package com.iwe.agentic.automation.model

import android.graphics.Rect

/**
 * Representasi UI element yang ditemukan di layar
 */
data class UIElement(
    val text: String? = null,
    val contentDescription: String? = null,
    val resourceId: String? = null,
    val className: String? = null,
    val bounds: Rect? = null,
    val isClickable: Boolean = false,
    val isEnabled: Boolean = true,
    val isVisible: Boolean = true,
    val isEditable: Boolean = false,
    val packageName: String? = null,
    val depth: Int = 0
) {
    val centerX: Int
        get() = bounds?.centerX() ?: 0

    val centerY: Int
        get() = bounds?.centerY() ?: 0

    val displayText: String
        get() = text ?: contentDescription ?: resourceId ?: className ?: "Unknown"

    fun matchesText(query: String, ignoreCase: Boolean = true): Boolean {
        return text?.contains(query, ignoreCase) == true ||
                contentDescription?.contains(query, ignoreCase) == true
    }

    fun matchesId(id: String): Boolean {
        return resourceId?.endsWith(id) == true || resourceId == id
    }

    fun matchesClass(clazz: String): Boolean {
        return className == clazz || className?.endsWith(clazz) == true
    }
}