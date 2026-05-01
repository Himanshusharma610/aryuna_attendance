package com.founda.attendance

import com.founda.attendance.util.ExcelExporter
import com.founda.attendance.data.model.Reportable
import org.junit.Test
import java.util.Date

class ExcelTest {
    @Test
    fun testGenerate() {
        val list = emptyList<Reportable>()
        val bytes = ExcelExporter.generateXlsx(list, "Test", "ID")
        assert(bytes.isNotEmpty())
    }
}
