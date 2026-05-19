package com.example.mobiletermproject.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobiletermproject.R
import com.example.mobiletermproject.data.TravelRecord

class RecordAdapter(
    private var records: List<TravelRecord> = emptyList(),
    private val onItemClick: (TravelRecord) -> Unit,
    private val onItemLongClick: (TravelRecord, android.view.View) -> Unit,
) : RecyclerView.Adapter<RecordViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val record = records[position]
        holder.bind(record)
        holder.itemView.setOnClickListener { onItemClick(record) }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(record, holder.itemView)
            true
        }
    }

    override fun getItemCount(): Int = records.size

    fun submitList(newRecords: List<TravelRecord>) {
        records = newRecords
        notifyDataSetChanged()
    }
}
