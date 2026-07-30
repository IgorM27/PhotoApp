package com.igorm27.finallab3.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.igorm27.finallab3.domain.ImageEntity

class MediaStoreDataSource(private val context: Context) {
    fun getImages(): List<ImageEntity> {
        val imageUris = mutableListOf<ImageEntity>()
        val projection = arrayOf(MediaStore.Images.Media._ID)
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val uri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                imageUris.add(ImageEntity(uri))
            }
        }
        return imageUris
    }
}