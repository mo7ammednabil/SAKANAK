package com.example.sakanak.core.di

import android.content.Context
import coil.Coil
import coil.ImageLoader
import com.example.sakanak.core.common.Constants
import com.example.sakanak.core.datastore.TokenStore
import com.example.sakanak.core.network.ApiService
import com.example.sakanak.core.network.AuthInterceptor
import com.example.sakanak.core.network.RefreshApi
import com.example.sakanak.core.network.RetrofitClient
import com.example.sakanak.core.network.SessionManager
import com.example.sakanak.core.network.TokenAuthenticator
import com.example.sakanak.core.network.api.AdminApi
import com.example.sakanak.core.network.api.AssistantApi
import com.example.sakanak.core.network.api.AuthApi
import com.example.sakanak.core.network.api.BookingApi
import com.example.sakanak.core.network.api.CommunityApi
import com.example.sakanak.core.network.api.FavoriteApi
import com.example.sakanak.core.network.api.NotificationApi
import com.example.sakanak.core.network.api.OccupancyApi
import com.example.sakanak.core.network.api.PropertyApi
import com.example.sakanak.core.network.api.RootApi
import com.example.sakanak.core.network.api.UserApi
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object NetworkModule {
    @Volatile
    private var currentAccessToken: String? = null

    @Volatile
    private var currentRefreshToken: String? = null

    @Volatile
    private var tokenStore: TokenStore? = null

    @Volatile
    private var cachedImageLoader: ImageLoader? = null

    /**
     * Call once from Application/MainActivity to persist and restore tokens via DataStore.
     */
    fun initialize(context: Context) {
        if (tokenStore == null) {
            synchronized(this) {
                if (tokenStore == null) {
                    val store = TokenStore.getInstance(context.applicationContext)
                    tokenStore = store
                    currentAccessToken = store.getAccessTokenSync()
                    currentRefreshToken = store.getRefreshTokenSync()
                    Coil.setImageLoader(getImageLoader(context.applicationContext))
                }
            }
        }
    }

    fun setAuthToken(token: String?) {
        currentAccessToken = token?.takeIf { it.isNotBlank() }
    }

    suspend fun saveTokens(accessToken: String?, refreshToken: String?) {
        currentAccessToken = accessToken?.takeIf { it.isNotBlank() }
        currentRefreshToken = refreshToken?.takeIf { it.isNotBlank() }
        tokenStore?.saveTokens(currentAccessToken, currentRefreshToken)
    }

    suspend fun clearTokens() {
        currentAccessToken = null
        currentRefreshToken = null
        tokenStore?.clearTokens()
    }

    fun getAccessToken(): String? = currentAccessToken ?: tokenStore?.getAccessTokenSync()

    fun getRefreshToken(): String? = currentRefreshToken ?: tokenStore?.getRefreshTokenSync()

    val refreshApi: RefreshApi by lazy {
        RetrofitClient.createRefreshApi()
    }

    val authInterceptor: AuthInterceptor by lazy {
        AuthInterceptor(tokenProvider = { getAccessToken() })
    }

    val tokenAuthenticator: TokenAuthenticator by lazy {
        TokenAuthenticator(
            accessTokenProvider = { getAccessToken() },
            refreshTokenProvider = { getRefreshToken() },
            saveTokens = { access, refresh -> saveTokens(access, refresh) },
            clearTokens = { clearTokens() },
            refreshApi = refreshApi,
            onSessionExpired = { SessionManager.emitSessionExpired() }
        )
    }

    val okHttpClient: OkHttpClient by lazy {
        RetrofitClient.createOkHttpClient(
            authInterceptor = authInterceptor,
            tokenAuthenticator = tokenAuthenticator,
            enableDebugLogging = false
        )
    }

    val retrofit: Retrofit by lazy {
        RetrofitClient.createRetrofit(okHttpClient)
    }

    val assistantRetrofit: Retrofit by lazy {
        RetrofitClient.createRetrofit(okHttpClient, Constants.ASSISTANT_BASE_URL)
    }

    // All 11 modular API interfaces covering all 66 backend endpoints (+ RefreshApi)
    val rootApi: RootApi by lazy { retrofit.create(RootApi::class.java) }
    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val userApi: UserApi by lazy { retrofit.create(UserApi::class.java) }
    val propertyApi: PropertyApi by lazy { retrofit.create(PropertyApi::class.java) }
    val favoriteApi: FavoriteApi by lazy { retrofit.create(FavoriteApi::class.java) }
    val bookingApi: BookingApi by lazy { retrofit.create(BookingApi::class.java) }
    val occupancyApi: OccupancyApi by lazy { retrofit.create(OccupancyApi::class.java) }
    val notificationApi: NotificationApi by lazy { retrofit.create(NotificationApi::class.java) }
    val assistantApi: AssistantApi by lazy { assistantRetrofit.create(AssistantApi::class.java) }
    val communityApi: CommunityApi by lazy { retrofit.create(CommunityApi::class.java) }
    val adminApi: AdminApi by lazy { retrofit.create(AdminApi::class.java) }

    val apiService: ApiService by lazy { retrofit.create(ApiService::class.java) }

    val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(
            rootApi = rootApi,
            authApi = authApi,
            userApi = userApi,
            propertyApi = propertyApi,
            favoriteApi = favoriteApi,
            bookingApi = bookingApi,
            occupancyApi = occupancyApi,
            notificationApi = notificationApi,
            assistantApi = assistantApi,
            communityApi = communityApi,
            adminApi = adminApi
        )
    }

    /**
     * Authenticated Coil ImageLoader that attaches the Bearer token for `/user/image/{key}` requests.
     */
    fun getImageLoader(context: Context): ImageLoader {
        return cachedImageLoader ?: synchronized(this) {
            cachedImageLoader ?: RetrofitClient.createAuthenticatedImageLoader(
                context = context.applicationContext,
                okHttpClient = okHttpClient
            ).also { cachedImageLoader = it }
        }
    }
}
