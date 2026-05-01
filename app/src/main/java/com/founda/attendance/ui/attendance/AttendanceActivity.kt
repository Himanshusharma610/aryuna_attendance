package com.founda.attendance.ui.attendance

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.founda.attendance.data.db.AppDatabase
import com.founda.attendance.data.db.entities.Attendance
import com.founda.attendance.data.db.entities.VolunteerAttendance
import com.founda.attendance.databinding.ActivityAttendanceBinding
import com.founda.attendance.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AttendanceActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MODE = "EXTRA_MODE"
        const val MODE_STUDENT = "STUDENT"
        const val MODE_VOLUNTEER = "VOLUNTEER"
    }

    private lateinit var binding: ActivityAttendanceBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: AttendanceAdapter
    private val attendanceItems = mutableListOf<AttendanceItem>()
    private var currentMode = MODE_STUDENT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAttendanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentMode = intent.getStringExtra(EXTRA_MODE) ?: MODE_STUDENT

        val todayDisplay = DateUtils.displayFormat(DateUtils.today())
        supportActionBar?.title = if (currentMode == MODE_STUDENT) "Student Attendance" else "Volunteer Attendance"
        supportActionBar?.subtitle = todayDisplay
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = AppDatabase.getInstance(this)
        adapter = AttendanceAdapter(attendanceItems)

        binding.rvStudents.layoutManager = LinearLayoutManager(this)
        binding.rvStudents.adapter = adapter

        loadData()
        binding.btnSubmitAttendance.setOnClickListener { submitAttendance() }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                if (currentMode == MODE_STUDENT) {
                    db.attendanceDao().getAllStudents().map { 
                        AttendanceItem(id = it.studentId, name = it.name) 
                    }
                } else {
                    db.attendanceDao().getAllVolunteers().map { 
                        AttendanceItem(id = it.volunteerId, name = it.name) 
                    }
                }
            }
            
            attendanceItems.clear()
            attendanceItems.addAll(items)
            adapter.notifyDataSetChanged()

            val isEmpty = items.isEmpty()
            binding.tvEmpty.text = if (currentMode == MODE_STUDENT) 
                "No students found. Add them from the dashboard." 
                else "No volunteers found. Add them from the dashboard."
            
            binding.tvEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvStudents.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun submitAttendance() {
        val today = DateUtils.today()
        val records = adapter.getAttendanceItems()

        if (records.isEmpty()) {
            Toast.makeText(this, "Nothing to save", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSubmitAttendance.isEnabled = false

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (currentMode == MODE_STUDENT) {
                    val attendanceRecords = records.map {
                        Attendance(
                            studentId = it.id,
                            date = today,
                            isPresent = it.isPresent,
                            progressRating = if (it.isPresent) it.progressRating else 0
                        )
                    }
                    db.attendanceDao().insertAttendanceList(attendanceRecords)
                } else {
                    val volunteerRecords = records.map {
                        VolunteerAttendance(
                            volunteerId = it.id,
                            date = today,
                            isPresent = it.isPresent,
                            progressRating = if (it.isPresent) it.progressRating else 0
                        )
                    }
                    db.attendanceDao().insertVolunteerAttendanceList(volunteerRecords)
                }
            }
            
            Toast.makeText(
                this@AttendanceActivity,
                "Attendance saved for ${DateUtils.displayFormat(today)}",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
