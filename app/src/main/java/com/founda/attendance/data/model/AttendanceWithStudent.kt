package com.founda.attendance.data.model

/**
 * POJO for JOIN result between Attendance and Student.
 */
data class AttendanceWithStudent(
    val attendanceId: Long,
    val studentId: Long,
    override val name: String,
    override val date: String,
    override val isPresent: Boolean,
    override val progressRating: Int
) : Reportable {
    override val id: Long get() = studentId
}
