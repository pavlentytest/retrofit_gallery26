package com.example.myapplication.data.api

import com.example.myapplication.data.dto.PhotoDto
import retrofit2.http.GET
import retrofit2.http.Query

interface PicApi {

    @GET("v2/list")
    suspend fun getPhotos(
        @Query("limit") limit: Int = 30
    ): List<PhotoDto>
}