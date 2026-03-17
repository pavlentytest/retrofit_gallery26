package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.entity.Photo
import com.example.myapplication.domain.repository.PhotoRepository

class GetPhotosUseCase(
    private val repository: PhotoRepository
) {
    suspend operator fun invoke(limit: Int = 30): Result<List<Photo>> {
        return repository.getPhotos(limit)
    }
}