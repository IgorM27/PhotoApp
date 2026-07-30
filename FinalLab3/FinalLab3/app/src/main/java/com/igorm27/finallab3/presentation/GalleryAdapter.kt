package com.igorm27.finallab3.presentation

import android.annotation.SuppressLint
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.igorm27.finallab3.R
import com.igorm27.finallab3.domain.ImageEntity

class GalleryAdapter(
    private var images: List<ImageEntity>,
    private val onClick: (Uri) -> Unit
) : RecyclerView.Adapter<GalleryAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gallery_image, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return images.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val image = images[position]
        Glide.with(holder.itemView)
            .load(image.uri)
            .into(holder.imageView)

        holder.itemView.setOnClickListener { onClick(image.uri) }
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imagePreview)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newImages: List<ImageEntity>) {
        images = newImages
        notifyDataSetChanged()
    }
}