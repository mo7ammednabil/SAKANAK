package com.example.sakanak.domain.model

enum class NotificationGroupHeader {
    TODAY,
    EARLIER
}

data class NotificationItem(
    val id: String,
    val title: String,            // e.g. "Booking Request Approved"
    val description: String,      // e.g. "Great news! Your request for Nile View Studio is approved..."
    val timestamp: String,        // e.g. "2m ago"
    val isRead: Boolean = false,
    val groupHeader: NotificationGroupHeader = NotificationGroupHeader.TODAY,
    val iconType: String = "booking_approved", // "booking_approved", "group_invite", "price_drop", "message", "verified"
    val actionText: String? = null, // e.g. "Contact Unlocked", "View Invite"
    val type: String = "system",
    val data: Map<String, String> = emptyMap(),
    val createdAt: String = timestamp
)
