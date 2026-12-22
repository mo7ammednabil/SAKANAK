package com.example.sakanak.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- Assistant (Student) ----------

data class AssistantSearchRequest(
    val query: String,
    val type: AssistantTypeDto? = null,
    val university: String? = null,
    val maxPrice: Int? = null,
    val genderPolicy: GenderPolicyDto? = null,
    val availableOnly: Boolean? = null,
    val limit: Int? = null // 1..10 (server default 5)
)

data class AssistantBedDto(
    @SerializedName("_id") val id: String,
    val label: String,
    val price: Int,
    val roomName: String? = null
)

data class AssistantFaqDto(
    @SerializedName("_id") val id: String,
    val question: String,
    val answer: String
)

data class AssistantResultDto(
    val type: AssistantTypeDto,
    val property: PropertyCardDto? = null,
    val bed: AssistantBedDto? = null,
    val faq: AssistantFaqDto? = null
)

data class AssistantSearchDto(
    val query: String,
    val language: BackendLanguage = BackendLanguage.EN,
    val message: String,
    val total: Int = 0,
    val results: List<AssistantResultDto> = emptyList()
)

// ---------- Assistant (Admin) ----------

data class SyncFailureDto(
    @SerializedName("document_type") val documentType: String? = null,
    @SerializedName("document_id") val documentId: String? = null,
    val error: String? = null
)

data class AssistantSyncResultDto(
    val apartments: Int = 0,
    val beds: Int = 0,
    val faqs: Int = 0,
    val total: Int = 0,
    val uploaded: Int = 0,
    val failed: List<SyncFailureDto> = emptyList()
)

data class AssistantHealthDto(
    val ai: String // "healthy" | "unreachable"
)

data class FaqDto(
    @SerializedName("_id") val id: String,
    val question: String,
    val answer: String,
    val language: BackendLanguage = BackendLanguage.AR,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class CreateFaqRequest(
    val question: String,
    val answer: String,
    val language: BackendLanguage? = null,
    val isActive: Boolean? = null
)

data class UpdateFaqRequest(
    val question: String? = null,
    val answer: String? = null,
    val language: BackendLanguage? = null,
    val isActive: Boolean? = null
)

// ---------- Community (Roommate Groups) ----------

data class PersonDto(
    @SerializedName("_id") val id: String,
    val fullName: String,
    val image: String? = null
)

data class GroupDto(
    @SerializedName("_id") val id: String,
    val name: String,
    val university: String,
    val area: String,
    val description: String = "",
    val rentPerPerson: Int,
    val maxMembers: Int,
    val creatorId: String,
    val members: List<PersonDto> = emptyList(),
    val isFull: Boolean = false,
    val membership: MembershipDto = MembershipDto.NONE,
    val requests: List<PersonDto>? = null, // only present for the creator
    val createdAt: String
)

data class CreateGroupRequest(
    val name: String,
    val university: String,
    val area: String,
    val description: String? = null,
    val rentPerPerson: Int,
    val maxMembers: Int
)
