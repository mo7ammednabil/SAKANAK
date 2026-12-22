package com.example.sakanak.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- Shaped Card & Details ----------

data class PropertyCardDto(
    @SerializedName("_id") val id: String,
    val title: String,
    val type: PropertyTypeDto = PropertyTypeDto.APARTMENT,
    val price: Int = 0,
    val status: PropertyStatusDto = PropertyStatusDto.ACTIVE,
    val university: String? = null,
    val area: String? = null,
    val city: String? = null,
    val distanceMinutes: Int? = null,
    val bedrooms: Int = 0,
    val bedsTotal: Int = 0,
    val bedsAvailable: Int = 0,
    val amenities: List<AmenityDto> = emptyList(),
    val cover: String? = null,
    val isVerified: Boolean = false,
    val isNew: Boolean = false,
    val isFavorite: Boolean = false,
    val approxLocation: LatLngDto? = null
)

data class BedInRoomDto(
    @SerializedName("_id") val id: String,
    val label: String,
    val price: Int,
    val isAvailable: Boolean
)

data class RoomDetailDto(
    @SerializedName("_id") val id: String,
    val name: String,
    val label: String? = null,
    val beds: List<BedInRoomDto> = emptyList()
)

data class PropertyOwnerDto(
    @SerializedName("_id") val id: String,
    val fullName: String? = null,
    val image: String? = null,
    val isVerified: Boolean = false,
    val responseRate: Int? = null,
    val phone: String? = null
)

data class PropertyDetailsDto(
    @SerializedName("_id") val id: String,
    val title: String,
    val description: String? = null,
    val type: PropertyTypeDto = PropertyTypeDto.APARTMENT,
    val price: Int = 0,
    val status: PropertyStatusDto = PropertyStatusDto.ACTIVE,
    val rejectReason: String? = null,
    val university: String? = null,
    val area: String? = null,
    val city: String? = null,
    val distanceMinutes: Int? = null,
    val genderPolicy: GenderPolicyDto = GenderPolicyDto.ANY,
    val bathrooms: Int = 1,
    val bedrooms: Int = 0,
    val bedsTotal: Int = 0,
    val bedsAvailable: Int = 0,
    val amenities: List<AmenityDto> = emptyList(),
    val houseRules: List<HouseRuleDto> = emptyList(),
    val quietHoursFrom: String? = null,
    val photos: List<String> = emptyList(),
    val isVerified: Boolean = false,
    val isFavorite: Boolean = false,
    val rooms: List<RoomDetailDto> = emptyList(),
    val address: String? = null,
    val location: LatLngDto? = null,
    val owner: PropertyOwnerDto? = null,
    val wholeProperty: WholePropertyDto? = null
)

data class WholePropertyDto(
    val canBook: Boolean = false,
    val bedsCount: Int = 0,
    val pricePerMonth: Int = 0
)

// ---------- Owner Portfolio & Dashboard ----------

data class MineSummaryDto(
    val totalListings: Int = 0,
    val bedsTotal: Int = 0,
    val bedsAvailable: Int = 0,
    val estMonthlyRevenue: Int = 0
)

data class MineCountsDto(
    val all: Int = 0,
    val active: Int = 0,
    val underReview: Int = 0,
    val draft: Int = 0,
    val rejected: Int = 0
)

data class MineDto(
    val summary: MineSummaryDto,
    val counts: MineCountsDto,
    val dataInfo: DataInfoDto,
    val data: List<PropertyCardDto> = emptyList()
)

data class DashCountDto(
    val total: Int = 0,
    val active: Int? = null
)

data class DashBedsDto(
    val total: Int = 0,
    val available: Int = 0,
    val pending: Int = 0,
    val occupied: Int = 0
)

data class ActivityDto(
    val type: String,
    val bookingId: String? = null,
    val propertyId: String? = null,
    val status: BookingStatusDto? = null,
    val message: String,
    val createdAt: String
)

data class DashboardDto(
    val properties: DashCountDto,
    val beds: DashBedsDto,
    val pendingRequests: Int = 0,
    val occupancyRate: Double = 0.0,
    val occupancyTarget: Int = 85,
    val recentActivity: List<ActivityDto> = emptyList()
)

// ---------- Raw Documents (Write Endpoints) ----------

data class PropertyRawDto(
    @SerializedName("_id") val id: String,
    val owner: String? = null,
    val folderId: String? = null,
    val title: String,
    val type: PropertyTypeDto = PropertyTypeDto.APARTMENT,
    val price: Int = 0,
    val status: PropertyStatusDto = PropertyStatusDto.DRAFT,
    val photos: List<String> = emptyList(),
    val rooms: List<RoomRawDto> = emptyList(),
    val bedrooms: Int = 0,
    val bedsTotal: Int = 0,
    val bathrooms: Int = 1,
    val amenities: List<AmenityDto> = emptyList(),
    val houseRules: List<HouseRuleDto> = emptyList(),
    val quietHoursFrom: String? = null,
    val distanceMinutes: Int? = null,
    val description: String? = null,
    val university: String? = null,
    val area: String? = null,
    val city: String? = null,
    val address: String? = null,
    val genderPolicy: GenderPolicyDto? = null,
    val rejectReason: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class RoomRawDto(
    @SerializedName("_id") val id: String,
    val name: String,
    val label: String? = null
)

data class BedRawDto(
    @SerializedName("_id") val id: String,
    val propertyId: String,
    val roomId: String,
    val label: String,
    val price: Int,
    val status: BedStatusDto = BedStatusDto.AVAILABLE,
    val tenantId: String? = null,
    val bookingId: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class AddRoomResultDto(
    val room: RoomRawDto? = null,
    val beds: List<BedRawDto> = emptyList()
)

// ---------- Admin Review Queue ----------

data class ReviewOwnerDto(
    @SerializedName("_id") val id: String,
    val fullName: String? = null,
    val email: String? = null,
    val image: String? = null,
    val verifiedAt: String? = null
)

data class ReviewQueueItemDto(
    @SerializedName("_id") val id: String,
    val owner: ReviewOwnerDto? = null,
    val title: String,
    val type: PropertyTypeDto = PropertyTypeDto.APARTMENT,
    val price: Int = 0,
    val status: PropertyStatusDto = PropertyStatusDto.UNDER_REVIEW,
    val university: String? = null,
    val area: String? = null,
    val city: String? = null,
    val address: String? = null,
    val photos: List<String> = emptyList(),
    val bedrooms: Int = 0,
    val bedsTotal: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class ReviewResultDto(
    @SerializedName("_id") val id: String,
    val status: PropertyStatusDto
)

// ---------- Requests ----------

data class CreatePropertyRequest(
    val title: String,
    val type: PropertyTypeDto,
    val price: Int
)

data class UpdatePropertyRequest(
    val title: String? = null,
    val type: PropertyTypeDto? = null,
    val price: Int? = null,
    val description: String? = null,
    val university: String? = null,
    val area: String? = null,
    val city: String? = null,
    val distanceMinutes: Int? = null,
    val address: String? = null,
    val location: LatLngDto? = null,
    val genderPolicy: GenderPolicyDto? = null,
    val bathrooms: Int? = null,
    val amenities: List<AmenityDto>? = null,
    val houseRules: List<HouseRuleDto>? = null,
    val quietHoursFrom: String? = null
)

data class BedInput(
    val price: Int,
    val label: String? = null
)

data class AddRoomRequest(
    val name: String,
    val label: String? = null,
    val beds: List<BedInput>
)

data class AddBedRequest(
    val price: Int,
    val label: String? = null
)

data class UpdateBedRequest(
    val price: Int
)

data class DeletePhotosRequest(
    val keys: List<String>
)

data class ReviewPropertyRequest(
    val decision: String, // "approve" | "reject"
    val reason: String? = null
)
