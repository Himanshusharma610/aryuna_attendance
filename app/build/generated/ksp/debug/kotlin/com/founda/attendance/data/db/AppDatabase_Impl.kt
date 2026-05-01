package com.founda.attendance.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _attendanceDao: Lazy<AttendanceDao> = lazy {
    AttendanceDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2, "47491452358f248db23c911c34be04ee", "747150e7a56c1880014e2363704632a1") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `students` (`studentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `attendance` (`attendanceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `studentId` INTEGER NOT NULL, `date` TEXT NOT NULL, `isPresent` INTEGER NOT NULL, `progressRating` INTEGER NOT NULL, FOREIGN KEY(`studentId`) REFERENCES `students`(`studentId`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_studentId` ON `attendance` (`studentId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_date` ON `attendance` (`date`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `volunteers` (`volunteerId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `volunteer_attendance` (`attendanceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `volunteerId` INTEGER NOT NULL, `date` TEXT NOT NULL, `isPresent` INTEGER NOT NULL, `progressRating` INTEGER NOT NULL, FOREIGN KEY(`volunteerId`) REFERENCES `volunteers`(`volunteerId`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_volunteer_attendance_volunteerId` ON `volunteer_attendance` (`volunteerId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_volunteer_attendance_date` ON `volunteer_attendance` (`date`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '47491452358f248db23c911c34be04ee')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `students`")
        connection.execSQL("DROP TABLE IF EXISTS `attendance`")
        connection.execSQL("DROP TABLE IF EXISTS `volunteers`")
        connection.execSQL("DROP TABLE IF EXISTS `volunteer_attendance`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsStudents: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStudents.put("studentId", TableInfo.Column("studentId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudents.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStudents: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStudents: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoStudents: TableInfo = TableInfo("students", _columnsStudents, _foreignKeysStudents, _indicesStudents)
        val _existingStudents: TableInfo = read(connection, "students")
        if (!_infoStudents.equals(_existingStudents)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |students(com.founda.attendance.data.db.entities.Student).
              | Expected:
              |""".trimMargin() + _infoStudents + """
              |
              | Found:
              |""".trimMargin() + _existingStudents)
        }
        val _columnsAttendance: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAttendance.put("attendanceId", TableInfo.Column("attendanceId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttendance.put("studentId", TableInfo.Column("studentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttendance.put("date", TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttendance.put("isPresent", TableInfo.Column("isPresent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttendance.put("progressRating", TableInfo.Column("progressRating", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAttendance: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysAttendance.add(TableInfo.ForeignKey("students", "CASCADE", "NO ACTION", listOf("studentId"), listOf("studentId")))
        val _indicesAttendance: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesAttendance.add(TableInfo.Index("index_attendance_studentId", false, listOf("studentId"), listOf("ASC")))
        _indicesAttendance.add(TableInfo.Index("index_attendance_date", false, listOf("date"), listOf("ASC")))
        val _infoAttendance: TableInfo = TableInfo("attendance", _columnsAttendance, _foreignKeysAttendance, _indicesAttendance)
        val _existingAttendance: TableInfo = read(connection, "attendance")
        if (!_infoAttendance.equals(_existingAttendance)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |attendance(com.founda.attendance.data.db.entities.Attendance).
              | Expected:
              |""".trimMargin() + _infoAttendance + """
              |
              | Found:
              |""".trimMargin() + _existingAttendance)
        }
        val _columnsVolunteers: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsVolunteers.put("volunteerId", TableInfo.Column("volunteerId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVolunteers.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysVolunteers: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesVolunteers: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoVolunteers: TableInfo = TableInfo("volunteers", _columnsVolunteers, _foreignKeysVolunteers, _indicesVolunteers)
        val _existingVolunteers: TableInfo = read(connection, "volunteers")
        if (!_infoVolunteers.equals(_existingVolunteers)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |volunteers(com.founda.attendance.data.db.entities.Volunteer).
              | Expected:
              |""".trimMargin() + _infoVolunteers + """
              |
              | Found:
              |""".trimMargin() + _existingVolunteers)
        }
        val _columnsVolunteerAttendance: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsVolunteerAttendance.put("attendanceId", TableInfo.Column("attendanceId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVolunteerAttendance.put("volunteerId", TableInfo.Column("volunteerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVolunteerAttendance.put("date", TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVolunteerAttendance.put("isPresent", TableInfo.Column("isPresent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVolunteerAttendance.put("progressRating", TableInfo.Column("progressRating", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysVolunteerAttendance: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysVolunteerAttendance.add(TableInfo.ForeignKey("volunteers", "CASCADE", "NO ACTION", listOf("volunteerId"), listOf("volunteerId")))
        val _indicesVolunteerAttendance: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesVolunteerAttendance.add(TableInfo.Index("index_volunteer_attendance_volunteerId", false, listOf("volunteerId"), listOf("ASC")))
        _indicesVolunteerAttendance.add(TableInfo.Index("index_volunteer_attendance_date", false, listOf("date"), listOf("ASC")))
        val _infoVolunteerAttendance: TableInfo = TableInfo("volunteer_attendance", _columnsVolunteerAttendance, _foreignKeysVolunteerAttendance, _indicesVolunteerAttendance)
        val _existingVolunteerAttendance: TableInfo = read(connection, "volunteer_attendance")
        if (!_infoVolunteerAttendance.equals(_existingVolunteerAttendance)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |volunteer_attendance(com.founda.attendance.data.db.entities.VolunteerAttendance).
              | Expected:
              |""".trimMargin() + _infoVolunteerAttendance + """
              |
              | Found:
              |""".trimMargin() + _existingVolunteerAttendance)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "students", "attendance", "volunteers", "volunteer_attendance")
  }

  public override fun clearAllTables() {
    super.performClear(true, "students", "attendance", "volunteers", "volunteer_attendance")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(AttendanceDao::class, AttendanceDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun attendanceDao(): AttendanceDao = _attendanceDao.value
}
