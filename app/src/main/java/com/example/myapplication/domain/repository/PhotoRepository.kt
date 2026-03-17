package com.example.myapplication.domain.repository

import com.example.myapplication.domain.entity.Photo

interface PhotoRepository {
    suspend fun getPhotos(limit: Int = 30): Result<List<Photo>>
}