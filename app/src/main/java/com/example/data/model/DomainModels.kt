package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Entity(tableName = "work_records")
data class WorkRecordEntity(
    @PrimaryKey val id: String,
    val date: String,
    val start: String,
    val end: String,
    val expenses: Double,
    val advance: Double,
    val expenseNote: String,
    val note: String
)

@Entity(tableName = "money_transactions")
data class MoneyTxEntity(
    @PrimaryKey val id: String,
    val type: String, // "in" or "out"
    val date: String,
    val amount: Double,
    val category: String,
    val note: String
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val amount: Double,
    val dayOfMonth: Int,
    val paidMonthKey: String? = null
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey val id: String,
    val dir: String, // "owe" or "due"
    val who: String,
    val total: Double,
    val dueDate: String,
    val note: String,
    val paymentsJson: String
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String, // "text" or "list"
    val html: String,
    val itemsJson: String,
    val color: String,
    val pin: Boolean,
    val ts: Long
)

data class WageConfig(
    val day: Double = 300.0,
    val hrs: Double = 9.0,
    val otRate: Double = 46.0,
    val blkH: Double = 6.5,
    val blk: Double = 300.0,
    val cur: String = "ج"
)

data class ChecklistItem(
    val text: String,
    val amount: Double = 0.0,
    val done: Boolean = false
)

data class NoteDisplay(
    val note: NoteEntity,
    val items: List<ChecklistItem>,
    val plainPreview: String,
    val formattedTime: String,
    val totalAmount: Double = 0.0,
    val doneAmount: Double = 0.0,
    val remainingAmount: Double = 0.0
)

data class DebtPayment(
    val date: String,
    val amount: Double
)

data class CalculatedWorkRecord(
    val record: WorkRecordEntity,
    val totalMinutes: Int,
    val regularMinutes: Int,
    val extraMinutes: Int,
    val pay: Double
) {
    val totalOutgo: Double get() = record.expenses + record.advance
}

data class ReminderStatus(
    val reminder: ReminderEntity,
    val nextDueDate: String,
    val daysDiff: Int
)

data class DebtDisplay(
    val debt: DebtEntity,
    val payments: List<DebtPayment>,
    val paidAmount: Double,
    val remainingAmount: Double,
    val progress: Float,
    val isPaidOff: Boolean,
    val dueDaysDiff: Int?
)

enum class ReportPeriod(val label: String) {
    WEEK("أسبوعي"),
    MONTH("شهري"),
    YEAR("سنوي")
}

object AppConstants {
    val EXPENSE_CATEGORIES = listOf(
        "أكل وشرب",
        "مواصلات",
        "إيجار",
        "فواتير",
        "موبايل وإنترنت",
        "صحة وعلاج",
        "ملابس",
        "ترفيه",
        "تعليم",
        "أسرة",
        "أقساط وديون",
        "أخرى"
    )

    val INCOME_CATEGORIES = listOf(
        "شغل إضافي",
        "بيع",
        "هدية",
        "تحويل",
        "أخرى"
    )

    val NOTE_COLORS = listOf(
        "#1b2838",
        "#3a2a14",
        "#14332b",
        "#142c3a",
        "#35192a",
        "#3a1a1a",
        "#2f2f14"
    )

    private val ARABIC_DAYS = listOf(
        "الأحد",
        "الاثنين",
        "الثلاثاء",
        "الأربعاء",
        "الخميس",
        "الجمعة",
        "السبت"
    )

    fun dayNameFromCalendarDayOfWeek(dayOfWeek: Int): String {
        val index = (dayOfWeek - Calendar.SUNDAY).coerceIn(0, 6)
        return ARABIC_DAYS[index]
    }
}

object WorkCalculator {
    private fun parseTimeMinutes(time: String): Int {
        val parts = time.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }

    fun calculate(record: WorkRecordEntity, cfg: WageConfig = WageConfig()): CalculatedWorkRecord {
        val startMin = parseTimeMinutes(record.start)
        var endMin = parseTimeMinutes(record.end)
        if (endMin < startMin) {
            endMin += 1440
        }
        val total = max(0, endMin - startMin)
        val regularMinutesLimit = (cfg.hrs * 60.0).roundToInt().coerceAtLeast(1)
        val regular = min(total, regularMinutesLimit)
        val extra = max(0, total - regularMinutesLimit)
        val base = if (regular >= regularMinutesLimit) {
            cfg.day
        } else {
            (regular.toDouble() / regularMinutesLimit) * cfg.day
        }
        val blkMin = (cfg.blkH * 60.0).roundToInt()
        val overtime = if (cfg.blkH > 0.0 && extra >= blkMin) {
            cfg.blk
        } else {
            (extra / 60.0) * cfg.otRate
        }
        return CalculatedWorkRecord(
            record = record,
            totalMinutes = total,
            regularMinutes = regular,
            extraMinutes = extra,
            pay = base + overtime
        )
    }

    fun formatMoney(amount: Double, currency: String = "ج"): String {
        val cur = currency.ifBlank { "ج" }
        return String.format(Locale.US, "%,.2f %s", amount, cur)
    }

    fun formatCompactNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f", value)
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun formatHours(minutes: Int): String {
        return String.format(Locale.US, "%.2f", minutes / 60.0)
    }

    fun todayDate(): String {
        val cal = Calendar.getInstance()
        return formatYmd(cal)
    }

    fun formatYmd(cal: Calendar): String {
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun parseYmd(dateStr: String): Calendar? {
        if (dateStr.length < 10) return null
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val d = sdf.parse(dateStr.take(10)) ?: return null
            Calendar.getInstance().apply {
                time = d
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun arabicDayName(dateStr: String): String {
        val cal = parseYmd(dateStr) ?: return ""
        return AppConstants.dayNameFromCalendarDayOfWeek(cal.get(Calendar.DAY_OF_WEEK))
    }

    /**
     * Egyptian work week: Saturday -> Friday, matching PWA (d.getDay()+1)%7.
     */
    fun weekRange(dateStr: String): Pair<String, String> {
        val cal = parseYmd(dateStr) ?: Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Calendar.DAY_OF_WEEK: SUNDAY=1..SATURDAY=7. We want SATURDAY=0, SUNDAY=1..FRIDAY=6
        val offsetFromSaturday = cal.get(Calendar.DAY_OF_WEEK) % 7
        val start = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -offsetFromSaturday) }
        val end = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 6) }
        return formatYmd(start) to formatYmd(end)
    }

    fun monthRange(yearMonth: String): Pair<String, String> {
        val parts = yearMonth.split("-")
        val now = Calendar.getInstance()
        val year = parts.getOrNull(0)?.toIntOrNull() ?: now.get(Calendar.YEAR)
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: (now.get(Calendar.MONTH) + 1)).coerceIn(1, 12)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val ym = String.format(Locale.US, "%04d-%02d", year, month)
        return "$ym-01" to String.format(Locale.US, "%s-%02d", ym, lastDay)
    }

    fun yearRange(year: Int): Pair<String, String> {
        val y = year.coerceIn(2000, 2100)
        return String.format(Locale.US, "%04d-01-01", y) to String.format(Locale.US, "%04d-12-31", y)
    }

    fun currentJsMonthKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}"
    }

    fun computeReminderStatus(reminder: ReminderEntity): ReminderStatus {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val curYear = today.get(Calendar.YEAR)
        val curMonth0 = today.get(Calendar.MONTH)
        val key = "$curYear-$curMonth0"

        fun makeDue(year: Int, month0: Int): Calendar {
            val c = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month0)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val maxDay = c.getActualMaximum(Calendar.DAY_OF_MONTH)
            c.set(Calendar.DAY_OF_MONTH, reminder.dayOfMonth.coerceIn(1, maxDay))
            return c
        }

        val due = if (reminder.paidMonthKey == key) {
            val next = Calendar.getInstance().apply {
                set(Calendar.YEAR, curYear)
                set(Calendar.MONTH, curMonth0)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, 1)
            }
            makeDue(next.get(Calendar.YEAR), next.get(Calendar.MONTH))
        } else {
            makeDue(curYear, curMonth0)
        }

        val diffDays = ((due.timeInMillis - today.timeInMillis) / 86_400_000.0).roundToInt()
        return ReminderStatus(
            reminder = reminder,
            nextDueDate = formatYmd(due),
            daysDiff = diffDays
        )
    }

    fun daysBetweenYmd(fromYmd: String, toYmd: String): Int? {
        val from = parseYmd(fromYmd) ?: return null
        val to = parseYmd(toYmd) ?: return null
        return ((to.timeInMillis - from.timeInMillis) / 86_400_000.0).roundToInt()
    }

    fun parseDebtPayments(json: String): List<DebtPayment> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val amt = obj.optDouble("a", 0.0)
                    val date = obj.optString("date", "")
                    if (amt > 0) add(DebtPayment(date = date, amount = amt))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun serializeDebtPayments(payments: List<DebtPayment>): String {
        val arr = JSONArray()
        payments.forEach { p ->
            arr.put(JSONObject().apply {
                put("date", p.date)
                put("a", p.amount)
            })
        }
        return arr.toString()
    }

    fun toDebtDisplay(debt: DebtEntity, todayStr: String = todayDate()): DebtDisplay {
        val payments = parseDebtPayments(debt.paymentsJson)
        val paid = payments.sumOf { it.amount }
        val remaining = max(0.0, debt.total - paid)
        val progress = if (debt.total > 0.0) (paid / debt.total).toFloat().coerceIn(0f, 1f) else 1f
        val isPaidOff = remaining <= 0.0001
        val dueDiff = if (debt.dueDate.isNotBlank() && !isPaidOff) {
            daysBetweenYmd(todayStr, debt.dueDate)
        } else null
        return DebtDisplay(
            debt = debt,
            payments = payments,
            paidAmount = paid,
            remainingAmount = remaining,
            progress = progress,
            isPaidOff = isPaidOff,
            dueDaysDiff = dueDiff
        )
    }

    fun parseChecklistItems(json: String): List<ChecklistItem> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val amt = obj.optDouble("a", 0.0).takeIf { !it.isNaN() } ?: 0.0
                    add(
                        ChecklistItem(
                            text = obj.optString("t", ""),
                            amount = amt,
                            done = obj.optBoolean("d", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun serializeChecklistItems(items: List<ChecklistItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("t", item.text)
                put("a", item.amount)
                put("d", item.done)
            })
        }
        return arr.toString()
    }

    fun extractChecklistAmounts(items: List<ChecklistItem>): List<ChecklistItem> {
        val arabicDigits = "٠١٢٣٤٥٦٧٨٩"
        val numberRegex = Regex("""\d[\d,]*(\.\d+)?""")
        val doneCheckRegex = Regex("""\[\s*[vVxX✓✔]\s*]""")
        val bracketRegex = Regex("""\[[^\]]*]""")
        val junkRegex = Regex("""[-–—_=]{2,}|[<>→←]""")

        val updated = items.mapNotNull { item ->
            var text = buildString(item.text.length) {
                for (ch in item.text) {
                    val idx = arabicDigits.indexOf(ch)
                    append(if (idx >= 0) ('0' + idx) else ch)
                }
            }
            var amount = item.amount
            var done = item.done

            if (amount <= 0.0) {
                val match = numberRegex.find(text)
                if (match != null) {
                    amount = match.value.replace(",", "").toDoubleOrNull() ?: 0.0
                    text = text.replaceRange(match.range, " ")
                }
            }
            if (doneCheckRegex.containsMatchIn(text)) {
                done = true
            }
            text = bracketRegex.replace(text, " ")
            text = junkRegex.replace(text, " ")
            text = text.replace(Regex("""\s+"""), " ").trim()

            if (text.isEmpty() && amount <= 0.0) null
            else ChecklistItem(text = text, amount = amount, done = done)
        }
        return updated.ifEmpty { listOf(ChecklistItem("", 0.0, false)) }
    }

    fun formatNoteTimestamp(ts: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = ts }
        val ymd = formatYmd(cal)
        val day = arabicDayName(ymd)
        val hhmm = String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
        return "$day $ymd $hhmm".trim()
    }

    fun htmlToPlainLines(html: String): List<String> {
        if (html.isBlank()) return emptyList()
        val withBreaks = html
            .replace(Regex("(?i)<(script|style|iframe|object|embed|link|meta)[^>]*>.*?</\\1>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("(?i)<br\\s*/?>|</div>|</p>|</li>"), "\n")
            .replace(Regex("(?i)<li[^>]*>"), "• ")
            .replace(Regex("<[^>]+>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
        return withBreaks.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun notePlainText(note: NoteEntity): String {
        return if (note.type == "list") {
            parseChecklistItems(note.itemsJson).joinToString("\n") { item ->
                val amtPart = if (item.amount > 0.0) " — ${formatCompactNumber(item.amount)}" else ""
                (if (item.done) "☑ " else "☐ ") + item.text + amtPart
            }
        } else {
            htmlToPlainLines(note.html).joinToString("\n")
        }
    }

    fun toNoteDisplay(note: NoteEntity): NoteDisplay {
        val items = if (note.type == "list") parseChecklistItems(note.itemsJson) else emptyList()
        val plain = notePlainText(note)
        val totalAmt = items.sumOf { it.amount }
        val doneAmt = items.filter { it.done }.sumOf { it.amount }
        return NoteDisplay(
            note = note,
            items = items,
            plainPreview = plain.take(300),
            formattedTime = formatNoteTimestamp(note.ts),
            totalAmount = totalAmt,
            doneAmount = doneAmt,
            remainingAmount = totalAmt - doneAmt
        )
    }
}
