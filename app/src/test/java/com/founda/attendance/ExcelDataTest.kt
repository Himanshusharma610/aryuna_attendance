package com.founda.attendance

import com.founda.attendance.util.ExcelExporter
import com.founda.attendance.data.model.Reportable
import org.junit.Test
import java.util.Date

class ExcelDataTest {
    
    private class MockReportable(
        override val id: Long,
        override val name: String,
        override val date: String,
        override val isPresent: Boolean,
        override val progressRating: Int
    ) : Reportable

    @Test
    fun testGenerateWithData() {
        val list = listOf(
            MockReportable(1, "John Doe", "2023-10-27", true, 5),
            MockReportable(2, "Jane Smith", "2023-10-27", false, 0)
        )
        val bytes = ExcelExporter.generateXlsx(list, "Attendance Report", "Student")
        assert(bytes.isNotEmpty())
        // Since it's a binary XLS, we can't easily check content without parsing it back,
        // but checking for non-empty output is a good start.
    }

    @Test
    fun testLongSheetTitle() {
        val list = emptyList<Reportable>()
        val longTitle = "A very long sheet title that exceeds thirty one characters"
        val bytes = ExcelExporter.generateXlsx(list, longTitle, "ID")
        assert(bytes.isNotEmpty())
    }
}
