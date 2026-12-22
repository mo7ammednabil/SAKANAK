package com.example.sakanak.core.network

import okhttp3.Interceptor
import okhttp3.Response

const val NO_AUTH_HEADER = "X-No-Auth"

class AuthInterceptor(
    private val tokenProvider: () -> String? = { null }
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Public endpoints (/auth/*, GET /) carry X-No-Auth: 1 so we strip it and omit Authorization.
        if (originalRequest.header(NO_AUTH_HEADER) != null) {
            val cleanRequest = originalRequest.newBuilder()
                .removeHeader(NO_AUTH_HEADER)
                .header("Accept", "application/json")
                .build()
            return chain.proceed(cleanRequest)
        }

        val isImageEndpoint = originalRequest.url.encodedPath.contains("user/image")
        val token = tokenProvider()
        val requestBuilder = originalRequest.newBuilder()

        if (!isImageEndpoint && originalRequest.header("Accept") == null) {
            requestBuilder.header("Accept", "application/json")
        }

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
