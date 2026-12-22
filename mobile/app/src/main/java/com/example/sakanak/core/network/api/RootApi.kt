package com.example.sakanak.core.network.api

import com.example.sakanak.core.network.NO_AUTH_HEADER
import com.example.sakanak.data.remote.dto.RootWelcomeResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers

interface RootApi {
    @Headers("$NO_AUTH_HEADER: 1")
    @GET("/")
    suspend fun welcome(): Response<RootWelcomeResponse>
}
