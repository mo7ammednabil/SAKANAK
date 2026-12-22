package com.example.sakanak.core.common

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

object ImageUtils {
    private const val MAX_IMAGE_BYTES = 5 * 1024 * 1024
    /**
     * Converts a image [Uri] to a [MultipartBody.Part] suitable for Retrofit multipart endpoints.
     * Backend expects part name "attachment".
     */
    fun createMultipartBodyPart(
        context: Context,
        uri: Uri,
        partName: String = "attachment"
    ): MultipartBody.Part? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val bytes = inputStream.use { it.readBytes() }
            if (bytes.isEmpty()) return null
            if (bytes.size > MAX_IMAGE_BYTES) return null

            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            val mediaType = mimeType.toMediaTypeOrNull()
            val requestBody = bytes.toRequestBody(mediaType)

            var fileName = "photo.jpg"
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        val name = cursor.getString(nameIndex)
                        if (!name.isNullOrBlank()) {
                            fileName = name
                        }
                    }
                }
            }

            MultipartBody.Part.createFormData(partName, fileName, requestBody)
        } catch (e: Exception) {
            Log.e("ImageUtils", "Failed to create MultipartBody.Part from Uri: $uri", e)
            null
        }
    }
}
