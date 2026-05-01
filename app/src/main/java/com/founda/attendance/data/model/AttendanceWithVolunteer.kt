package com.founda.attendance.data.model

/**
 * POJO for JOIN result between VolunteerAttendance and Volunteer.
 */
data class AttendanceWithVolunteer(
    val attendanceId: Long,
    val volunteerId: Long,
    override val name: String,
    override val date: String,
    override val isPresent: Boolean,
    override val progressRating: Int
) : Reportable {
    override val id: Long get() = volunteerId
}
