package com.example.sakanak.core.network

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.TokenPairDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.http.Header
import retrofit2.http.POST
import java.io.IOException

/**
 * Built on a BARE OkHttpClient (no AuthInterceptor, no TokenAuthenticator)
 * to prevent infinite refresh loops.
 */
interface RefreshApi {
    @POST("user/rotate-token")
    suspend fun rotateToken(
        @Header("Authorization") bearerRefreshToken: String
    ): retrofit2.Response<ApiResponse<TokenPairDto>>
}

class TokenAuthenticator(
    private val accessTokenProvider: () -> String?,
    private val refreshTokenProvider: () -> String?,
    private val saveTokens: suspend (accessToken: String, refreshToken: String) -> Unit,
    private val clearTokens: suspend () -> Unit,
    private val refreshApi: RefreshApi,
    private val onSessionExpired: () -> Unit = { SessionManager.emitSessionExpired() }
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val authHeader = response.request.header("Authorization") ?: return null
        val usedToken = authHeader.removePrefix("Bearer ").removePrefix("bearer ").trim()
        if (usedToken.isEmpty()) return null

        // Already retried once -> give up to prevent loops.
        if (response.priorResponse != null) return null

        synchronized(lock) {
            val currentAccess = accessTokenProvider()
            // Another in-flight request already rotated the tokens.
            if (!currentAccess.isNullOrBlank() && currentAccess != usedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .build()
            }

            val currentRefresh = refreshTokenProvider() ?: run {
                runBlocking { clearTokens() }
                onSessionExpired()
                return null
            }

            return try {
                val rotateResponse = runBlocking {
                    refreshApi.rotateToken("Bearer $currentRefresh")
                }
                if (rotateResponse.isSuccessful) {
                    val pair = rotateResponse.body()?.data ?: return null
                    runBlocking { saveTokens(pair.accessToken, pair.refreshToken) }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${pair.accessToken}")
                        .build()
                } else {
                    if (rotateResponse.code() == 401) {
                        runBlocking { clearTokens() }
                        onSessionExpired()
                    }
                    // On 409 (access token still within valid range) or 5xx, do not loop.
                    null
                }
            } catch (_: IOException) {
                // Offline: keep the session alive and let the error surface.
                null
            } catch (_: Exception) {
                null
            }
        }
    }
}
