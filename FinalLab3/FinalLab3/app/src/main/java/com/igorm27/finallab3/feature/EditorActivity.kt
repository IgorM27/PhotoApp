package com.igorm27.finallab3.feature

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.canhub.cropper.CropImageView
import com.igorm27.finallab3.MainActivity
import com.igorm27.finallab3.R
import com.igorm27.finallab3.presentation.EditorViewModel
import java.io.File
import kotlin.math.max
import kotlin.math.min

class EditorActivity : AppCompatActivity() {
    private lateinit var bitmap: Bitmap
    private lateinit var viewModel: EditorViewModel
    private lateinit var imageView: ImageView
    private var tempImagePath: String? = null
    private var drawingView: DrawingView? = null
    private var finishDrawingButton: Button? = null
    private var paletteLayout: RelativeLayout? = null
    private var isAddingText = false
    private var selectedThicknessButton: Button? = null
    private var isDrawing = false
    private var selectedColorBorder: View? = null
    private var editTextView: EditText? = null
    private var textPanelLayout: RelativeLayout? = null
    private var selectedTextColor: Int = Color.BLACK
    private var selectedTextSize: Float = 24f
    private var selectedTextColorButton: View? = null
    private var selectedTextSizeButton: Button? = null
    private lateinit var btnBackToMenu: Button
    private var cancelDrawingButton: Button? = null
    private lateinit var bitmapWithoutFilter: Bitmap
    private var dX = 0f
    private var dY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        imageView = findViewById(R.id.imageView)

        val imagePath = intent.getStringExtra("IMAGE_PATH")
        val imageUriString = intent.getStringExtra("IMAGE_URI")

        btnBackToMenu = findViewById(R.id.btnBackToMenu)
        btnBackToMenu.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }
        if (imagePath != null) {
            val file = File(imagePath)
            if (file.exists()) {
                bitmap = BitmapFactory.decodeFile(imagePath) ?: run {
                    Toast.makeText(this, "Не удалось загрузить изображение", Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }
            } else {
                Toast.makeText(this, "Файл изображения не существует", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
        } else if (imageUriString != null) {
            val uri = Uri.parse(imageUriString)
            bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
        } else {
            Toast.makeText(this, "Ошибка: изображение не найдено", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        imageView.setImageBitmap(bitmap)

        viewModel = EditorViewModel()

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val bitmapToSave = viewModel.currentBitmap.value ?: bitmap
            saveToGallery(bitmapToSave)
            tempImagePath?.let { path ->
                File(path).delete()
            }
            finish()
        }

        setupTools()
    }

    private fun setupTools() {
        findViewById<Button>(R.id.btnFilter).setOnClickListener {
            showFiltersDialog()
        }

        findViewById<Button>(R.id.btnDraw).setOnClickListener {
            activateDrawingMode()
        }

        findViewById<Button>(R.id.btnText).setOnClickListener {
            activateTextMode()
        }

        findViewById<Button>(R.id.btnCrop).setOnClickListener {
            startCrop()
        }

    }


    private fun saveToGallery(bitmap: Bitmap) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "edited_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/CameraApp")
        }

        try {
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            uri?.let {
                contentResolver.openOutputStream(it)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
                    Toast.makeText(this, "Фото сохранено в галерею!", Toast.LENGTH_SHORT).show()
                }
            } ?: Toast.makeText(this, "Ошибка создания файла", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showFiltersDialog() {
        bitmapWithoutFilter = (viewModel.currentBitmap.value ?: bitmap).copy(Bitmap.Config.ARGB_8888, true)

        FilterDialog(
            context = this,
            originalBitmap = bitmapWithoutFilter,
            onFilterApplied = { filteredBitmap, _ ->
                viewModel.updateBitmap(filteredBitmap)
                imageView.setImageBitmap(filteredBitmap)
            }
        ).show()
    }

    private fun activateDrawingMode() {
        findViewById<Button>(R.id.btnSave).visibility = View.GONE
        findViewById<Button>(R.id.btnBackToMenu).visibility = View.GONE
        if (isDrawing) return

        isDrawing = true

        findViewById<LinearLayout>(R.id.toolsPanel).visibility = View.GONE

        drawingView = DrawingView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        findViewById<FrameLayout>(R.id.frameImage).addView(drawingView)

        finishDrawingButton = Button(this).apply {
            text = "Готово"
            setOnClickListener { finishDrawing() }
        }
        val finishParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.END or Gravity.TOP
            marginEnd = 32
            topMargin = 50
        }
        finishDrawingButton!!.layoutParams = finishParams
        findViewById<FrameLayout>(R.id.frameImage).addView(finishDrawingButton)

        cancelDrawingButton = Button(this).apply {
            text = "Отмена"
            setOnClickListener { cancelDrawing() }
        }
        val cancelParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.START or Gravity.TOP
            marginStart = 32
            topMargin = 50
        }
        cancelDrawingButton!!.layoutParams = cancelParams
        findViewById<FrameLayout>(R.id.frameImage).addView(cancelDrawingButton)

        showPalette()
    }

    private fun cancelDrawing() {
        isDrawing = false

        findViewById<FrameLayout>(R.id.frameImage).removeView(drawingView)
        findViewById<FrameLayout>(R.id.frameImage).removeView(finishDrawingButton)
        findViewById<FrameLayout>(R.id.frameImage).removeView(paletteLayout)
        findViewById<FrameLayout>(R.id.frameImage).removeView(cancelDrawingButton)

        drawingView = null
        finishDrawingButton = null
        cancelDrawingButton = null
        paletteLayout = null

        findViewById<LinearLayout>(R.id.toolsPanel).visibility = View.VISIBLE
        findViewById<Button>(R.id.btnSave).visibility = View.VISIBLE
        findViewById<Button>(R.id.btnBackToMenu).visibility = View.VISIBLE
    }

    private fun finishDrawing() {
        isDrawing = false

        val originalBitmap = (imageView.drawable as? BitmapDrawable)?.bitmap
        val drawnBitmap = drawingView?.getBitmap()

        if (originalBitmap != null && drawnBitmap != null) {
            val resultBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true)
            val canvas = Canvas(resultBitmap)

            val matrix = imageView.imageMatrix
            val values = FloatArray(9)
            matrix.getValues(values)

            val scaleX = values[Matrix.MSCALE_X]
            val scaleY = values[Matrix.MSCALE_Y]
            val transX = values[Matrix.MTRANS_X]
            val transY = values[Matrix.MTRANS_Y]

            val imgRight = transX + originalBitmap.width * scaleX
            val imgBottom = transY + originalBitmap.height * scaleY

            val x = max(transX, 0f).toInt()
            val y = max(transY, 0f).toInt()
            val w = min(drawnBitmap.width - x, (imgRight - transX).toInt())
            val h = min(drawnBitmap.height - y, (imgBottom - transY).toInt())

            val croppedDrawing = Bitmap.createBitmap(drawnBitmap, x, y, w, h)
            val scaledDrawing = Bitmap.createScaledBitmap(
                croppedDrawing,
                originalBitmap.width,
                originalBitmap.height,
                true
            )

            canvas.drawBitmap(scaledDrawing, 0f, 0f, null)

            imageView.setImageBitmap(resultBitmap)
            viewModel.updateBitmap(resultBitmap)
        }

        findViewById<FrameLayout>(R.id.frameImage).removeView(drawingView)
        findViewById<FrameLayout>(R.id.frameImage).removeView(finishDrawingButton)
        findViewById<FrameLayout>(R.id.frameImage).removeView(paletteLayout)
        findViewById<FrameLayout>(R.id.frameImage).removeView(cancelDrawingButton)

        drawingView = null
        finishDrawingButton = null
        paletteLayout = null
        cancelDrawingButton = null

        findViewById<LinearLayout>(R.id.toolsPanel).visibility = View.VISIBLE
        findViewById<Button>(R.id.btnSave).visibility = View.VISIBLE
        findViewById<Button>(R.id.btnBackToMenu).visibility = View.VISIBLE
    }

    private fun showPalette() {
        paletteLayout = RelativeLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
            }

            val colorScroll = HorizontalScrollView(context).apply {
                id = View.generateViewId()
                layoutParams = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    addRule(RelativeLayout.ALIGN_PARENT_TOP)
                }

                val colorLayout = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                }

                val colors = listOf(Color.BLACK, Color.RED, Color.BLUE, Color.GREEN)
                colors.forEach { color ->
                    val frame = FrameLayout(context).apply {
                        layoutParams = LinearLayout.LayoutParams(150, 150).apply {
                            marginEnd = 16
                        }
                        background = null
                    }

                    val colorView = View(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        ).apply {
                            setMargins(8, 8, 8, 8)
                        }
                        setBackgroundColor(color)
                    }

                    val borderView = View(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                        background = null
                    }

                    frame.addView(colorView)
                    frame.addView(borderView)

                    frame.setOnClickListener {
                        drawingView?.setColor(color)

                        selectedColorBorder?.background = null
                        borderView.background = ContextCompat.getDrawable(context, R.drawable.selected_border)
                        selectedColorBorder = borderView
                    }

                    frame.tag = color
                    colorLayout.addView(frame)

                    if (selectedColorBorder == null) {
                        borderView.background = ContextCompat.getDrawable(context, R.drawable.selected_border)
                        selectedColorBorder = borderView
                    }
                }

                val colorFrame = FrameLayout(context).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                    addView(colorLayout)
                }
                addView(colorFrame)
            }

            val thicknessScroll = HorizontalScrollView(context).apply {
                layoutParams = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    addRule(RelativeLayout.BELOW, colorScroll.id)
                }

                val thicknessLayout = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                }

                listOf(
                    Pair("Тонкая", 5f),
                    Pair("Средняя", 10f),
                    Pair("Толстая", 20f)
                ).forEach { (label, thickness) ->
                    val thicknessButton = Button(context).apply {
                        text = label
                        background = null
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            marginEnd = 16
                        }
                        setOnClickListener {
                            drawingView?.setStrokeWidth(thickness)
                            selectedThicknessButton?.background = null
                            selectedThicknessButton = this
                            background = ContextCompat.getDrawable(context, R.drawable.selected_border)
                        }
                    }
                    thicknessLayout.addView(thicknessButton)

                    if (selectedThicknessButton == null) {
                        selectedThicknessButton = thicknessButton
                        thicknessButton.background = ContextCompat.getDrawable(context, R.drawable.selected_border)
                    }
                }

                val thicknessFrame = FrameLayout(context).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                    addView(thicknessLayout)
                }
                addView(thicknessFrame)
            }

            addView(colorScroll)
            addView(thicknessScroll)
        }

        findViewById<FrameLayout>(R.id.frameImage).addView(paletteLayout)
    }


    private fun startCrop() {
        val cropView = CropImageView(this).apply {
            setImageBitmap(viewModel.currentBitmap.value ?: bitmap)
            setFixedAspectRatio(false)
        }

        AlertDialog.Builder(this)
            .setView(cropView)
            .setPositiveButton("Обрезать") { _, _ ->
                val cropped = cropView.croppedImage
                imageView.setImageBitmap(cropped)
                cropped?.let { viewModel.updateBitmap(it) }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun activateTextMode() {
        findViewById<Button>(R.id.btnBackToMenu).visibility = View.GONE
        findViewById<Button>(R.id.btnSave).visibility = View.GONE
        if (isAddingText) return

        isAddingText = true
        findViewById<LinearLayout>(R.id.toolsPanel).visibility = View.GONE

        val frameLayout = findViewById<FrameLayout>(R.id.frameImage)

        editTextView = EditText(this).apply {
            hint = "Введите текст"
            setTextColor(selectedTextColor)
            setTextSize(selectedTextSize)
            setTypeface(null, Typeface.BOLD)
            setBackgroundColor(Color.TRANSPARENT)
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
            }
        }

        editTextView?.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dX = view.x - event.rawX
                    dY = view.y - event.rawY
                }
                MotionEvent.ACTION_MOVE -> {
                    view.animate()
                        .x(event.rawX + dX)
                        .y(event.rawY + dY)
                        .setDuration(0)
                        .start()
                }
            }
            true
        }

        frameLayout.addView(editTextView)

        setupTextEditPanel()
    }

    private fun setupTextEditPanel() {
        textPanelLayout = RelativeLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
            }

            val buttonLayout = LinearLayout(context).apply {
                id = View.generateViewId()
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                ).apply {

                }
            }

            val rotateTextButton = Button(context).apply {
                text = "Повернуть"
                layoutParams = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                }
                setOnClickListener {
                    val currentRotation = editTextView?.rotation ?: 0f
                    editTextView?.rotation = currentRotation + 15f
                }
            }

            val editButton = Button(context).apply {
                text = "Текст"
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { }
                setOnClickListener { editCurrentText() }
            }

            val doneButton = Button(context).apply {
                text = "Готово"
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setOnClickListener { finalizeText() }
            }

            val cancelButton = Button(context).apply {
                text = "Отмена"
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setOnClickListener {
                    stopText()
                }
            }

            buttonLayout.addView(editButton)
            buttonLayout.addView(rotateTextButton)
            buttonLayout.addView(cancelButton)
            buttonLayout.addView(doneButton)

            val colorScroll = HorizontalScrollView(context).apply {
                id = View.generateViewId()
                layoutParams = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    addRule(RelativeLayout.BELOW, buttonLayout.id)
                    topMargin = 16
                }

                val colorLayout = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_HORIZONTAL
                }

                val colors = listOf(Color.BLACK, Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW)
                colors.forEach { color ->
                    val colorButton = FrameLayout(context).apply {
                        layoutParams = LinearLayout.LayoutParams(150, 150).apply { marginEnd = 16 }
                    }

                    val colorInnerView = View(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        ).apply { setMargins(8, 8, 8, 8) }
                        setBackgroundColor(color)
                    }

                    val borderView = View(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                        background = null
                    }

                    colorButton.addView(colorInnerView)
                    colorButton.addView(borderView)

                    colorButton.setOnClickListener {
                        selectedTextColor = color
                        editTextView?.setTextColor(color)
                        selectedTextColorButton?.background = null
                        borderView.background = ContextCompat.getDrawable(context, R.drawable.selected_border)
                        selectedTextColorButton = borderView
                    }

                    colorLayout.addView(colorButton)

                    if (color == Color.BLACK) {
                        borderView.background = ContextCompat.getDrawable(context, R.drawable.selected_border)
                        selectedTextColorButton = borderView
                    }
                }

                val colorFrame = FrameLayout(context).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                    addView(colorLayout)
                }
                addView(colorFrame)
            }

            val sizeScroll = HorizontalScrollView(context).apply {
                layoutParams = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    addRule(RelativeLayout.BELOW, colorScroll.id)
                    topMargin = 16
                    bottomMargin = 32
                }

                val sizeLayout = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_HORIZONTAL
                }

                listOf(18f, 24f, 32f, 40f).forEach { size ->
                    val sizeButton = Button(context).apply {
                        text = "${size.toInt()}"
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { marginEnd = 16 }
                        background = ColorDrawable(Color.TRANSPARENT)

                        setOnClickListener {
                            selectedTextSize = size
                            editTextView?.textSize = size

                            selectedTextSizeButton?.background = ColorDrawable(Color.TRANSPARENT)

                            background = ContextCompat.getDrawable(context, R.drawable.selected_border)

                            selectedTextSizeButton = this
                        }
                    }
                    sizeLayout.addView(sizeButton)

                    if (size == 24f) {
                        sizeButton.background = ContextCompat.getDrawable(context, R.drawable.selected_border)
                        selectedTextSizeButton = sizeButton
                    }
                }

                val sizeFrame = FrameLayout(context).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                    addView(sizeLayout)
                }
                addView(sizeFrame)
            }

            addView(buttonLayout)
            addView(colorScroll)
            addView(sizeScroll)
        }

        findViewById<FrameLayout>(R.id.frameImage).addView(textPanelLayout)
    }

    private fun editCurrentText() {
        val editDialog = EditText(this).apply {
            hint = "Введите новый текст"
            setText(editTextView?.text ?: "")
        }

        AlertDialog.Builder(this)
            .setTitle("Редактировать текст")
            .setView(editDialog)
            .setPositiveButton("ОК") { dialog, _ ->
                editTextView?.setText(editDialog.text.toString())
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    private fun finalizeText() {
        val text = editTextView?.text.toString()
        if (text.isBlank()) {
            stopText()
            return
        }

        editTextView?.let { editText ->
            val baseBitmap = (imageView.drawable as? BitmapDrawable)?.bitmap
            baseBitmap?.let {
                val mutableBitmap = it.copy(Bitmap.Config.ARGB_8888, true)
                val canvas = Canvas(mutableBitmap)

                val textBitmap = Bitmap.createBitmap(editText.width, editText.height, Bitmap.Config.ARGB_8888)
                val textCanvas = Canvas(textBitmap)
                editText.draw(textCanvas)

                val matrix = imageView.imageMatrix
                val values = FloatArray(9)
                matrix.getValues(values)

                val scaleX = values[Matrix.MSCALE_X]
                val scaleY = values[Matrix.MSCALE_Y]
                val transX = values[Matrix.MTRANS_X]
                val transY = values[Matrix.MTRANS_Y]

                val imgX = (editText.x - transX) / scaleX
                val imgY = (editText.y - transY) / scaleY

                val scaleBitmap = Bitmap.createScaledBitmap(textBitmap,
                    (editText.width / scaleX).toInt(),
                    (editText.height / scaleY).toInt(),
                    true
                )

                canvas.save()
                canvas.rotate(editText.rotation, imgX + scaleBitmap.width / 2f, imgY + scaleBitmap.height / 2f)
                canvas.drawBitmap(scaleBitmap, imgX, imgY, null)
                canvas.restore()

                imageView.setImageBitmap(mutableBitmap)
                viewModel.updateBitmap(mutableBitmap)
            }
        }

        stopText()
    }

    private fun stopText(){
        isAddingText = false

        findViewById<FrameLayout>(R.id.frameImage).removeView(editTextView)
        findViewById<FrameLayout>(R.id.frameImage).removeView(textPanelLayout)

        findViewById<LinearLayout>(R.id.toolsPanel).visibility = View.VISIBLE
        findViewById<Button>(R.id.btnSave).visibility = View.VISIBLE
        findViewById<Button>(R.id.btnBackToMenu).visibility = View.VISIBLE

        editTextView = null
        textPanelLayout = null
    }

}