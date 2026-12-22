package com.example.sakanak.core.network

import android.content.Context
import coil.ImageLoader
import com.example.sakanak.core.common.Constants
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * Default Gson intentionally omits null fields so requests stay compatible with
     * the backend's strict Zod validation schemas (.strict() + .optional() rejecting null).
     */
    val gson: Gson by lazy {
        GsonBuilder().create()
    }

    fun createBareOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    fun createOkHttpClient(
        authInterceptor: AuthInterceptor = AuthInterceptor(),
        tokenAuthenticator: TokenAuthenticator? = null,
        enableDebugLogging: Boolean = false
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (enableDebugLogging) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .apply {
                if (tokenAuthenticator != null) {
                    authenticator(tokenAuthenticator)
                }
            }
            .addInterceptor(loggingInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    fun createRetrofit(
        okHttpClient: OkHttpClient,
        baseUrl: String = Constants.BASE_URL
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    fun createRefreshApi(baseUrl: String = Constants.BASE_URL): RefreshApi {
        return createRetrofit(createBareOkHttpClient(), baseUrl).create(RefreshApi::class.java)
    }

    fun createApiService(okHttpClient: OkHttpClient = createOkHttpClient()): ApiService {
        return createRetrofit(okHttpClient).create(ApiService::class.java)
    }

    fun createAuthenticatedImageLoader(
        context: Context,
        okHttpClient: OkHttpClient
    ): ImageLoader {
        return ImageLoader.Builder(context.applicationContext)
            .okHttpClient(okHttpClient)
            .crossfade(true)
            .build()
    }
}
