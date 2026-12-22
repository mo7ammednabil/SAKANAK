package com.example.sakanak.domain.model

data class RoommateRequest(
    val id: String,
    val fullName: String,
    val imageUrl: String? = null
)

data class RoommateGroup(
    val id: String,
    val title: String,               // e.g. "Dokki Engineering Students"
    val priceEgp: Int,               // e.g. 2200
    val university: String,          // e.g. "Cairo University"
    val area: String,                // e.g. "Dokki"
    val description: String,         // e.g. "Two 3rd-year Civil Eng students looking for..."
    val currentMembers: Int,         // e.g. 2
    val maxMembers: Int,             // e.g. 4
    val badgeText: String? = null,    // e.g. "Quiet Study", "1 Spot Left"
    val imageUrl: String? = null,
    val memberInitials: List<String> = emptyList(),
    val extraMembersCount: Int = 0,
    val creatorId: String = "",
    val membership: String = "none",
    val pendingRequests: List<RoommateRequest> = emptyList(),
    val isFull: Boolean = false
)
