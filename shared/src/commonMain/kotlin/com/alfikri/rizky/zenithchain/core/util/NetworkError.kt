package com.alfikri.rizky.zenithchain.core.util

/**
 * Sealed class representing different types of network errors with user-friendly messages.
 */
sealed class NetworkError(
    val userMessage: String,
    val technicalMessage: String
) {
    /**
     * No internet connection available
     */
    object NoInternet : NetworkError(
        userMessage = "No internet connection. Using cached data.",
        technicalMessage = "Network unavailable"
    )

    /**
     * Request timeout
     */
    object Timeout : NetworkError(
        userMessage = "Request timed out. Please try again.",
        technicalMessage = "Request timeout"
    )

    /**
     * Server error (5xx)
     */
    object ServerError : NetworkError(
        userMessage = "Server is temporarily unavailable. Using cached data.",
        technicalMessage = "Server error (5xx)"
    )

    /**
     * Rate limit exceeded
     */
    object RateLimitExceeded : NetworkError(
        userMessage = "Too many requests. Please wait a moment and try again.",
        technicalMessage = "Rate limit exceeded (429)"
    )

    /**
     * Unauthorized (401)
     */
    object Unauthorized : NetworkError(
        userMessage = "Authentication failed. Please check your API key.",
        technicalMessage = "Unauthorized (401)"
    )

    /**
     * Resource not found (404)
     */
    object NotFound : NetworkError(
        userMessage = "Requested data not found.",
        technicalMessage = "Not found (404)"
    )

    /**
     * Data parsing error
     */
    object ParseError : NetworkError(
        userMessage = "Unable to process server response. Using cached data.",
        technicalMessage = "JSON parsing error"
    )

    /**
     * Generic/Unknown error
     */
    data class Unknown(val message: String) : NetworkError(
        userMessage = "Something went wrong. Using cached data if available.",
        technicalMessage = message
    )

    companion object {
        /**
         * Maps an exception to a NetworkError type
         */
        fun fromException(exception: Throwable): NetworkError {
            return when {
                exception.message?.contains("timeout", ignoreCase = true) == true -> Timeout
                exception.message?.contains("network", ignoreCase = true) == true -> NoInternet
                exception.message?.contains("parse", ignoreCase = true) == true -> ParseError
                exception.message?.contains("429") == true -> RateLimitExceeded
                exception.message?.contains("401") == true -> Unauthorized
                exception.message?.contains("404") == true -> NotFound
                exception.message?.contains("5") == true -> ServerError
                else -> Unknown(exception.message ?: "Unknown error")
            }
        }

        /**
         * Maps HTTP status code to NetworkError
         */
        fun fromHttpCode(code: Int, message: String = ""): NetworkError {
            return when (code) {
                401 -> Unauthorized
                404 -> NotFound
                429 -> RateLimitExceeded
                in 500..599 -> ServerError
                else -> Unknown(message.ifEmpty { "HTTP $code" })
            }
        }
    }
}
