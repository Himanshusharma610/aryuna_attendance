package com.founda.attendance.ui.records

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.founda.attendance.R

/**
 * A simple adapter to display a list of names and IDs.
 */
class SimpleRecordAdapter(
    private var items: List<Pair<Long, String>>,
    private val onDelete: (Pair<Long, String>) -> Unit
) : RecyclerView.Adapter<SimpleRecordAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvId: TextView = view.findViewById(R.id.tvId)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_name, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.second
        holder.tvId.text = "System ID: ${item.first}"
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }

    fun updateData(newItems: List<Pair<Long, String>>) {
        this.items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount() = items.size
}
