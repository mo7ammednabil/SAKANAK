package com.example.sakanak.core.fcm

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

object FcmTokenManager {
    private const val TAG = "FcmTokenManager"
    private const val PREFS_NAME = "sakanak_fcm_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"

    @Volatile
    private var cachedToken: String? = null

    fun getStoredToken(context: Context? = null): String? {
        cachedToken?.let { if (it.isNotBlank()) return it }

        if (context != null) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedToken = prefs.getString(KEY_FCM_TOKEN, null)
            if (!savedToken.isNullOrBlank()) {
                cachedToken = savedToken
                return savedToken
            }
        }
        return cachedToken
    }

    fun saveToken(token: String, context: Context? = null) {
        if (token.isBlank()) return
        cachedToken = token
        if (context != null) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_FCM_TOKEN, token).apply()
        }
    }

    suspend fun fetchFcmToken(context: Context? = null): String? {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            if (!token.isNullOrBlank()) {
                saveToken(token, context)
                token
            } else {
                getStoredToken(context)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch FCM token from Firebase: ${e.message}")
            getStoredToken(context)
        }
    }
}
