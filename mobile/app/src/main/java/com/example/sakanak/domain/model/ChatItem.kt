package com.example.sakanak.domain.model

data class ChatMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val isFromMe: Boolean
)

data class ChatItem(
    val id: String,
    val name: String,              // e.g. "Ahmed El-Sayed • Own"
    val lastMessage: String,       // e.g. "The lease agreement is ready for you to"
    val timestamp: String,         // e.g. "10:42 AM"
    val unreadCount: Int = 0,
    val isVerified: Boolean = false,
    val isOnline: Boolean = true,
    val isOwner: Boolean = false,
    val isGroup: Boolean = false,
    val avatarUrl: String? = null
)
