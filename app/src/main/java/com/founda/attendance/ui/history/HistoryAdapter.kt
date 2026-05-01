package com.founda.attendance.ui.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.founda.attendance.R
import com.founda.attendance.data.model.Reportable
import com.founda.attendance.util.DateUtils

/**
 * Adapter that displays a flat list of attendance history records.
 * Each row shows: Name, Date, optional star-rating, and a Present/Absent badge.
 */
class HistoryAdapter(
    private var items: List<Reportable>
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView   = view.findViewById(R.id.tvHistoryName)
        val tvDate: TextView   = view.findViewById(R.id.tvHistoryDate)
        val tvRating: TextView = view.findViewById(R.id.tvHistoryRating)
        val tvStatus: TextView = view.findViewById(R.id.tvHistoryStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvDate.text = DateUtils.displayFormat(item.date)

        if (item.isPresent) {
            holder.tvStatus.text = "Present"
            holder.tvStatus.setBackgroundResource(R.drawable.badge_present)

            if (item.progressRating > 0) {
                holder.tvRating.visibility = View.VISIBLE
                holder.tvRating.text = "★ ${item.progressRating}"
            } else {
                holder.tvRating.visibility = View.GONE
            }
        } else {
            holder.tvStatus.text = "Absent"
            holder.tvStatus.setBackgroundResource(R.drawable.badge_absent)
            holder.tvRating.visibility = View.GONE
        }
    }

    fun updateData(newItems: List<Reportable>) {
        this.items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount() = items.size
}
