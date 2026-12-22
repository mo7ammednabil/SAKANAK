package com.example.sakanak.data.remote.dto

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * Standard SAKANAK backend success envelope.
 * Note: `message` is a Boolean (`true`), NOT a text message.
 */
data class ApiResponse<T>(
    val message: Boolean,
    val status: Int,
    val data: T? = null,
    val extra: String? = null
)

/**
 * Standard SAKANAK backend error envelope.
 */
data class ApiErrorBody(
    val message: Boolean = false,
    val status: Int = 0,
    @SerializedName("err_message") val errMessage: String? = null,
    val cause: JsonElement? = null
)

data class ZodIssue(
    val code: String? = null,
    val path: List<JsonElement>? = null,
    val message: String = ""
)

/**
 * Non-envelope response returned by `GET /`.
 */
data class RootWelcomeResponse(
    val message: String
)

data class DataInfoDto(
    val count: Int,
    val totalPages: Int,
    val page: Int,
    val limit: Int
)

data class PagedDto<T>(
    val dataInfo: DataInfoDto,
    val data: List<T> = emptyList()
)

data class LatLngDto(
    val lat: Double,
    val lng: Double
)

data class IdDto(
    @SerializedName("_id") val id: String
)
