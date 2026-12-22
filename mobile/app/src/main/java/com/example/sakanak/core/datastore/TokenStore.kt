package com.example.sakanak.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(name = "sakanak_token_prefs")

class TokenStore(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")

        @Volatile
        private var instance: TokenStore? = null

        fun getInstance(context: Context): TokenStore {
            return instance ?: synchronized(this) {
                instance ?: TokenStore(context.applicationContext).also { instance = it }
            }
        }
    }

    val accessTokenFlow: Flow<String?> = context.tokenDataStore.data.map { preferences ->
        preferences[ACCESS_TOKEN]
    }

    val refreshTokenFlow: Flow<String?> = context.tokenDataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN]
    }

    fun getAccessTokenSync(): String? = runBlocking {
        context.tokenDataStore.data.map { it[ACCESS_TOKEN] }.firstOrNull()
    }

    fun getRefreshTokenSync(): String? = runBlocking {
        context.tokenDataStore.data.map { it[REFRESH_TOKEN] }.firstOrNull()
    }

    suspend fun saveTokens(accessToken: String?, refreshToken: String?) {
        context.tokenDataStore.edit { preferences ->
            if (accessToken.isNullOrBlank()) {
                preferences.remove(ACCESS_TOKEN)
            } else {
                preferences[ACCESS_TOKEN] = accessToken
            }
            if (refreshToken.isNullOrBlank()) {
                preferences.remove(REFRESH_TOKEN)
            } else {
                preferences[REFRESH_TOKEN] = refreshToken
            }
        }
    }

    suspend fun clearTokens() {
        context.tokenDataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(REFRESH_TOKEN)
        }
    }
}
