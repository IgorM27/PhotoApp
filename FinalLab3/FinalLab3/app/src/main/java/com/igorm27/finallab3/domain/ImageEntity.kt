package com.igorm27.finallab3.domain

import android.net.Uri

data class ImageEntity(
    val uri: Uri,
    val name: String = "",
    val dateAdded: Long = 0
)