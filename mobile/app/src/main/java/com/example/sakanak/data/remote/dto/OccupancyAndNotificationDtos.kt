package com.example.sakanak.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- Occupancy ----------

data class OccPropertyDto(
    @SerializedName("_id") val id: String,
    val title: String,
    val address: String? = null,
    val status: PropertyStatusDto = PropertyStatusDto.ACTIVE
)

data class OccSummaryDto(
    val total: Int = 0,
    val occupied: Int = 0,
    val pending: Int = 0,
    val available: Int = 0,
    val occupancyRate: Double = 0.0
)

data class TenantDto(
    @SerializedName("_id") val id: String,
    val fullName: String,
    val image: String? = null
)

data class OccBookingDto(
    @SerializedName("_id") val id: String,
    val code: String,
    val moveInDate: String,
    val durationMonths: Int
)

data class OccBedDto(
    @SerializedName("_id") val id: String,
    val label: String,
    val price: Int,
    val status: BedStatusDto = BedStatusDto.AVAILABLE,
    val tenant: TenantDto? = null,
    val booking: OccBookingDto? = null
)

data class OccRoomSummaryDto(
    val total: Int = 0,
    val occupied: Int = 0
)

data class OccRoomDto(
    @SerializedName("_id") val id: String,
    val name: String,
    val label: String? = null,
    val summary: OccRoomSummaryDto,
    val beds: List<OccBedDto> = emptyList()
)

data class OccupancyDto(
    val property: OccPropertyDto,
    val summary: OccSummaryDto,
    val rooms: List<OccRoomDto> = emptyList()
)

// ---------- Notification ----------

data class NotificationDto(
    @SerializedName("_id") val id: String,
    val userId: String? = null,
    val type: NotificationTypeDto = NotificationTypeDto.SYSTEM,
    val title: String,
    val body: String,
    val data: Map<String, String>? = null,
    val isRead: Boolean = false,
    val createdAt: String
)

data class NotificationPageDto(
    val dataInfo: DataInfoDto,
    val unreadCount: Int = 0,
    val data: List<NotificationDto> = emptyList()
)

data class UnreadCountDto(
    val unreadCount: Int = 0
)

data class UpdatedCountDto(
    val updated: Int = 0
)
