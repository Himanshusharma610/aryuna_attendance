package com.founda.attendance.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a student enrolled in the program.
 * Only the name is collected — the ID is auto-generated.
 */
@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true)
    val studentId: Long = 0,
    val name: String
)
