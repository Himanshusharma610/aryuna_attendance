package com.founda.attendance.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.founda.attendance.data.db.entities.Attendance
import com.founda.attendance.data.db.entities.Student
import com.founda.attendance.data.db.entities.Volunteer
import com.founda.attendance.data.db.entities.VolunteerAttendance

@Database(
    entities = [
        Student::class, 
        Attendance::class,
        Volunteer::class,
        VolunteerAttendance::class
    ],
    version = 2, // Incremented for new Volunteer entities
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "founda_attendance.db"
                )
                .fallbackToDestructiveMigration(dropAllTables = true) // Simpler for development
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
