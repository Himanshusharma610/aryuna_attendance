package com.founda.attendance.ui.attendance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.founda.attendance.R

/**
 * RecyclerView adapter for the attendance marking screen.
 *
 * Recycling-safe design:
 *  1. All listeners are cleared (set to null) BEFORE binding state.
 *  2. State is applied to the view.
 *  3. Listeners are re-attached AFTER state is set.
 * This prevents stale listener callbacks firing during a rebind.
 */
class AttendanceAdapter(
    private val items: MutableList<AttendanceItem>
) : RecyclerView.Adapter<AttendanceAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView     = itemView.findViewById(R.id.tvStudentName)
        val cbPresent: CheckBox  = itemView.findViewById(R.id.cbPresent)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBarProgress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // ── 1. Display name with ID ────────────────────────────────────────────
        holder.tvName.text = "${item.name} (ID: ${item.id})"

        // ── 2. Detach all listeners before setting UI state ────────────────────
        //    This is the KEY to preventing recycling bugs:
        //    If we set state FIRST, the old listener fires on a wrong item.
        holder.cbPresent.setOnCheckedChangeListener(null)
        holder.ratingBar.setOnRatingBarChangeListener(null)

        // ── 3. Apply persisted state ───────────────────────────────────────────
        holder.cbPresent.isChecked = item.isPresent

        if (item.isPresent) {
            holder.ratingBar.visibility = View.VISIBLE
            holder.ratingBar.rating     = item.progressRating.toFloat()
        } else {
            holder.ratingBar.visibility = View.GONE
            holder.ratingBar.rating     = 0f
        }

        // ── 4. Re-attach listeners ─────────────────────────────────────────────
        holder.cbPresent.setOnCheckedChangeListener { _, isChecked ->
            item.isPresent = isChecked
            if (isChecked) {
                holder.ratingBar.visibility = View.VISIBLE
            } else {
                // Hide RatingBar AND reset both the view and the data model
                holder.ratingBar.rating     = 0f
                holder.ratingBar.visibility = View.GONE
                item.progressRating         = 0
            }
        }

        holder.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            // stepSize=1.0 guarantees rating is a whole number
            item.progressRating = rating.toInt()
        }
    }

    override fun getItemCount(): Int = items.size

    /** Called by AttendanceActivity to collect all row states before saving. */
    fun getAttendanceItems(): List<AttendanceItem> = items.toList()
}
