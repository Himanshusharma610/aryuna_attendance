package com.founda.attendance.ui.main

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.founda.attendance.R
import com.founda.attendance.data.db.AppDatabase
import com.founda.attendance.data.db.entities.Student
import com.founda.attendance.data.db.entities.Volunteer
import com.founda.attendance.databinding.ActivityMainBinding
import com.founda.attendance.ui.attendance.AttendanceActivity
import com.founda.attendance.ui.export.ExportBottomSheet
import com.founda.attendance.ui.history.HistoryAdapter
import com.founda.attendance.ui.records.SimpleRecordAdapter
import com.founda.attendance.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var historyAdapter: HistoryAdapter
    private var selectedHistoryDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // Force Light Mode for consistent premium look
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(this)

        setupNavigation()
        setupDashboardActions()
        setupRecyclerViews()
        setupHistoryActions()
        loadRecordsStats() // Initial load for record page
    }

    private fun setupHistoryActions() {
        binding.radioGroupHistoryType.setOnCheckedChangeListener { _, _ ->
            loadHistory()
        }

        binding.btnHistoryDatePicker.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                selectedHistoryDate = DateUtils.format(y, m, d)
                binding.btnHistoryDatePicker.text = "Date: ${DateUtils.displayFormat(selectedHistoryDate!!)}"
                binding.btnHistoryClearDate.visibility = View.VISIBLE
                loadHistory()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnHistoryClearDate.setOnClickListener {
            selectedHistoryDate = null
            binding.btnHistoryDatePicker.text = "Select Date (Show All)"
            binding.btnHistoryClearDate.visibility = View.GONE
            loadHistory()
        }
    }

    private fun setupRecyclerViews() {
        binding.rvRecordStudents.layoutManager = LinearLayoutManager(this)
        binding.rvRecordVolunteers.layoutManager = LinearLayoutManager(this)
        
        historyAdapter = HistoryAdapter(emptyList())
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = historyAdapter
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    binding.layoutDashboard.visibility = View.VISIBLE
                    binding.layoutRecords.visibility = View.GONE
                    binding.layoutHistory.visibility = View.GONE
                    true
                }
                R.id.nav_records -> {
                    binding.layoutDashboard.visibility = View.GONE
                    binding.layoutRecords.visibility = View.VISIBLE
                    binding.layoutHistory.visibility = View.GONE
                    loadRecordsStats()
                    true
                }
                R.id.nav_history -> {
                    binding.layoutDashboard.visibility = View.GONE
                    binding.layoutRecords.visibility = View.GONE
                    binding.layoutHistory.visibility = View.VISIBLE
                    loadHistory()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupDashboardActions() {
        // Students
        binding.btnAddStudent.setOnClickListener { showAddDialog(isStudent = true) }
        binding.btnMarkAttendance.setOnClickListener {
            val intent = Intent(this, AttendanceActivity::class.java).apply {
                putExtra(AttendanceActivity.EXTRA_MODE, AttendanceActivity.MODE_STUDENT)
            }
            startActivity(intent)
        }

        // Volunteers
        binding.btnAddVolunteer.setOnClickListener { showAddDialog(isStudent = false) }
        binding.btnMarkVolunteerAttendance.setOnClickListener {
            val intent = Intent(this, AttendanceActivity::class.java).apply {
                putExtra(AttendanceActivity.EXTRA_MODE, AttendanceActivity.MODE_VOLUNTEER)
            }
            startActivity(intent)
        }

        // Export
        binding.btnExportReports.setOnClickListener {
            ExportBottomSheet().show(supportFragmentManager, ExportBottomSheet.TAG)
        }
    }

    private fun loadRecordsStats() {
        lifecycleScope.launch {
            val (stats, students, volunteers) = withContext(Dispatchers.IO) {
                val dao = db.attendanceDao()
                val counts = arrayOf(
                    dao.getStudentCount(),
                    dao.getVolunteerCount(),
                    dao.getStudentAttendanceRecordCount(),
                    dao.getVolunteerAttendanceRecordCount()
                )
                val studentList = dao.getAllStudents().map { Pair(it.studentId, it.name) }
                val volunteerList = dao.getAllVolunteers().map { Pair(it.volunteerId, it.name) }
                
                Triple(counts, studentList, volunteerList)
            }

            binding.tvTotalStudents.text = stats[0].toString()
            binding.tvTotalVolunteers.text = stats[1].toString()
            binding.tvStudentAttendanceTotal.text = "Total attendance records: ${stats[2]}"
            binding.tvVolunteerAttendanceTotal.text = "Total attendance records: ${stats[3]}"

            // Populate Lists with delete capability
            binding.rvRecordStudents.adapter = SimpleRecordAdapter(students) { item ->
                showDeleteConfirmation(item, isStudent = true)
            }
            binding.rvRecordVolunteers.adapter = SimpleRecordAdapter(volunteers) { item ->
                showDeleteConfirmation(item, isStudent = false)
            }
        }
    }

    private fun loadHistory() {
        val isStudent = binding.radioHistoryStudents.isChecked
        val filterDate = selectedHistoryDate
        
        lifecycleScope.launch {
            val history = withContext(Dispatchers.IO) {
                if (isStudent) {
                    if (filterDate != null) {
                        db.attendanceDao().getAttendanceByDate(filterDate)
                    } else {
                        db.attendanceDao().getAllStudentHistory()
                    }
                } else {
                    if (filterDate != null) {
                        db.attendanceDao().getVolunteerAttendanceByDate(filterDate)
                    } else {
                        db.attendanceDao().getAllVolunteerHistory()
                    }
                }
            }
            historyAdapter.updateData(history)
        }
    }

    private fun showDeleteConfirmation(item: Pair<Long, String>, isStudent: Boolean) {
        val type = if (isStudent) "Student" else "Volunteer"
        AlertDialog.Builder(this)
            .setTitle("Delete $type?")
            .setMessage("Are you sure you want to delete '${item.second}'? This will also remove all their attendance records.")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        if (isStudent) {
                            db.attendanceDao().deleteStudent(item.first)
                        } else {
                            db.attendanceDao().deleteVolunteer(item.first)
                        }
                    }
                    Toast.makeText(this@MainActivity, "Deleted '${item.second}'", Toast.LENGTH_SHORT).show()
                    loadRecordsStats()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddDialog(isStudent: Boolean) {
        val title = if (isStudent) "Add New Student" else "Add New Volunteer"
        val label = if (isStudent) "student's" else "volunteer's"

        val dialogView = layoutInflater.inflate(R.layout.dialog_add_student, null)
        val etName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etStudentName)
        etName?.hint = if (isStudent) "Student Name" else "Volunteer Name"

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Enter the $label full name:")
            .setView(dialogView)
            .setPositiveButton("Save") { dialog, _ ->
                val name = etName?.text?.toString()?.trim() ?: ""
                if (name.isEmpty()) {
                    Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    val id = withContext(Dispatchers.IO) {
                        if (isStudent) {
                            db.attendanceDao().insertStudent(Student(name = name))
                        } else {
                            db.attendanceDao().insertVolunteer(Volunteer(name = name))
                        }
                    }
                    Toast.makeText(this@MainActivity, "'$name' added (ID: $id)", Toast.LENGTH_SHORT).show()
                    loadRecordsStats() // Update stats after adding
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
