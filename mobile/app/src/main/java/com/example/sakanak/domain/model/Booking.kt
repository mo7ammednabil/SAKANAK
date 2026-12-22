package com.example.sakanak.domain.model

enum class BookingStatus {
    APPROVED,
    PENDING,
    REJECTED
}

data class Booking(
    val id: String,                  // e.g. "SK-8492"
    val propertyId: String,
    val propertyTitle: String,        // e.g. "Al-Jubeiha Residence"
    val roomTypeDescription: String,  // e.g. "Single Bed · Shared 2BR"
    val status: BookingStatus,
    val moveInDate: String,          // e.g. "Sep 15, 2025"
    val durationMonths: Int,         // e.g. 9
    val imageUrl: String? = null,
    val ownerPhone: String? = null,
    val canCallOrChat: Boolean = false,
    val bedId: String? = null,
    val roomId: String? = null,
    val chatId: String? = null,
    val isWholeProperty: Boolean = false,
    val bedsCount: Int? = null
)
