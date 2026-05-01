package com.founda.attendance.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.founda.attendance.data.db.entities.Attendance
import com.founda.attendance.data.db.entities.Student
import com.founda.attendance.data.db.entities.Volunteer
import com.founda.attendance.data.db.entities.VolunteerAttendance
import com.founda.attendance.data.model.AttendanceWithStudent
import com.founda.attendance.data.model.AttendanceWithVolunteer

@Dao
interface AttendanceDao {

    // ─── Student Operations ───────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Query("DELETE FROM students WHERE studentId = :studentId")
    suspend fun deleteStudent(studentId: Long)

    @Query("SELECT * FROM students ORDER BY name ASC")
    suspend fun getAllStudents(): List<Student>

    // ─── Attendance Operations ────────────────────────────────────────────────────

    /** Bulk-inserts today's attendance records. Uses REPLACE to allow re-submission. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(records: List<Attendance>)

    // ─── Reporting Queries ────────────────────────────────────────────────────────

    /**
     * Day-wise: fetch all records for an exact date (e.g., "2024-03-15").
     */
    @Query("""
        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        FROM attendance a
        INNER JOIN students s ON a.studentId = s.studentId
        WHERE a.date = :date
        ORDER BY s.name ASC
    """)
    suspend fun getAttendanceByDate(date: String): List<AttendanceWithStudent>

    /**
     * Month-wise: pass a LIKE pattern such as "2024-03-%" to fetch all records in March 2024.
     */
    @Query("""
        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        FROM attendance a
        INNER JOIN students s ON a.studentId = s.studentId
        WHERE a.date LIKE :monthPattern
        ORDER BY a.date ASC, s.name ASC
    """)
    suspend fun getAttendanceByMonth(monthPattern: String): List<AttendanceWithStudent>

    /**
     * Custom range: pass ISO dates "2024-03-01" to "2024-03-31" inclusive.
     */
    @Query("""
        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        FROM attendance a
        INNER JOIN students s ON a.studentId = s.studentId
        WHERE a.date BETWEEN :startDate AND :endDate
        ORDER BY a.date ASC, s.name ASC
    """)
    suspend fun getAttendanceByRange(
        startDate: String,
        endDate: String
    ): List<AttendanceWithStudent>

    // ─── Volunteer Operations ─────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolunteer(volunteer: Volunteer): Long

    @Query("DELETE FROM volunteers WHERE volunteerId = :volunteerId")
    suspend fun deleteVolunteer(volunteerId: Long)

    @Query("SELECT * FROM volunteers ORDER BY name ASC")
    suspend fun getAllVolunteers(): List<Volunteer>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolunteerAttendanceList(records: List<VolunteerAttendance>)

    @Query("""
        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        FROM volunteer_attendance a
        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        WHERE a.date = :date
        ORDER BY v.name ASC
    """)
    suspend fun getVolunteerAttendanceByDate(date: String): List<AttendanceWithVolunteer>

    @Query("""
        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        FROM volunteer_attendance a
        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        WHERE a.date LIKE :monthPattern
        ORDER BY a.date ASC, v.name ASC
    """)
    suspend fun getVolunteerAttendanceByMonth(monthPattern: String): List<AttendanceWithVolunteer>

    @Query("""
        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        FROM volunteer_attendance a
        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        WHERE a.date BETWEEN :startDate AND :endDate
        ORDER BY a.date ASC, v.name ASC
    """)
    suspend fun getVolunteerAttendanceByRange(
        startDate: String,
        endDate: String
    ): List<AttendanceWithVolunteer>

    // ─── Statistics Operations ────────────────────────────────────────────────────

    @Query("SELECT COUNT(*) FROM students")
    suspend fun getStudentCount(): Int

    @Query("SELECT COUNT(*) FROM volunteers")
    suspend fun getVolunteerCount(): Int

    @Query("SELECT COUNT(*) FROM attendance")
    suspend fun getStudentAttendanceRecordCount(): Int

    @Query("SELECT COUNT(*) FROM volunteer_attendance")
    suspend fun getVolunteerAttendanceRecordCount(): Int

    // ─── Full History Queries ─────────────────────────────────────────────────────

    /** Returns every student attendance record, newest date first. */
    @Query("""
        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        FROM attendance a
        INNER JOIN students s ON a.studentId = s.studentId
        ORDER BY a.date DESC, s.name ASC
    """)
    suspend fun getAllStudentHistory(): List<AttendanceWithStudent>

    /** Returns every volunteer attendance record, newest date first. */
    @Query("""
        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        FROM volunteer_attendance a
        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        ORDER BY a.date DESC, v.name ASC
    """)
    suspend fun getAllVolunteerHistory(): List<AttendanceWithVolunteer>
}

