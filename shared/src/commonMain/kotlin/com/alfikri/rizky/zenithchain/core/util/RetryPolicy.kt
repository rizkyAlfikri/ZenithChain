package com.alfikri.rizky.zenithchain.core.util

import kotlinx.coroutines.delay
import kotlin.math.pow

/**
 * Retry policy for network requests with exponential backoff.
 */
data class RetryPolicy(
    val maxAttempts: Int = 3,
    val initialDelayMs: Long = 1000L,
    val maxDelayMs: Long = 10000L,
    val factor: Double = 2.0
) {
    /**
     * Calculates the delay for a given attempt using exponential backoff.
     *
     * @param attempt The current attempt number (0-indexed)
     * @return Delay in milliseconds
     */
    fun getDelay(attempt: Int): Long {
        val exponentialDelay = (initialDelayMs * factor.pow(attempt.toDouble())).toLong()
        return exponentialDelay.coerceAtMost(maxDelayMs)
    }

    companion object {
        /**
         * Default retry policy for most network requests
         */
        val Default = RetryPolicy(
            maxAttempts = 3,
            initialDelayMs = 1000L,
            maxDelayMs = 10000L,
            factor = 2.0
        )

        /**
         * Aggressive retry policy for critical requests
         */
        val Aggressive = RetryPolicy(
            maxAttempts = 5,
            initialDelayMs = 500L,
            maxDelayMs = 15000L,
            factor = 2.0
        )

        /**
         * Conservative retry policy for non-critical requests
         */
        val Conservative = RetryPolicy(
            maxAttempts = 2,
            initialDelayMs = 2000L,
            maxDelayMs = 5000L,
            factor = 1.5
        )
    }
}

/**
 * Executes a block with retry logic using exponential backoff.
 *
 * @param policy The retry policy to use
 * @param block The suspending block to execute
 * @return Result of the block execution
 * @throws Exception if all retry attempts fail
 */
suspend fun <T> retryWithExponentialBackoff(
    policy: RetryPolicy = RetryPolicy.Default,
    block: suspend () -> T
): T {
    var lastException: Exception? = null

    repeat(policy.maxAttempts) { attempt ->
        try {
            return block()
        } catch (e: Exception) {
            lastException = e

            // Don't retry on certain errors
            when (NetworkError.fromException(e)) {
                is NetworkError.Unauthorized,
                is NetworkError.NotFound -> throw e
                else -> {
                    // Only delay if not the last attempt
                    if (attempt < policy.maxAttempts - 1) {
                        delay(policy.getDelay(attempt))
                    }
                }
            }
        }
    }

    throw lastException ?: Exception("Retry failed after ${policy.maxAttempts} attempts")
}
