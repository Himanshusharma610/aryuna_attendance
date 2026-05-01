package com.founda.attendance.ui.export

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.founda.attendance.R
import com.founda.attendance.data.db.AppDatabase
import com.founda.attendance.data.model.Reportable
import com.founda.attendance.databinding.BottomSheetExportBinding
import com.founda.attendance.util.DateUtils
import com.founda.attendance.util.ExcelExporter
import com.founda.attendance.util.PdfExporter
import com.founda.attendance.util.StorageHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ExportBottomSheet : BottomSheetDialogFragment() {

    companion object {
        const val TAG = "ExportBottomSheet"
    }

    private var _binding: BottomSheetExportBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase

    private var selectedDayDate = DateUtils.today()
    private var selectedMonthYear = Calendar.getInstance().get(Calendar.YEAR)
    private var selectedMonthMonth = Calendar.getInstance().get(Calendar.MONTH)
    private var rangeStart = DateUtils.today()
    private var rangeEnd = DateUtils.today()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetExportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getInstance(requireContext())

        showPanel(binding.panelDay)
        updateDayLabel()
        updateMonthLabel()

        binding.radioGroupMode.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioDayWise    -> showPanel(binding.panelDay)
                R.id.radioMonthWise  -> showPanel(binding.panelMonth)
                R.id.radioCustomRange -> showPanel(binding.panelRange)
            }
        }

        binding.btnPickDay.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                selectedDayDate = DateUtils.format(y, m, d)
                updateDayLabel()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnPickMonth.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, _ ->
                selectedMonthYear = y
                selectedMonthMonth = m
                updateMonthLabel()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1).show()
        }

        binding.btnPickRangeStart.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                rangeStart = DateUtils.format(y, m, d)
                binding.tvRangeStart.text = "From: ${DateUtils.displayFormat(rangeStart)}"
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnPickRangeEnd.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                rangeEnd = DateUtils.format(y, m, d)
                binding.tvRangeEnd.text = "To: ${DateUtils.displayFormat(rangeEnd)}"
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnExport.setOnClickListener { exportData(isPdf = false) }
        binding.btnExportPdf.setOnClickListener { exportData(isPdf = true) }
    }

    private fun showPanel(activePanel: View) {
        listOf(binding.panelDay, binding.panelMonth, binding.panelRange).forEach { it.visibility = View.GONE }
        activePanel.visibility = View.VISIBLE
    }

    private fun updateDayLabel() {
        binding.tvSelectedDay.text = DateUtils.displayFormat(selectedDayDate)
    }

    private fun updateMonthLabel() {
        val cal = Calendar.getInstance().apply { set(selectedMonthYear, selectedMonthMonth, 1) }
        val fmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        binding.tvSelectedMonth.text = fmt.format(cal.time)
    }

    private fun exportData(isPdf: Boolean) {
        setLoadingState(true)
        val isStudent = binding.radioGroupParticipant.checkedRadioButtonId == R.id.radioStudent
        val modeLabel = if (isStudent) "Student" else "Volunteer"

        lifecycleScope.launch {
            try {
                // 1. Fetch Records
                val records: List<Reportable> = withContext(Dispatchers.IO) {
                    if (isStudent) {
                        when (binding.radioGroupMode.checkedRadioButtonId) {
                            R.id.radioDayWise    -> db.attendanceDao().getAttendanceByDate(selectedDayDate)
                            R.id.radioMonthWise  -> db.attendanceDao().getAttendanceByMonth(DateUtils.monthPattern(selectedMonthYear, selectedMonthMonth))
                            else                 -> db.attendanceDao().getAttendanceByRange(rangeStart, rangeEnd)
                        }
                    } else {
                        when (binding.radioGroupMode.checkedRadioButtonId) {
                            R.id.radioDayWise    -> db.attendanceDao().getVolunteerAttendanceByDate(selectedDayDate)
                            R.id.radioMonthWise  -> db.attendanceDao().getVolunteerAttendanceByMonth(DateUtils.monthPattern(selectedMonthYear, selectedMonthMonth))
                            else                 -> db.attendanceDao().getVolunteerAttendanceByRange(rangeStart, rangeEnd)
                        }
                    }
                }

                if (records.isEmpty()) {
                    setLoadingState(false)
                    Toast.makeText(requireContext(), "No records found for this selection.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // 2. Prepare Meta
                val titleSuffix = when (binding.radioGroupMode.checkedRadioButtonId) {
                    R.id.radioDayWise   -> selectedDayDate
                    R.id.radioMonthWise -> String.format(Locale.US, "%d_%02d", selectedMonthYear, selectedMonthMonth + 1)
                    else                -> "Range_${rangeStart}_to_$rangeEnd"
                }
                val extension = if (isPdf) ".pdf" else ".xls"
                val fileName = "${modeLabel}_Attendance_$titleSuffix$extension"


                // 3. Generate Bytes
                val bytes = withContext(Dispatchers.IO) {
                    if (isPdf) {
                        PdfExporter.generatePdf(records, "${modeLabel} Attendance Report", modeLabel)
                    } else {
                        ExcelExporter.generateXlsx(records, "${modeLabel}_Attendance", modeLabel)
                    }
                }

                // 4. Create Shareable File and also save to Downloads
                val shareUri = withContext(Dispatchers.IO) {
                    // Always save to Downloads as well
                    StorageHelper.saveToDownloads(requireContext(), fileName, bytes)
                    // Create URI for sharing
                    StorageHelper.createShareableUri(requireContext(), fileName, bytes)
                }

                setLoadingState(false)
                if (shareUri != null) {
                    shareFile(shareUri, fileName, isPdf)
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed to generate shareable file.", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Throwable) {
                Log.e("ExportError", "Export failed", e)
                setLoadingState(false)
                Toast.makeText(requireContext(), "App Error: ${e.message ?: "Unknown crash"}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun shareFile(uri: Uri, fileName: String, isPdf: Boolean) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = if (isPdf) "application/pdf" else "application/vnd.ms-excel"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Attendance Report: $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Attendance Report via..."))
    }

    private fun setLoadingState(loading: Boolean) {
        binding.btnExport.isEnabled = !loading
        binding.btnExportPdf.isEnabled = !loading
        binding.progressExport.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
