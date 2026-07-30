package com.igorm27.finallab3.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igorm27.finallab3.domain.GetGalleryImagesUseCase
import com.igorm27.finallab3.domain.ImageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GalleryViewModel(
    private val getGalleryUseCase: GetGalleryImagesUseCase
) : ViewModel() {

    private val _images = MutableLiveData<List<ImageEntity>>()
    val images: LiveData<List<ImageEntity>> = _images

    private var allImages: List<ImageEntity> = emptyList()
    private var currentPage = 1
    private val pageSize = 15

    init {
        loadAllImages()
    }

    private fun loadAllImages() {
        viewModelScope.launch(Dispatchers.IO) {
            allImages = getGalleryUseCase()
            withContext(Dispatchers.Main) {
                loadCurrentPage()
            }
        }
    }

    fun loadNextPage() {
        if (currentPage * pageSize >= allImages.size) return
        currentPage++
        loadCurrentPage()
    }

    fun loadPreviousPage() {
        if (currentPage > 1) {
            currentPage--
            loadCurrentPage()
        }
    }

    private fun loadCurrentPage() {
        val fromIndex = (currentPage - 1) * pageSize
        val toIndex = minOf(fromIndex + pageSize, allImages.size)

        _images.value = allImages.subList(fromIndex, toIndex)
    }

    fun getCurrentPage(): Int {
        return currentPage
    }

    fun getTotalPages(): Int {
        return if (allImages.isEmpty()) 1 else (allImages.size + pageSize - 1) / pageSize
    }
}