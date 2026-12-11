package com.example.data.repository

import android.content.SharedPreferences
import com.example.data.local.AppDao
import com.example.data.model.DebtEntity
import com.example.data.model.MoneyTxEntity
import com.example.data.model.NoteEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.WageConfig
import com.example.data.model.WorkCalculator
import com.example.data.model.WorkRecordEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

data class ImportResult(
    val addedWork: Int,
    val addedTx: Int,
    val addedReminders: Int,
    val addedDebts: Int,
    val addedNotes: Int = 0,
    val updatedConfig: Boolean = false
)

class LedgerRepository(
    private val dao: AppDao,
    private val prefs: SharedPreferences? = null
) {
    private val _wageConfig = MutableStateFlow(loadWageConfig())
    val wageConfig: StateFlow<WageConfig> = _wageConfig.asStateFlow()

    val workRecords: Flow<List<WorkRecordEntity>> = dao.observeWorkRecords()
    val transactions: Flow<List<MoneyTxEntity>> = dao.observeTransactions()
    val reminders: Flow<List<ReminderEntity>> = dao.observeReminders()
    val debts: Flow<List<DebtEntity>> = dao.observeDebts()
    val notes: Flow<List<NoteEntity>> = dao.observeNotes()

    private fun loadWageConfig(): WageConfig {
        val raw = prefs?.getString(KEY_WAGE_CFG, null) ?: return WageConfig()
        return try {
            parseWageConfig(JSONObject(raw), WageConfig())
        } catch (_: Exception) {
            WageConfig()
        }
    }

    private fun parseWageConfig(obj: JSONObject, base: WageConfig): WageConfig {
        val day = obj.optDouble("day", base.day).takeIf { !it.isNaN() } ?: base.day
        val hrs = obj.optDouble("hrs", base.hrs).takeIf { !it.isNaN() } ?: base.hrs
        val otRate = obj.optDouble("otRate", base.otRate).takeIf { !it.isNaN() } ?: base.otRate
        val blkH = obj.optDouble("blkH", base.blkH).takeIf { !it.isNaN() } ?: base.blkH
        val blk = obj.optDouble("blk", base.blk).takeIf { !it.isNaN() } ?: base.blk
        val cur = obj.optString("cur", base.cur)
        return normalizeWageConfig(
            WageConfig(
                day = day,
                hrs = hrs,
                otRate = otRate,
                blkH = blkH,
                blk = blk,
                cur = cur
            )
        )
    }

    private fun normalizeWageConfig(cfg: WageConfig): WageConfig {
        return WageConfig(
            day = max(0.0, cfg.day),
            hrs = if (cfg.hrs > 0.0) cfg.hrs else 9.0,
            otRate = max(0.0, cfg.otRate),
            blkH = max(0.0, cfg.blkH),
            blk = max(0.0, cfg.blk),
            cur = cfg.cur.trim().take(8).ifBlank { "ج" }
        )
    }

    fun updateWageConfig(cfg: WageConfig) {
        val normalized = normalizeWageConfig(cfg)
        _wageConfig.value = normalized
        val json = JSONObject().apply {
            put("day", normalized.day)
            put("hrs", normalized.hrs)
            put("otRate", normalized.otRate)
            put("blkH", normalized.blkH)
            put("blk", normalized.blk)
            put("cur", normalized.cur)
        }.toString()
        prefs?.edit()?.putString(KEY_WAGE_CFG, json)?.apply()
    }

    suspend fun upsertWorkRecord(record: WorkRecordEntity) = dao.upsertWorkRecord(record)
    suspend fun deleteWorkRecord(id: String) = dao.deleteWorkRecord(id)

    suspend fun upsertTransaction(tx: MoneyTxEntity) = dao.upsertTransaction(tx)
    suspend fun deleteTransaction(id: String) = dao.deleteTransaction(id)

    suspend fun upsertReminder(reminder: ReminderEntity) = dao.upsertReminder(reminder)
    suspend fun deleteReminder(id: String) = dao.deleteReminder(id)

    suspend fun upsertDebt(debt: DebtEntity) = dao.upsertDebt(debt)
    suspend fun deleteDebt(id: String) = dao.deleteDebt(id)

    suspend fun upsertNote(note: NoteEntity) = dao.upsertNote(note)
    suspend fun deleteNote(id: String) = dao.deleteNote(id)

    suspend fun clearAll() {
        dao.clearWorkRecords()
        dao.clearTransactions()
        dao.clearReminders()
        dao.clearDebts()
        dao.clearNotes()
    }

    suspend fun exportWorkCsvAll(): String = buildWorkCsv(workRecords.first(), _wageConfig.value)

    suspend fun exportMoneyCsvAll(): String = buildMoneyCsv(transactions.first())

    fun buildWorkCsv(
        records: List<WorkRecordEntity>,
        cfg: WageConfig = _wageConfig.value
    ): String {
        val header = listOf(
            "Date", "Day", "Start", "End", "Hours", "Overtime",
            "Pay", "Expenses", "Advances", "Expense details", "Note"
        )
        val rows = mutableListOf(header)
        records.forEach { r ->
            val c = WorkCalculator.calculate(r, cfg)
            rows.add(
                listOf(
                    r.date,
                    WorkCalculator.arabicDayName(r.date),
                    r.start,
                    r.end,
                    WorkCalculator.formatHours(c.totalMinutes),
                    WorkCalculator.formatHours(c.extraMinutes),
                    String.format(Locale.US, "%.2f", c.pay),
                    String.format(Locale.US, "%.2f", r.expenses),
                    String.format(Locale.US, "%.2f", r.advance),
                    r.expenseNote,
                    r.note
                )
            )
        }
        return "\uFEFF" + rows.joinToString("\r\n") { row ->
            row.joinToString(",") { cell ->
                "\"" + cell.replace("\"", "\"\"") + "\""
            }
        }
    }

    fun buildMoneyCsv(txs: List<MoneyTxEntity>): String {
        val header = listOf("Date", "Day", "Type", "Category", "Amount", "Note")
        val rows = mutableListOf(header)
        txs.forEach { t ->
            rows.add(
                listOf(
                    t.date,
                    WorkCalculator.arabicDayName(t.date),
                    if (t.type == "in") "Income" else "Expense",
                    t.category,
                    String.format(Locale.US, "%.2f", t.amount),
                    t.note
                )
            )
        }
        return "\uFEFF" + rows.joinToString("\r\n") { row ->
            row.joinToString(",") { cell ->
                "\"" + cell.replace("\"", "\"\"") + "\""
            }
        }
    }

    suspend fun buildBackupJson(): String {
        val recs = workRecords.first()
        val txs = transactions.first()
        val rems = reminders.first()
        val dts = debts.first()
        val nts = notes.first()
        val cfg = _wageConfig.value

        val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

        val root = JSONObject().apply {
            put("app", "SaBieh Work")
            put("version", 3)
            put("exportedAt", iso)
            put("records", JSONArray().apply {
                recs.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("date", r.date)
                        put("start", r.start)
                        put("end", r.end)
                        put("expenses", r.expenses)
                        put("advance", r.advance)
                        put("expenseNote", r.expenseNote)
                        put("note", r.note)
                    })
                }
            })
            put("txs", JSONArray().apply {
                txs.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("type", t.type)
                        put("date", t.date)
                        put("amount", t.amount)
                        put("cat", t.category)
                        put("note", t.note)
                    })
                }
            })
            put("rem", JSONArray().apply {
                rems.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("name", r.name)
                        put("amount", r.amount)
                        put("day", r.dayOfMonth)
                        if (!r.paidMonthKey.isNullOrBlank()) put("paid", r.paidMonthKey)
                    })
                }
            })
            put("debts", JSONArray().apply {
                dts.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id)
                        put("dir", d.dir)
                        put("who", d.who)
                        put("total", d.total)
                        put("due", d.dueDate)
                        put("note", d.note)
                        put("pay", runCatching { JSONArray(d.paymentsJson) }.getOrDefault(JSONArray()))
                    })
                }
            })
            put("notes", JSONArray().apply {
                nts.forEach { n ->
                    put(JSONObject().apply {
                        put("id", n.id)
                        put("title", n.title)
                        put("type", n.type)
                        put("html", n.html)
                        put("items", runCatching { JSONArray(n.itemsJson) }.getOrDefault(JSONArray()))
                        put("color", n.color)
                        put("pin", n.pin)
                        put("ts", n.ts)
                    })
                }
            })
            put("cfg", JSONObject().apply {
                put("day", cfg.day)
                put("hrs", cfg.hrs)
                put("otRate", cfg.otRate)
                put("blkH", cfg.blkH)
                put("blk", cfg.blk)
                put("cur", cfg.cur)
            })
        }
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): ImportResult {
        val trimmed = rawJson.trim()
        val recordsArr: JSONArray
        var txsArr = JSONArray()
        var remArr = JSONArray()
        var debtsArr = JSONArray()
        var notesArr = JSONArray()
        var cfgObj: JSONObject? = null

        if (trimmed.startsWith("[")) {
            recordsArr = JSONArray(trimmed)
        } else {
            val obj = JSONObject(trimmed)
            recordsArr = obj.optJSONArray("records") ?: throw IllegalArgumentException("Invalid backup")
            txsArr = obj.optJSONArray("txs") ?: JSONArray()
            remArr = obj.optJSONArray("rem") ?: JSONArray()
            debtsArr = obj.optJSONArray("debts") ?: JSONArray()
            notesArr = obj.optJSONArray("notes") ?: JSONArray()
            cfgObj = obj.optJSONObject("cfg")
        }

        val existingRecIds = workRecords.first().map { it.id }.toSet()
        val existingTxIds = transactions.first().map { it.id }.toSet()
        val existingRemIds = reminders.first().map { it.id }.toSet()
        val existingDebtIds = debts.first().map { it.id }.toSet()
        val existingNoteIds = notes.first().map { it.id }.toSet()

        val now = System.currentTimeMillis()
        val newRecords = mutableListOf<WorkRecordEntity>()
        for (i in 0 until recordsArr.length()) {
            val item = recordsArr.optJSONObject(i) ?: continue
            val rawId = item.optString("id", "").ifBlank { "restored-$now-$i" }
            if (rawId in existingRecIds) continue
            val date = item.optString("date", "")
            val start = item.optString("start", "08:30")
            val end = item.optString("end", "17:30")
            if (date.isBlank()) continue
            newRecords.add(
                WorkRecordEntity(
                    id = rawId,
                    date = date,
                    start = start,
                    end = end,
                    expenses = item.optDouble("expenses", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                    advance = item.optDouble("advance", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                    expenseNote = item.optString("expenseNote", ""),
                    note = item.optString("note", "")
                )
            )
        }

        val newTxs = mutableListOf<MoneyTxEntity>()
        for (i in 0 until txsArr.length()) {
            val item = txsArr.optJSONObject(i) ?: continue
            val rawId = item.optString("id", "").ifBlank { "rt-$now-$i" }
            if (rawId in existingTxIds) continue
            val date = item.optString("date", "")
            if (date.isBlank()) continue
            newTxs.add(
                MoneyTxEntity(
                    id = rawId,
                    type = if (item.optString("type", "out") == "in") "in" else "out",
                    date = date,
                    amount = item.optDouble("amount", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                    category = item.optString("cat", item.optString("category", "أخرى")),
                    note = item.optString("note", "")
                )
            )
        }

        val newRems = mutableListOf<ReminderEntity>()
        for (i in 0 until remArr.length()) {
            val item = remArr.optJSONObject(i) ?: continue
            val rawId = item.optString("id", "").ifBlank { "rrem-$now-$i" }
            if (rawId in existingRemIds) continue
            val name = item.optString("name", "").trim()
            if (name.isBlank()) continue
            val day = item.optInt("day", item.optInt("dayOfMonth", 1)).coerceIn(1, 31)
            val paid = item.optString("paid", "").takeIf { it.isNotBlank() && it != "null" }
            newRems.add(
                ReminderEntity(
                    id = rawId,
                    name = name,
                    amount = item.optDouble("amount", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                    dayOfMonth = day,
                    paidMonthKey = paid
                )
            )
        }

        val newDebts = mutableListOf<DebtEntity>()
        for (i in 0 until debtsArr.length()) {
            val item = debtsArr.optJSONObject(i) ?: continue
            val rawId = item.optString("id", "").ifBlank { "rdt-$now-$i" }
            if (rawId in existingDebtIds) continue
            val who = item.optString("who", "").trim()
            if (who.isBlank()) continue
            val payArr = item.optJSONArray("pay") ?: JSONArray()
            newDebts.add(
                DebtEntity(
                    id = rawId,
                    dir = if (item.optString("dir", "owe") == "due") "due" else "owe",
                    who = who,
                    total = item.optDouble("total", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                    dueDate = item.optString("due", ""),
                    note = item.optString("note", ""),
                    paymentsJson = payArr.toString()
                )
            )
        }

        val newNotes = mutableListOf<NoteEntity>()
        for (i in 0 until notesArr.length()) {
            val item = notesArr.optJSONObject(i) ?: continue
            val rawId = item.optString("id", "").ifBlank { "rnt-$now-$i" }
            if (rawId in existingNoteIds) continue
            val itemsArr = item.optJSONArray("items") ?: JSONArray()
            newNotes.add(
                NoteEntity(
                    id = rawId,
                    title = item.optString("title", ""),
                    type = if (item.optString("type", "text") == "list") "list" else "text",
                    html = item.optString("html", ""),
                    itemsJson = itemsArr.toString(),
                    color = item.optString("color", "#1b2838").ifBlank { "#1b2838" },
                    pin = item.optBoolean("pin", false),
                    ts = item.optLong("ts", now)
                )
            )
        }

        if (newRecords.isNotEmpty()) dao.insertWorkRecords(newRecords)
        if (newTxs.isNotEmpty()) dao.insertTransactions(newTxs)
        if (newRems.isNotEmpty()) dao.insertReminders(newRems)
        if (newDebts.isNotEmpty()) dao.insertDebts(newDebts)
        if (newNotes.isNotEmpty()) dao.insertNotes(newNotes)

        var updatedCfg = false
        if (cfgObj != null) {
            updateWageConfig(parseWageConfig(cfgObj, _wageConfig.value))
            updatedCfg = true
        }

        return ImportResult(
            addedWork = newRecords.size,
            addedTx = newTxs.size,
            addedReminders = newRems.size,
            addedDebts = newDebts.size,
            addedNotes = newNotes.size,
            updatedConfig = updatedCfg
        )
    }

    companion object {
        private const val KEY_WAGE_CFG = "sabieh_work_cfg"
    }
}
