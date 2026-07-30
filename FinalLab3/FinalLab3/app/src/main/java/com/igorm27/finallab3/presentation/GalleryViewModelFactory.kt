package com.igorm27.finallab3.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.igorm27.finallab3.domain.GetGalleryImagesUseCase

class GalleryViewModelFactory(
    private val useCase: GetGalleryImagesUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GalleryViewModel(useCase) as T
    }
}