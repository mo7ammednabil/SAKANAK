package com.example.sakanak.core.common

import java.util.Locale
import java.time.Instant
import java.time.Duration

fun formatPrice(price: Int): String = String.format(Locale.US, "%,d", price)

fun formatRelativeTime(isoTimestamp: String): String {
    return try {
        val seconds = Duration.between(Instant.parse(isoTimestamp), Instant.now()).seconds.coerceAtLeast(0)
        when {
            seconds < 60 -> "Just now"
            seconds < 3600 -> "${seconds / 60}m ago"
            seconds < 86400 -> "${seconds / 3600}h ago"
            seconds < 604800 -> "${seconds / 86400}d ago"
            else -> isoTimestamp.substringBefore("T")
        }
    } catch (_: Exception) {
        isoTimestamp
    }
}

