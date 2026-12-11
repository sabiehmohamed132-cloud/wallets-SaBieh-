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
            com.example.data.model.ChecklistItem("مهمة 1", 150.0, false),
            com.example.data.model.ChecklistItem("مهمة 2", 0.0, true)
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

    @Test
    fun `custom wage config calculates pay accurately`() {
        val cfg = com.example.data.model.WageConfig(
            day = 400.0,
            hrs = 8.0,
            otRate = 60.0,
            blkH = 0.0,
            blk = 0.0,
            cur = "ريال"
        )
        val calc = WorkCalculator.calculate(
            WorkRecordEntity("4", "2026-12-10", "08:00", "18:00", 0.0, 0.0, "", ""),
            cfg = cfg
        )
        assertEquals(600, calc.totalMinutes)
        assertEquals(120, calc.extraMinutes)
        assertEquals(520.0, calc.pay, 0.01)
    }

    @Test
    fun `extract checklist amounts parses arabic digits and done markers`() {
        val input = listOf(
            com.example.data.model.ChecklistItem("إيجار ١٥٠٠ [v]", 0.0, false),
            com.example.data.model.ChecklistItem("مواصلات 45.5", 0.0, false),
            com.example.data.model.ChecklistItem("   ---   ", 0.0, false)
        )
        val extracted = WorkCalculator.extractChecklistAmounts(input)
        assertEquals(2, extracted.size)
        assertEquals("إيجار", extracted[0].text)
        assertEquals(1500.0, extracted[0].amount, 0.01)
        assertEquals(true, extracted[0].done)
        assertEquals("مواصلات", extracted[1].text)
        assertEquals(45.5, extracted[1].amount, 0.01)
        assertEquals(false, extracted[1].done)
    }
}
