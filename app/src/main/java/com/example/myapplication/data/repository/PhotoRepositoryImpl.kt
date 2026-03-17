package com.example.myapplication.data.repository

import com.example.myapplication.data.api.PicApi
import com.example.myapplication.data.mapper.toDomain
import com.example.myapplication.domain.entity.Photo
import com.example.myapplication.domain.repository.PhotoRepository

class PhotoRepositoryImpl(
    private val api: PicApi
) : PhotoRepository {

    override suspend fun getPhotos(limit: Int): Result<List<Photo>> = runCatching {
        api.getPhotos(limit).map { it.toDomain() }
    }
}