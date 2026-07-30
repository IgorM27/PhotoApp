package com.igorm27.finallab3.feature

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.igorm27.finallab3.R
import com.igorm27.finallab3.data.ImageRepository
import com.igorm27.finallab3.data.MediaStoreDataSource
import com.igorm27.finallab3.domain.GetGalleryImagesUseCase
import com.igorm27.finallab3.presentation.GalleryAdapter
import com.igorm27.finallab3.presentation.GalleryViewModel
import com.igorm27.finallab3.presentation.GalleryViewModelFactory

class GalleryActivity : AppCompatActivity() {

    private lateinit var viewModel: GalleryViewModel
    private lateinit var adapter: GalleryAdapter
    private lateinit var recyclerView: RecyclerView

    private lateinit var btnPrevPage: Button
    private lateinit var btnNextPage: Button
    private lateinit var pageIndicator: TextView
    private lateinit var btnBackToMenu: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery)

        val repo = ImageRepository(MediaStoreDataSource(this))
        viewModel = ViewModelProvider(
            this,
            GalleryViewModelFactory(GetGalleryImagesUseCase(repo))
        )[GalleryViewModel::class.java]

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        adapter = GalleryAdapter(emptyList()) { uri ->
            openEditor(uri)
        }
        recyclerView.adapter = adapter

        btnPrevPage = findViewById(R.id.btnPrevPage)
        btnNextPage = findViewById(R.id.btnNextPage)
        pageIndicator = findViewById(R.id.pageIndicator)

        btnBackToMenu = findViewById(R.id.btnBackToMenu)
        btnBackToMenu.setOnClickListener {
            finish()
        }

        btnPrevPage.setOnClickListener {
            viewModel.loadPreviousPage()
            updatePageIndicator()
        }

        btnNextPage.setOnClickListener {
            viewModel.loadNextPage()
            updatePageIndicator()
        }

        viewModel.images.observe(this) { images ->
            adapter.updateData(images)
        }

        updatePageIndicator()
    }

    private fun openEditor(uri: Uri) {
        val intent = Intent(this, EditorActivity::class.java).apply {
            putExtra("IMAGE_URI", uri.toString())
        }
        startActivity(intent)
    }

    @SuppressLint("SetTextI18n")
    private fun updatePageIndicator() {
        pageIndicator.text = "Страница ${viewModel.getCurrentPage()} из ${viewModel.getTotalPages()}"
    }
}