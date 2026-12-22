package com.example.sakanak.data.remote.dto

import com.google.gson.annotations.SerializedName

enum class BackendRole(val wire: String) {
    @SerializedName("student") STUDENT("student"),
    @SerializedName("owner") OWNER("owner"),
    @SerializedName("admin") ADMIN("admin")
}

enum class BackendGender(val wire: String) {
    @SerializedName("male") MALE("male"),
    @SerializedName("female") FEMALE("female")
}

enum class BackendLanguage(val wire: String) {
    @SerializedName("en") EN("en"),
    @SerializedName("ar") AR("ar")
}

enum class PropertyTypeDto(val wire: String) {
    @SerializedName("apartment") APARTMENT("apartment"),
    @SerializedName("sharedRoom") SHARED_ROOM("sharedRoom")
}

enum class PropertyStatusDto(val wire: String) {
    @SerializedName("draft") DRAFT("draft"),
    @SerializedName("underReview") UNDER_REVIEW("underReview"),
    @SerializedName("active") ACTIVE("active"),
    @SerializedName("rejected") REJECTED("rejected"),
    @SerializedName("archived") ARCHIVED("archived")
}

enum class GenderPolicyDto(val wire: String) {
    @SerializedName("male") MALE("male"),
    @SerializedName("female") FEMALE("female"),
    @SerializedName("any") ANY("any")
}

enum class AmenityDto(val wire: String) {
    @SerializedName("wifi") WIFI("wifi"),
    @SerializedName("ac") AC("ac"),
    @SerializedName("washingMachine") WASHING_MACHINE("washingMachine"),
    @SerializedName("desk") DESK("desk"),
    @SerializedName("kitchen") KITCHEN("kitchen"),
    @SerializedName("heater") HEATER("heater")
}

enum class HouseRuleDto(val wire: String) {
    @SerializedName("noSmoking") NO_SMOKING("noSmoking"),
    @SerializedName("quietHours") QUIET_HOURS("quietHours"),
    @SerializedName("universityId") UNIVERSITY_ID("universityId"),
    @SerializedName("noPets") NO_PETS("noPets")
}

enum class BedStatusDto(val wire: String) {
    @SerializedName("available") AVAILABLE("available"),
    @SerializedName("pending") PENDING("pending"),
    @SerializedName("occupied") OCCUPIED("occupied")
}

enum class BookingStatusDto(val wire: String) {
    @SerializedName("pending") PENDING("pending"),
    @SerializedName("approved") APPROVED("approved"),
    @SerializedName("rejected") REJECTED("rejected"),
    @SerializedName("cancelled") CANCELLED("cancelled"),
    @SerializedName("movedIn") MOVED_IN("movedIn"),
    @SerializedName("movedOut") MOVED_OUT("movedOut")
}

enum class NotificationTypeDto(val wire: String) {
    @SerializedName("booking") BOOKING("booking"),
    @SerializedName("roommate") ROOMMATE("roommate"),
    @SerializedName("message") MESSAGE("message"),
    @SerializedName("property") PROPERTY("property"),
    @SerializedName("system") SYSTEM("system")
}

enum class MembershipDto(val wire: String) {
    @SerializedName("creator") CREATOR("creator"),
    @SerializedName("member") MEMBER("member"),
    @SerializedName("requested") REQUESTED("requested"),
    @SerializedName("full") FULL("full"),
    @SerializedName("none") NONE("none")
}

enum class AssistantTypeDto(val wire: String) {
    @SerializedName("apartment") APARTMENT("apartment"),
    @SerializedName("bed") BED("bed"),
    @SerializedName("faq") FAQ("faq")
}

// Query parameter wire values
enum class PropertySortWire(val wire: String) {
    RECOMMENDED("recommended"),
    PRICE_ASC("priceAsc"),
    PRICE_DESC("priceDesc"),
    NEWEST("newest")
}

enum class BookingFilterWire(val wire: String) {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    CANCELLED("cancelled")
}

enum class NotificationFilterWire(val wire: String) {
    ALL("all"),
    UNREAD("unread"),
    BOOKING("booking"),
    ROOMMATE("roommate")
}

object LogoutAction {
    const val ALL_DEVICES = 0
    const val THIS_SESSION = 1
}
