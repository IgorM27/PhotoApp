package com.igorm27.finallab3.feature

import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import com.igorm27.finallab3.R
import com.igorm27.finallab3.domain.ApplyFilterUseCase
import com.igorm27.finallab3.domain.ImageFilter

class FilterDialog(
    context: Context,
    private val originalBitmap: Bitmap,
    private val onFilterApplied: (Bitmap, Any?) -> Unit
) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_filters)

        val applyFilterUseCase = ApplyFilterUseCase()

        findViewById<Button>(R.id.btnNoFilter)?.setOnClickListener {
            onFilterApplied(originalBitmap, null)
            dismiss()
        }

        findViewById<Button>(R.id.btnGrayscale)?.setOnClickListener {
            val filtered = applyFilterUseCase.execute(originalBitmap, ImageFilter.GRAYSCALE)
            onFilterApplied(filtered, ImageFilter.GRAYSCALE)
            dismiss()
        }

        findViewById<Button>(R.id.btnSepia)?.setOnClickListener {
            val filtered = applyFilterUseCase.execute(originalBitmap, ImageFilter.SEPIA)
            onFilterApplied(filtered, ImageFilter.SEPIA)
            dismiss()
        }

        findViewById<Button>(R.id.btnInvert)?.setOnClickListener {
            val filtered = applyFilterUseCase.execute(originalBitmap, ImageFilter.INVERT)
            onFilterApplied(filtered, ImageFilter.INVERT)
            dismiss()
        }
    }
}
