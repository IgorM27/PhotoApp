package com.igorm27.finallab3.feature

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View


class DrawingView(context: Context) : View(context) {
    private val strokes = mutableListOf<Stroke>()


    private var currentStroke = Stroke(Path(), Paint().apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 8f
        isAntiAlias = true
    })

    fun setColor(color: Int) {
        currentStroke.paint.color = color
    }

    fun setStrokeWidth(width: Float) {
        currentStroke.paint.strokeWidth = width
    }

    fun getBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        draw(canvas)
        return bitmap
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        strokes.forEach { stroke ->
            canvas.drawPath(stroke.path, stroke.paint)
        }
        canvas.drawPath(currentStroke.path, currentStroke.paint)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> currentStroke.path.moveTo(event.x, event.y)
            MotionEvent.ACTION_MOVE -> currentStroke.path.lineTo(event.x, event.y)
            MotionEvent.ACTION_UP -> {
                strokes.add(currentStroke)
                currentStroke = Stroke(Path(), Paint(currentStroke.paint))
            }
        }
        invalidate()
        return true
    }

    data class Stroke(
        val path: Path,
        val paint: Paint
    )
}