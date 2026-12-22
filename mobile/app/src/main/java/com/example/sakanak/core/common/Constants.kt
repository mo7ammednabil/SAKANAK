package com.example.sakanak.core.common

object Constants {
    /**
     * SAKANAK backend base URL (must end with '/').
     * Note: The SAKANAK backend has NO global prefix (/api or /v1).
     */
    const val BASE_URL = "https://sakanak-backend-production.up.railway.app/"
    const val ASSISTANT_BASE_URL = BASE_URL
    const val PREFS_NAME = "sakanak_prefs"
    const val KEY_AUTH_TOKEN = "key_auth_token"

    /**
     * Builds the authenticated image streaming URL for a Cloudflare R2 storage key.
     * Handles null/blank keys, full URLs, local URIs, and key formatting.
     */
    fun buildImageUrl(key: String?): String {
        if (key.isNullOrBlank()) return ""
        if (key.startsWith("http://") || key.startsWith("https://") ||
            key.startsWith("content://") || key.startsWith("file://") ||
            key.startsWith("data:")
        ) {
            return key
        }
        val cleanKey = key.trimStart('/')
        if (cleanKey.startsWith("user/image/")) {
            return "$BASE_URL$cleanKey"
        }
        return "${BASE_URL}user/image/$cleanKey"
    }
}
