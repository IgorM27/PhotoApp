package com.igorm27.finallab3.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint

class ApplyFilterUseCase {
    fun execute(bitmap: Bitmap, filter: ImageFilter): Bitmap {
        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(resultBitmap)
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(filter.matrix)
        }
        canvas.drawBitmap(resultBitmap, 0f, 0f, paint)
        return resultBitmap
    }
}