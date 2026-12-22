package com.example.sakanak.data.remote.dto

data class BaseResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)
