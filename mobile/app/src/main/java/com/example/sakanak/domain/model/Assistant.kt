package com.example.sakanak.domain.model

enum class AssistantResultType {
    APARTMENT,
    BED,
    FAQ
}

data class AssistantSearchInput(
    val query: String,
    val type: AssistantResultType? = null,
    val university: String? = null,
    val maxPrice: Int? = null,
    val genderPolicy: String? = null,
    val availableOnly: Boolean? = null,
    val limit: Int? = null
)

data class AssistantBed(
    val id: String,
    val label: String,
    val price: Int,
    val roomName: String? = null
)

data class AssistantFaq(
    val id: String,
    val question: String,
    val answer: String
)

data class AssistantResult(
    val type: AssistantResultType,
    val property: Property? = null,
    val bed: AssistantBed? = null,
    val faq: AssistantFaq? = null
)

data class AssistantSearchResponse(
    val query: String,
    val language: String,
    val message: String,
    val total: Int,
    val results: List<AssistantResult>
)

data class AssistantTurn(
    val id: Long,
    val query: String,
    val loading: Boolean,
    val response: AssistantSearchResponse? = null,
    val error: String? = null
)
