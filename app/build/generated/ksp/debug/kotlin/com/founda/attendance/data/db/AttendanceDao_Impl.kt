package com.founda.attendance.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.founda.attendance.`data`.db.entities.Attendance
import com.founda.attendance.`data`.db.entities.Student
import com.founda.attendance.`data`.db.entities.Volunteer
import com.founda.attendance.`data`.db.entities.VolunteerAttendance
import com.founda.attendance.`data`.model.AttendanceWithStudent
import com.founda.attendance.`data`.model.AttendanceWithVolunteer
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AttendanceDao_Impl(
  __db: RoomDatabase,
) : AttendanceDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfStudent: EntityInsertAdapter<Student>

  private val __insertAdapterOfAttendance: EntityInsertAdapter<Attendance>

  private val __insertAdapterOfVolunteer: EntityInsertAdapter<Volunteer>

  private val __insertAdapterOfVolunteerAttendance: EntityInsertAdapter<VolunteerAttendance>
  init {
    this.__db = __db
    this.__insertAdapterOfStudent = object : EntityInsertAdapter<Student>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `students` (`studentId`,`name`) VALUES (nullif(?, 0),?)"

      protected override fun bind(statement: SQLiteStatement, entity: Student) {
        statement.bindLong(1, entity.studentId)
        statement.bindText(2, entity.name)
      }
    }
    this.__insertAdapterOfAttendance = object : EntityInsertAdapter<Attendance>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `attendance` (`attendanceId`,`studentId`,`date`,`isPresent`,`progressRating`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Attendance) {
        statement.bindLong(1, entity.attendanceId)
        statement.bindLong(2, entity.studentId)
        statement.bindText(3, entity.date)
        val _tmp: Int = if (entity.isPresent) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindLong(5, entity.progressRating.toLong())
      }
    }
    this.__insertAdapterOfVolunteer = object : EntityInsertAdapter<Volunteer>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `volunteers` (`volunteerId`,`name`) VALUES (nullif(?, 0),?)"

      protected override fun bind(statement: SQLiteStatement, entity: Volunteer) {
        statement.bindLong(1, entity.volunteerId)
        statement.bindText(2, entity.name)
      }
    }
    this.__insertAdapterOfVolunteerAttendance = object : EntityInsertAdapter<VolunteerAttendance>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `volunteer_attendance` (`attendanceId`,`volunteerId`,`date`,`isPresent`,`progressRating`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: VolunteerAttendance) {
        statement.bindLong(1, entity.attendanceId)
        statement.bindLong(2, entity.volunteerId)
        statement.bindText(3, entity.date)
        val _tmp: Int = if (entity.isPresent) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindLong(5, entity.progressRating.toLong())
      }
    }
  }

  public override suspend fun insertStudent(student: Student): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfStudent.insertAndReturnId(_connection, student)
    _result
  }

  public override suspend fun insertAttendanceList(records: List<Attendance>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAttendance.insert(_connection, records)
  }

  public override suspend fun insertVolunteer(volunteer: Volunteer): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfVolunteer.insertAndReturnId(_connection, volunteer)
    _result
  }

  public override suspend fun insertVolunteerAttendanceList(records: List<VolunteerAttendance>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfVolunteerAttendance.insert(_connection, records)
  }

  public override suspend fun getAllStudents(): List<Student> {
    val _sql: String = "SELECT * FROM students ORDER BY name ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfStudentId: Int = getColumnIndexOrThrow(_stmt, "studentId")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _result: MutableList<Student> = mutableListOf()
        while (_stmt.step()) {
          val _item: Student
          val _tmpStudentId: Long
          _tmpStudentId = _stmt.getLong(_columnIndexOfStudentId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          _item = Student(_tmpStudentId,_tmpName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAttendanceByDate(date: String): List<AttendanceWithStudent> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        |        FROM attendance a
        |        INNER JOIN students s ON a.studentId = s.studentId
        |        WHERE a.date = ?
        |        ORDER BY s.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfStudentId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithStudent> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithStudent
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpStudentId: Long
          _tmpStudentId = _stmt.getLong(_columnIndexOfStudentId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithStudent(_tmpAttendanceId,_tmpStudentId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAttendanceByMonth(monthPattern: String): List<AttendanceWithStudent> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        |        FROM attendance a
        |        INNER JOIN students s ON a.studentId = s.studentId
        |        WHERE a.date LIKE ?
        |        ORDER BY a.date ASC, s.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthPattern)
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfStudentId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithStudent> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithStudent
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpStudentId: Long
          _tmpStudentId = _stmt.getLong(_columnIndexOfStudentId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithStudent(_tmpAttendanceId,_tmpStudentId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAttendanceByRange(startDate: String, endDate: String): List<AttendanceWithStudent> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        |        FROM attendance a
        |        INNER JOIN students s ON a.studentId = s.studentId
        |        WHERE a.date BETWEEN ? AND ?
        |        ORDER BY a.date ASC, s.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, startDate)
        _argIndex = 2
        _stmt.bindText(_argIndex, endDate)
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfStudentId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithStudent> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithStudent
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpStudentId: Long
          _tmpStudentId = _stmt.getLong(_columnIndexOfStudentId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithStudent(_tmpAttendanceId,_tmpStudentId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllVolunteers(): List<Volunteer> {
    val _sql: String = "SELECT * FROM volunteers ORDER BY name ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfVolunteerId: Int = getColumnIndexOrThrow(_stmt, "volunteerId")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _result: MutableList<Volunteer> = mutableListOf()
        while (_stmt.step()) {
          val _item: Volunteer
          val _tmpVolunteerId: Long
          _tmpVolunteerId = _stmt.getLong(_columnIndexOfVolunteerId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          _item = Volunteer(_tmpVolunteerId,_tmpName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getVolunteerAttendanceByDate(date: String): List<AttendanceWithVolunteer> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        |        FROM volunteer_attendance a
        |        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        |        WHERE a.date = ?
        |        ORDER BY v.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfVolunteerId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithVolunteer> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithVolunteer
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpVolunteerId: Long
          _tmpVolunteerId = _stmt.getLong(_columnIndexOfVolunteerId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithVolunteer(_tmpAttendanceId,_tmpVolunteerId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getVolunteerAttendanceByMonth(monthPattern: String): List<AttendanceWithVolunteer> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        |        FROM volunteer_attendance a
        |        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        |        WHERE a.date LIKE ?
        |        ORDER BY a.date ASC, v.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthPattern)
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfVolunteerId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithVolunteer> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithVolunteer
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpVolunteerId: Long
          _tmpVolunteerId = _stmt.getLong(_columnIndexOfVolunteerId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithVolunteer(_tmpAttendanceId,_tmpVolunteerId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getVolunteerAttendanceByRange(startDate: String, endDate: String): List<AttendanceWithVolunteer> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        |        FROM volunteer_attendance a
        |        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        |        WHERE a.date BETWEEN ? AND ?
        |        ORDER BY a.date ASC, v.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, startDate)
        _argIndex = 2
        _stmt.bindText(_argIndex, endDate)
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfVolunteerId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithVolunteer> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithVolunteer
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpVolunteerId: Long
          _tmpVolunteerId = _stmt.getLong(_columnIndexOfVolunteerId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithVolunteer(_tmpAttendanceId,_tmpVolunteerId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getStudentCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM students"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getVolunteerCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM volunteers"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getStudentAttendanceRecordCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM attendance"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getVolunteerAttendanceRecordCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM volunteer_attendance"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllStudentHistory(): List<AttendanceWithStudent> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.studentId, s.name, a.date, a.isPresent, a.progressRating
        |        FROM attendance a
        |        INNER JOIN students s ON a.studentId = s.studentId
        |        ORDER BY a.date DESC, s.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfStudentId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithStudent> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithStudent
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpStudentId: Long
          _tmpStudentId = _stmt.getLong(_columnIndexOfStudentId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithStudent(_tmpAttendanceId,_tmpStudentId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllVolunteerHistory(): List<AttendanceWithVolunteer> {
    val _sql: String = """
        |
        |        SELECT a.attendanceId, a.volunteerId, v.name, a.date, a.isPresent, a.progressRating
        |        FROM volunteer_attendance a
        |        INNER JOIN volunteers v ON a.volunteerId = v.volunteerId
        |        ORDER BY a.date DESC, v.name ASC
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfAttendanceId: Int = 0
        val _columnIndexOfVolunteerId: Int = 1
        val _columnIndexOfName: Int = 2
        val _columnIndexOfDate: Int = 3
        val _columnIndexOfIsPresent: Int = 4
        val _columnIndexOfProgressRating: Int = 5
        val _result: MutableList<AttendanceWithVolunteer> = mutableListOf()
        while (_stmt.step()) {
          val _item: AttendanceWithVolunteer
          val _tmpAttendanceId: Long
          _tmpAttendanceId = _stmt.getLong(_columnIndexOfAttendanceId)
          val _tmpVolunteerId: Long
          _tmpVolunteerId = _stmt.getLong(_columnIndexOfVolunteerId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpIsPresent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPresent).toInt()
          _tmpIsPresent = _tmp != 0
          val _tmpProgressRating: Int
          _tmpProgressRating = _stmt.getLong(_columnIndexOfProgressRating).toInt()
          _item = AttendanceWithVolunteer(_tmpAttendanceId,_tmpVolunteerId,_tmpName,_tmpDate,_tmpIsPresent,_tmpProgressRating)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteStudent(studentId: Long) {
    val _sql: String = "DELETE FROM students WHERE studentId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, studentId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteVolunteer(volunteerId: Long) {
    val _sql: String = "DELETE FROM volunteers WHERE volunteerId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, volunteerId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
