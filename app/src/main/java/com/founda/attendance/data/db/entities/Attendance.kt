package com.founda.attendance.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single daily attendance record for one student.
 *
 * @param studentId  Foreign key referencing Student.studentId (CASCADE delete).
 * @param date       Stored as "yyyy-MM-dd" for easy LIKE/BETWEEN queries.
 * @param isPresent  True if the student was present that day.
 * @param progressRating  1–5 star rating; always 0 when absent.
 */
@Entity(
    tableName = "attendance",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["studentId"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["studentId"]), Index(value = ["date"])]
)
data class Attendance(
    @PrimaryKey(autoGenerate = true)
    val attendanceId: Long = 0,
    val studentId: Long,
    val date: String,          // "yyyy-MM-dd"
    val isPresent: Boolean,
    val progressRating: Int = 0
)
