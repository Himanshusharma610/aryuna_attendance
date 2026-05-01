package com.founda.attendance.util

import com.founda.attendance.data.model.Reportable
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import java.io.ByteArrayOutputStream

/**
 * Generates XLS reports from a list of Reportable records.
 * Uses Apache POI (HSSFWorkbook) to be safely compatible with Android.
 */
object ExcelExporter {

    /**
     * @param records     The filtered attendance data to export.
     * @param sheetTitle  Used as both the sheet name and the report title row.
     * @param modeLabel   Label to use for the ID column (e.g. "Student" or "Volunteer")
     * @return  In-memory ByteArray of the .xlsx file.
     */
    fun generateXlsx(records: List<Reportable>, sheetTitle: String, modeLabel: String = "ID"): ByteArray {
        val workbook: Workbook = HSSFWorkbook()

        // Sheet name has a 31-character limit in Excel
        val sheet = workbook.createSheet(sheetTitle.take(31))

        // ── Styles ────────────────────────────────────────────────────────────────
        val headerStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.INDIGO.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            val font = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 11
            }
            setFont(font)
        }

        val evenRowStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.LIGHT_CORNFLOWER_BLUE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
        }

        val presentStyle = workbook.createCellStyle().apply {
            val font = workbook.createFont().apply {
                color = IndexedColors.GREEN.index
                bold = true
            }
            setFont(font)
        }

        val absentStyle = workbook.createCellStyle().apply {
            val font = workbook.createFont().apply {
                color = IndexedColors.RED.index
            }
            setFont(font)
        }

        // ── Header Row ────────────────────────────────────────────────────────────
        val headers = listOf("Date", "$modeLabel ID", "Name", "Status", "Rating (1-5)")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { col, title ->
            headerRow.createCell(col).apply {
                setCellValue(title)
                cellStyle = headerStyle
            }
        }

        // ── Data Rows ─────────────────────────────────────────────────────────────
        records.forEachIndexed { index, record ->
            val row = sheet.createRow(index + 1)
            val baseStyle = if (index % 2 == 0) evenRowStyle else null

            fun cell(colIndex: Int, value: String, style: org.apache.poi.ss.usermodel.CellStyle? = baseStyle) {
                row.createCell(colIndex).apply {
                    setCellValue(value)
                    if (style != null) cellStyle = style
                }
            }

            cell(0, DateUtils.displayFormat(record.date))
            cell(1, record.id.toString())
            cell(2, record.name)

            // Status cell gets coloured style
            row.createCell(3).apply {
                setCellValue(if (record.isPresent) "Present" else "Absent")
                cellStyle = if (record.isPresent) presentStyle else absentStyle
            }

            cell(4, if (record.isPresent) record.progressRating.toString() else "—")
        }

        // ── Auto-size Columns ─────────────────────────────────────────────────────
        try {
            headers.indices.forEach { col -> sheet.autoSizeColumn(col) }
        } catch (_: Throwable) {
            // autoSizeColumn can fail on some Android versions due to font measurement issues
            // and throw NoClassDefFoundError for java.awt.Color/Font.
            // If it fails, we keep fixed-width columns.
        }

        // ── Serialize ─────────────────────────────────────────────────────────────
        val outputStream = ByteArrayOutputStream()
        workbook.use { wb ->
            wb.write(outputStream)
        }
        return outputStream.toByteArray()
    }
}
