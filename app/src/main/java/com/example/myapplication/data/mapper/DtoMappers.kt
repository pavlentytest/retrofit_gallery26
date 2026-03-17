package com.example.myapplication.data.mapper

import com.example.myapplication.data.dto.PhotoDto
import com.example.myapplication.domain.entity.Photo

fun PhotoDto.toDomain() = Photo(
    id = id,
    author = author,
    width = width,
    height = height,
    url = download_url,
    downloadUrl = download_url
)