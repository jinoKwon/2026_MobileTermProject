package com.example.mobiletermproject.ui.list

import android.net.Uri
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mobiletermproject.R
import com.example.mobiletermproject.data.TravelRecord

class RecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    private val imageThumbnail: ImageView = itemView.findViewById(R.id.imageThumbnail)
    private val textPlace: TextView = itemView.findViewById(R.id.textPlace)
    private val textVisitDate: TextView = itemView.findViewById(R.id.textVisitDate)

    fun bind(record: TravelRecord) {
        textPlace.text = record.place
        textVisitDate.text = record.visitDate

        if (!record.photoUri.isNullOrBlank()) {
            try {
                imageThumbnail.setPadding(0, 0, 0, 0)
                imageThumbnail.setImageURI(Uri.parse(record.photoUri))
            } catch (e: Exception) {
                showPlaceholder()
            }
        } else {
            showPlaceholder()
        }
    }

    private fun showPlaceholder() {
        val padding = itemView.resources.getDimensionPixelSize(R.dimen.spacing_lg)
        imageThumbnail.setPadding(padding, padding, padding, padding)
        imageThumbnail.setImageResource(R.drawable.ic_photo_placeholder)
    }
}
