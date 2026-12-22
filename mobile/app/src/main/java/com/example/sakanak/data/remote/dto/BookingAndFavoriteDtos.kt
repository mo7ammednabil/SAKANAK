package com.example.sakanak.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- Favorite ----------

data class FavoriteStateDto(
    val propertyId: String,
    val isFavorite: Boolean
)

// ---------- Booking ----------

data class CreateBookingRequest(
    val bedId: String,
    val moveInDate: String,
    val durationMonths: Int // 3 | 6 | 9 | 12
)

data class CreateWholePropertyBookingRequest(
    val propertyId: String,
    val moveInDate: String,
    val durationMonths: Int // 3 | 6 | 9 | 12
)

data class RejectBookingRequest(
    val reason: String? = null
)

data class BookingRawDto(
    @SerializedName("_id") val id: String,
    val code: String,
    val studentId: String,
    val ownerId: String,
    val propertyId: String,
    val bedId: String? = null,
    val bedIds: List<String>? = null,
    val isWholeProperty: Boolean = false,
    val bedsCount: Int? = null,
    val moveInDate: String,
    val durationMonths: Int,
    val pricePerMonth: Int,
    val status: BookingStatusDto = BookingStatusDto.PENDING,
    val rejectReason: String? = null,
    val approvedAt: String? = null,
    val movedInAt: String? = null,
    val movedOutAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class BookingPropertyDto(
    @SerializedName("_id") val id: String,
    val title: String,
    val type: PropertyTypeDto? = null,
    val cover: String? = null,
    val area: String? = null,
    val city: String? = null
)

data class BookingBedDto(
    @SerializedName("_id") val id: String,
    val label: String,
    val roomName: String? = null
)

data class BookingOwnerDto(
    @SerializedName("_id") val id: String,
    val fullName: String,
    val image: String? = null,
    val phone: String? = null
)

data class MyBookingDto(
    @SerializedName("_id") val id: String,
    val code: String,
    val status: BookingStatusDto = BookingStatusDto.PENDING,
    val moveInDate: String,
    val durationMonths: Int,
    val pricePerMonth: Int,
    val isWholeProperty: Boolean = false,
    val bedsCount: Int? = null,
    val rejectReason: String? = null,
    val createdAt: String,
    val property: BookingPropertyDto? = null,
    val bed: BookingBedDto? = null,
    val owner: BookingOwnerDto? = null
)

data class BookingCountsDto(
    val all: Int = 0,
    val pending: Int = 0,
    val approved: Int = 0,
    val rejected: Int = 0,
    val cancelled: Int? = null // absent for owner
)

data class MyBookingsDto(
    val counts: BookingCountsDto,
    val dataInfo: DataInfoDto,
    val data: List<MyBookingDto> = emptyList()
)

data class RequestStudentDto(
    @SerializedName("_id") val id: String,
    val fullName: String,
    val image: String? = null,
    val university: String? = null,
    val faculty: String? = null,
    val isVerified: Boolean = false
)

data class OwnerRequestDto(
    @SerializedName("_id") val id: String,
    val code: String,
    val status: BookingStatusDto = BookingStatusDto.PENDING,
    val moveInDate: String,
    val durationMonths: Int,
    val pricePerMonth: Int,
    val isWholeProperty: Boolean = false,
    val bedsCount: Int? = null,
    val rejectReason: String? = null,
    val createdAt: String,
    val student: RequestStudentDto? = null,
    val property: BookingPropertyDto? = null,
    val bed: BookingBedDto? = null
)

data class OwnerRequestsDto(
    val counts: BookingCountsDto,
    val dataInfo: DataInfoDto,
    val data: List<OwnerRequestDto> = emptyList()
)

data class BookingStateDto(
    @SerializedName("_id") val id: String,
    val status: BookingStatusDto
)
