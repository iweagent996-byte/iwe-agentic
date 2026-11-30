package com.iwe.agentic.automation.model

/**
 * Sealed class untuk hasil automation (Success, Error, Timeout)
 */
sealed class AutomationResult<out T> {

    data class Success<T>(val data: T, val message: String? = null) : AutomationResult<T>()
    data class Error(val message: String, val exception: Exception? = null) : AutomationResult<Nothing>()
    data class Timeout(val message: String) : AutomationResult<Nothing>()

    // Helper properties
    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isTimeout: Boolean get() = this is Timeout

    // Helper methods
    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    fun errorMessageOrNull(): String? = when (this) {
        is Error -> message
        is Timeout -> message
        else -> null
    }

    // ✅ COMPANION OBJECT: Ini yang membuat AutomationResult.success/error/timeout bisa dipanggil
    companion object {
        fun <T> success(data: T, message: String? = null): AutomationResult<T> = Success(data, message)

        fun error(message: String, exception: Exception? = null): AutomationResult<Nothing> = Error(message, exception)

        fun timeout(message: String): AutomationResult<Nothing> = Timeout(message)
    }
}