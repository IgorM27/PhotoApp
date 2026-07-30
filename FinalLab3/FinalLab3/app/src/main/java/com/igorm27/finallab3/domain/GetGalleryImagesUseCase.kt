package com.igorm27.finallab3.domain

import com.igorm27.finallab3.data.ImageRepository

class GetGalleryImagesUseCase(private val repository: ImageRepository) {
    operator fun invoke(): List<ImageEntity> {
        return repository.getGalleryImages()
    }
}