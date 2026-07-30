package com.igorm27.finallab3.data

import com.igorm27.finallab3.domain.ImageEntity

class ImageRepository(
    private val mediaStoreDataSource: MediaStoreDataSource
) {
    fun getGalleryImages(): List<ImageEntity> {
        return mediaStoreDataSource.getImages()
    }
}