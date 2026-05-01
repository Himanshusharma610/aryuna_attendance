package com.founda.attendance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LayoutButtonTest {

    @Test
    fun testButtonLayoutHeightsAndText() {
        val layoutFiles = listOf(
            "src/main/res/layout/activity_main.xml",
            "src/main/res/layout/activity_attendance.xml",
            "src/main/res/layout/bottom_sheet_export.xml"
        )

        val dbFactory = DocumentBuilderFactory.newInstance()
        val dBuilder = dbFactory.newDocumentBuilder()

        for (filePath in layoutFiles) {
            val file = File(filePath)
            if (!file.exists()) continue

            val doc = dBuilder.parse(file)
            doc.documentElement.normalize()

            val buttons = doc.getElementsByTagName("com.google.android.material.button.MaterialButton")
            for (i in 0 until buttons.length) {
                val button = buttons.item(i) as Element
                val id = button.getAttribute("android:id") ?: "unknown"
                
                // 1. Check layout_height
                val layoutHeight = button.getAttribute("android:layout_height")
                assertTrue("Button $id in $filePath should use wrap_content for height to prevent text clipping, but was $layoutHeight", 
                    layoutHeight == "wrap_content" || layoutHeight == "match_parent")

                // 2. Check that hardcoded texts are replaced with @string/ references 
                //    (or at least not hardcoded directly if we replaced them)
                val text = button.getAttribute("android:text")
                if (text.isNotEmpty()) {
                    assertTrue("Button $id in $filePath should use a string resource for text, but was $text", text.startsWith("@string/"))
                }
            }
        }
    }
}
