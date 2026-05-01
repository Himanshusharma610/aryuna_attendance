package com.founda.attendance.ui.attendance

/**
 * Mutable state holder per row in the RecyclerView.
 * This is used for both Students and Volunteers.
 */
data class AttendanceItem(
    val id: Long, // Generic ID (studentId or volunteerId)
    val name: String,
    var isPresent: Boolean = false,
    var progressRating: Int = 0
)
