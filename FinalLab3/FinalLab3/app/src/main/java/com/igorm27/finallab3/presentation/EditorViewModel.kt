package com.igorm27.finallab3.presentation

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class EditorViewModel : ViewModel() {
    private val _currentBitmap = MutableLiveData<Bitmap>()
    val currentBitmap: LiveData<Bitmap> = _currentBitmap

    fun updateBitmap(newBitmap: Bitmap) {
        _currentBitmap.value = newBitmap
    }
}