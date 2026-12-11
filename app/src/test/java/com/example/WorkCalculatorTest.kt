package com.example

import com.example.data.model.WorkCalculator
import com.example.data.model.WorkRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WorkCalculatorTest {

    @Test
    fun `regular 9 hour shift pays 300`() {
        val calc = WorkCalculator.calculate(
            WorkRecordEntity("1", "2026-12-10", "08:30", "17:30", 0.0, 0.0, "", "")
        )
        assertEquals(540, calc.totalMinutes)
        assertEquals(0, calc.extraMinutes)
        assertEquals(300.0, calc.pay, 0.01)
    }

    @Test
    fun `second period 6_5 hours overtime pays 600 total`() {
        val calc = WorkCalculator.calculate(
            WorkRecordEntity("2", "2026-12-10", "08:30", "00:00", 0.0, 0.0, "", "")
        )
        assertEquals(930, calc.totalMinutes)
        assertEquals(390, calc.extraMinutes)
        assertEquals(600.0, calc.pay, 0.01)
    }

    @Test
    fun `one hour overtime pays 346`() {
        val calc = WorkCalculator.calculate(
            WorkRecordEntity("3", "2026-12-10", "08:30", "18:30", 0.0, 0.0, "", "")
        )
        assertEquals(600, calc.totalMinutes)
        assertEquals(60, calc.extraMinutes)
        assertEquals(346.0, calc.pay, 0.01)
    }

    @Test
    fun `egyptian work week starts saturday and ends friday`() {
        // 2026-12-10 is Thursday
        val (start, end) = WorkCalculator.weekRange("2026-12-10")
        assertEquals("2026-12-05", start) // Saturday
        assertEquals("2026-12-11", end)   // Friday
    }

    @Test
    fun `note checklist serialization and plain text preview work`() {
        val items = listOf(
            com.example.data.model.ChecklistItem("مهمة 1", false),
            com.example.data.model.ChecklistItem("مهمة 2", true)
        )
        val json = WorkCalculator.serializeChecklistItems(items)
        val parsed = WorkCalculator.parseChecklistItems(json)
        assertEquals(items, parsed)

        val textNote = com.example.data.model.NoteEntity(
            id = "n1",
            title = "عنوان",
            type = "text",
            html = "<b>سطر أول</b><br>سطر ثاني",
            itemsJson = "[]",
            color = "#1b2838",
            pin = false,
            ts = 1700000000000L
        )
        assertEquals("سطر أول\nسطر ثاني", WorkCalculator.notePlainText(textNote))
    }
}
