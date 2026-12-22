package com.example.sakanak.core.network

import com.example.sakanak.data.remote.dto.ApiErrorBody
import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.ZodIssue
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

sealed class AppError(open val errorMessage: String) {
    data class Validation(
        override val errorMessage: String,
        val fields: Map<String, String> = emptyMap()
    ) : AppError(errorMessage)

    data class BadRequest(override val errorMessage: String) : AppError(errorMessage)
    data class Unauthorized(override val errorMessage: String) : AppError(errorMessage)
    data class Forbidden(override val errorMessage: String) : AppError(errorMessage)
    data class NotFound(override val errorMessage: String) : AppError(errorMessage)
    data class Conflict(override val errorMessage: String) : AppError(errorMessage)
    data class RateLimited(override val errorMessage: String) : AppError(errorMessage)
    data class Server(override val errorMessage: String) : AppError(errorMessage)
    data class Unavailable(override val errorMessage: String) : AppError(errorMessage)
    data object Network : AppError("Network error. Please check your connection.")
    data class Unknown(override val errorMessage: String) : AppError(errorMessage)
}

sealed interface Outcome<out T> {
    data class Ok<T>(val value: T, val extra: String? = null) : Outcome<T>
    data class Fail(val error: AppError) : Outcome<Nothing>
}

private val errorGson = Gson()

fun parseAppError(code: Int, errorBodyString: String?, fallbackMessage: String = "Request failed"): AppError {
    val parsed = runCatching {
        if (errorBodyString.isNullOrBlank()) null
        else errorGson.fromJson(errorBodyString, ApiErrorBody::class.java)
    }.getOrNull()

    val msg = parsed?.errMessage?.takeIf { it.isNotBlank() } ?: fallbackMessage

    return when (code) {
        400 -> {
            val fields = extractZodFields(parsed)
            if (fields.isNotEmpty()) AppError.Validation(msg, fields) else AppError.BadRequest(msg)
        }
        401 -> AppError.Unauthorized(msg)
        403 -> AppError.Forbidden(msg)
        404 -> AppError.NotFound(msg)
        409 -> AppError.Conflict(msg)
        429 -> AppError.RateLimited(msg)
        503 -> AppError.Unavailable(msg)
        in 500..599 -> AppError.Server(msg)
        else -> AppError.Unknown(msg)
    }
}

private fun extractZodFields(errorBody: ApiErrorBody?): Map<String, String> {
    val cause = errorBody?.cause ?: return emptyMap()
    if (!cause.isJsonArray) return emptyMap()

    return runCatching {
        val listType = object : TypeToken<List<ZodIssue>>() {}.type
        val issues: List<ZodIssue> = errorGson.fromJson(cause, listType)
        issues.mapNotNull { issue ->
            if (issue.message.isBlank()) return@mapNotNull null
            val fieldKey = issue.path?.lastOrNull()?.let { el ->
                if (el.isJsonPrimitive) el.asString else el.toString()
            } ?: "_"
            fieldKey to issue.message
        }.toMap()
    }.getOrDefault(emptyMap())
}

/**
 * Extracts string-list `cause` returned by `PATCH /property/{id}/submit` when a listing is incomplete.
 */
fun parseMissingListingFields(errorBodyString: String?): List<String> {
    val parsed = runCatching {
        if (errorBodyString.isNullOrBlank()) null
        else errorGson.fromJson(errorBodyString, ApiErrorBody::class.java)
    }.getOrNull() ?: return emptyList()

    val cause = parsed.cause ?: return emptyList()
    if (!cause.isJsonArray) return emptyList()
    return runCatching {
        cause.asJsonArray.mapNotNull { el ->
            if (el.isJsonPrimitive && el.asJsonPrimitive.isString) el.asString else null
        }
    }.getOrDefault(emptyList())
}

fun HttpException.toAppError(): AppError =
    parseAppError(code(), response()?.errorBody()?.string(), message())

suspend fun <T : Any> safeApiCall(block: suspend () -> Response<ApiResponse<T>>): Outcome<T> = try {
    val response = block()
    if (response.isSuccessful) {
        val body = response.body()
        if (body != null && body.message && body.data != null) {
            Outcome.Ok(body.data, body.extra)
        } else {
            Outcome.Fail(AppError.Unknown(body?.extra ?: "Missing data in server response"))
        }
    } else {
        Outcome.Fail(parseAppError(response.code(), response.errorBody()?.string(), response.message()))
    }
} catch (e: HttpException) {
    Outcome.Fail(e.toAppError())
} catch (_: IOException) {
    Outcome.Fail(AppError.Network)
} catch (e: Exception) {
    Outcome.Fail(AppError.Unknown(e.localizedMessage ?: "Unexpected error"))
}

suspend fun safeApiCallUnit(block: suspend () -> Response<ApiResponse<Any>>): Outcome<Unit> = try {
    val response = block()
    if (response.isSuccessful) {
        Outcome.Ok(Unit, response.body()?.extra)
    } else {
        Outcome.Fail(parseAppError(response.code(), response.errorBody()?.string(), response.message()))
    }
} catch (e: HttpException) {
    Outcome.Fail(e.toAppError())
} catch (_: IOException) {
    Outcome.Fail(AppError.Network)
} catch (e: Exception) {
    Outcome.Fail(AppError.Unknown(e.localizedMessage ?: "Unexpected error"))
}

fun <T> Outcome<T>.toNetworkResult(code: Int? = null): NetworkResult<T> = when (this) {
    is Outcome.Ok -> NetworkResult.Success(value)
    is Outcome.Fail -> when (error) {
        is AppError.Network -> NetworkResult.Exception(IOException(error.errorMessage))
        is AppError.Validation -> NetworkResult.Error(
            code = code ?: 400,
            message = error.fields.values.firstOrNull() ?: error.errorMessage
        )
        is AppError.BadRequest -> NetworkResult.Error(code ?: 400, error.errorMessage)
        is AppError.Unauthorized -> NetworkResult.Error(code ?: 401, error.errorMessage)
        is AppError.Forbidden -> NetworkResult.Error(code ?: 403, error.errorMessage)
        is AppError.NotFound -> NetworkResult.Error(code ?: 404, error.errorMessage)
        is AppError.Conflict -> NetworkResult.Error(code ?: 409, error.errorMessage)
        is AppError.RateLimited -> NetworkResult.Error(code ?: 429, error.errorMessage)
        is AppError.Unavailable -> NetworkResult.Error(code ?: 503, error.errorMessage)
        is AppError.Server -> NetworkResult.Error(code ?: 500, error.errorMessage)
        is AppError.Unknown -> NetworkResult.Error(code, error.errorMessage)
    }
}
