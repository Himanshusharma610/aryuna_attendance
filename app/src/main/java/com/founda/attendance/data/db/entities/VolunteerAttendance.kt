package com.founda.attendance.data.db.entities

import androidx.room.*

/**
 * Represents a single daily attendance record for one volunteer.
 */
@Entity(
    tableName = "volunteer_attendance",
    foreignKeys = [
        ForeignKey(
            entity = Volunteer::class,
            parentColumns = ["volunteerId"],
            childColumns = ["volunteerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["volunteerId"]), Index(value = ["date"])]
)
data class VolunteerAttendance(
    @PrimaryKey(autoGenerate = true)
    val attendanceId: Long = 0,
    val volunteerId: Long,
    val date: String,          // "yyyy-MM-dd"
    val isPresent: Boolean,
    val progressRating: Int = 0
)
