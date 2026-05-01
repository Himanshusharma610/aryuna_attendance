package com.founda.attendance.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a volunteer participating in the system.
 */
@Entity(tableName = "volunteers")
data class Volunteer(
    @PrimaryKey(autoGenerate = true)
    val volunteerId: Long = 0,
    val name: String
)
