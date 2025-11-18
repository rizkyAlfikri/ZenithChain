package com.alfikri.rizky.zenithchain.core.util

import kotlinx.datetime.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

/**
 * Represents the freshness of cached data
 */
sealed class DataFreshness {
    /**
     * Data is fresh and up-to-date
     */
    data class Fresh(val lastUpdated: Long) : DataFreshness()

    /**
     * Data is stale but still usable
     */
    data class Stale(val lastUpdated: Long, val age: Duration) : DataFreshness()

    /**
     * Data is very old and should be refreshed
     */
    data class Expired(val lastUpdated: Long, val age: Duration) : DataFreshness()

    /**
     * No cached data available
     */
    object None : DataFreshness()

    companion object {
        private val FRESH_THRESHOLD = 1.hours
        private val STALE_THRESHOLD = 24.hours

        /**
         * Determines freshness based on last update timestamp
         *
         * @param lastUpdatedMs Timestamp in milliseconds
         * @return DataFreshness status
         */
        fun fromTimestamp(lastUpdatedMs: Long): DataFreshness {
            if (lastUpdatedMs <= 0) {
                return None
            }

            val currentTime = Clock.System.now().toEpochMilliseconds()
            val age = (currentTime - lastUpdatedMs).milliseconds

            return when {
                age < FRESH_THRESHOLD -> Fresh(lastUpdatedMs)
                age < STALE_THRESHOLD -> Stale(lastUpdatedMs, age)
                else -> Expired(lastUpdatedMs, age)
            }
        }

        /**
         * Get human-readable freshness message
         */
        fun getDisplayMessage(freshness: DataFreshness): String {
            return when (freshness) {
                is Fresh -> "Updated just now"
                is Stale -> {
                    val hours = freshness.age.inWholeHours
                    if (hours < 1) {
                        val minutes = freshness.age.inWholeMinutes
                        "Updated $minutes ${if (minutes == 1L) "minute" else "minutes"} ago"
                    } else {
                        "Updated $hours ${if (hours == 1L) "hour" else "hours"} ago"
                    }
                }
                is Expired -> {
                    val hours = freshness.age.inWholeHours
                    when {
                        hours < 24 -> "Updated $hours hours ago"
                        hours < 48 -> "Updated yesterday"
                        else -> "Updated ${hours / 24} days ago"
                    }
                }
                is None -> "No data available"
            }
        }
    }
}
