package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.CalculatedWorkRecord
import com.example.data.model.DebtDisplay
import com.example.data.model.DebtEntity
import com.example.data.model.DebtPayment
import com.example.data.model.MoneyTxEntity
import com.example.data.model.NoteDisplay
import com.example.data.model.NoteEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.ReminderStatus
import com.example.data.model.ReportPeriod
import com.example.data.model.WageConfig
import com.example.data.model.WorkCalculator
import com.example.data.model.WorkRecordEntity
import com.example.data.repository.ImportResult
import com.example.data.repository.LedgerRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategorySpend(
    val category: String,
    val amount: Double,
    val fraction: Float
)

data class PeriodFilterState(
    val period: ReportPeriod = ReportPeriod.WEEK,
    val weekDate: String = WorkCalculator.todayDate(),
    val monthYear: String = WorkCalculator.todayDate().take(7),
    val year: Int = WorkCalculator.todayDate().take(4).toIntOrNull() ?: 2026
)

data class LedgerUiState(
    val cfg: WageConfig = WageConfig(),
    val filter: PeriodFilterState = PeriodFilterState(),
    val periodStart: String = "",
    val periodEnd: String = "",
    val periodNoun: String = "الأسبوع",
    val filteredWork: List<CalculatedWorkRecord> = emptyList(),
    val allWorkCount: Int = 0,
    val filteredTransactions: List<MoneyTxEntity> = emptyList(),
    val allTransactionsCount: Int = 0,
    val workIncome: Double = 0.0,
    val workExpenses: Double = 0.0,
    val workAdvances: Double = 0.0,
    val workNet: Double = 0.0,
    val totalMinutes: Int = 0,
    val extraMinutes: Int = 0,
    val extraIncome: Double = 0.0,
    val personalExpenses: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalOutgo: Double = 0.0,
    val grandNet: Double = 0.0,
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val reminders: List<ReminderStatus> = emptyList(),
    val debts: List<DebtDisplay> = emptyList(),
    val totalOweRemaining: Double = 0.0,
    val totalDueRemaining: Double = 0.0,
    val notes: List<NoteDisplay> = emptyList(),
    val noteSearchQuery: String = "",
    val editingWork: WorkRecordEntity? = null,
    val editingTx: MoneyTxEntity? = null,
    val editingReminder: ReminderEntity? = null,
    val editingDebt: DebtEntity? = null
)

class LedgerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(
        dao = AppDatabase.getInstance(application).appDao(),
        prefs = application.getSharedPreferences("sabieh_work_prefs", Context.MODE_PRIVATE)
    )

    private val _filter = MutableStateFlow(PeriodFilterState())
    private val _noteSearchQuery = MutableStateFlow("")
    private val _editingWork = MutableStateFlow<WorkRecordEntity?>(null)
    private val _editingTx = MutableStateFlow<MoneyTxEntity?>(null)
    private val _editingReminder = MutableStateFlow<ReminderEntity?>(null)
    private val _editingDebt = MutableStateFlow<DebtEntity?>(null)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val editingFlow = combine(
        _editingWork,
        _editingTx,
        _editingReminder,
        _editingDebt
    ) { w, tx, rem, dt ->
        EditingState(w, tx, rem, dt)
    }

    private val dataFlow = combine(
        repository.workRecords,
        repository.transactions,
        repository.reminders,
        repository.debts,
        repository.notes
    ) { work, txs, rems, debts, notes ->
        DataBundle(work, txs, rems, debts, notes)
    }

    val uiState: StateFlow<LedgerUiState> = combine(
        repository.wageConfig,
        _filter,
        _noteSearchQuery,
        dataFlow,
        editingFlow
    ) { cfg, filter, noteQuery, data, editing ->
        val (start, end, noun) = when (filter.period) {
            ReportPeriod.WEEK -> {
                val (s, e) = WorkCalculator.weekRange(filter.weekDate)
                Triple(s, e, "الأسبوع")
            }
            ReportPeriod.MONTH -> {
                val (s, e) = WorkCalculator.monthRange(filter.monthYear)
                Triple(s, e, "الشهر")
            }
            ReportPeriod.YEAR -> {
                val (s, e) = WorkCalculator.yearRange(filter.year)
                Triple(s, e, "السنة")
            }
        }

        val filteredWork = data.work
            .filter { it.date in start..end }
            .sortedByDescending { it.date }
            .map { WorkCalculator.calculate(it, cfg) }

        val workIncome = filteredWork.sumOf { it.pay }
        val workExpenses = filteredWork.sumOf { it.record.expenses }
        val workAdvances = filteredWork.sumOf { it.record.advance }
        val workNet = workIncome - workExpenses - workAdvances
        val totalMinutes = filteredWork.sumOf { it.totalMinutes }
        val extraMinutes = filteredWork.sumOf { it.extraMinutes }

        val filteredTxs = data.txs
            .filter { it.date in start..end }
            .sortedByDescending { it.date }

        val extraIncome = filteredTxs.filter { it.type == "in" }.sumOf { it.amount }
        val personalExpenses = filteredTxs.filter { it.type == "out" }.sumOf { it.amount }
        val totalIncome = workIncome + extraIncome
        val totalOutgo = workExpenses + workAdvances + personalExpenses
        val grandNet = workNet + extraIncome - personalExpenses

        val byCat = filteredTxs
            .filter { it.type == "out" }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .entries
            .sortedByDescending { it.value }
        val maxCat = byCat.firstOrNull()?.value?.takeIf { it > 0.0 } ?: 1.0
        val categoryBreakdown = byCat.map { (cat, amt) ->
            CategorySpend(
                category = cat,
                amount = amt,
                fraction = (amt / maxCat).toFloat().coerceIn(0f, 1f)
            )
        }

        val reminderStatuses = data.rems
            .map { WorkCalculator.computeReminderStatus(it) }
            .sortedBy { it.daysDiff }

        val today = WorkCalculator.todayDate()
        val debtsDisplay = data.debts
            .map { WorkCalculator.toDebtDisplay(it, today) }
            .sortedBy { it.isPaidOff }
        val totalOwe = debtsDisplay.filter { it.debt.dir == "owe" }.sumOf { it.remainingAmount }
        val totalDue = debtsDisplay.filter { it.debt.dir == "due" }.sumOf { it.remainingAmount }

        val q = noteQuery.trim().lowercase()
        val notesDisplay = data.notes
            .map { WorkCalculator.toNoteDisplay(it) }
            .filter { nd ->
                q.isEmpty() || (nd.note.title + " " + WorkCalculator.notePlainText(nd.note)).lowercase().contains(q)
            }
            .sortedWith(compareByDescending<NoteDisplay> { it.note.pin }.thenByDescending { it.note.ts })

        LedgerUiState(
            cfg = cfg,
            filter = filter,
            periodStart = start,
            periodEnd = end,
            periodNoun = noun,
            filteredWork = filteredWork,
            allWorkCount = data.work.size,
            filteredTransactions = filteredTxs,
            allTransactionsCount = data.txs.size,
            workIncome = workIncome,
            workExpenses = workExpenses,
            workAdvances = workAdvances,
            workNet = workNet,
            totalMinutes = totalMinutes,
            extraMinutes = extraMinutes,
            extraIncome = extraIncome,
            personalExpenses = personalExpenses,
            totalIncome = totalIncome,
            totalOutgo = totalOutgo,
            grandNet = grandNet,
            categoryBreakdown = categoryBreakdown,
            reminders = reminderStatuses,
            debts = debtsDisplay,
            totalOweRemaining = totalOwe,
            totalDueRemaining = totalDue,
            notes = notesDisplay,
            noteSearchQuery = noteQuery,
            editingWork = editing.work,
            editingTx = editing.tx,
            editingReminder = editing.reminder,
            editingDebt = editing.debt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LedgerUiState()
    )

    fun updateWageConfig(cfg: WageConfig) {
        repository.updateWageConfig(cfg)
    }

    fun setPeriod(period: ReportPeriod) {
        _filter.value = _filter.value.copy(period = period)
    }

    fun setWeekDate(date: String) {
        _filter.value = _filter.value.copy(weekDate = date)
    }

    fun setMonthYear(ym: String) {
        _filter.value = _filter.value.copy(monthYear = ym)
    }

    fun setYear(year: Int) {
        _filter.value = _filter.value.copy(year = year.coerceIn(2000, 2100))
    }

    fun resetToCurrentPeriod() {
        val today = WorkCalculator.todayDate()
        _filter.value = _filter.value.copy(
            weekDate = today,
            monthYear = today.take(7),
            year = today.take(4).toIntOrNull() ?: 2026
        )
    }

    fun saveWorkRecord(
        date: String,
        start: String,
        end: String,
        expenses: Double,
        advance: Double,
        expenseNote: String,
        note: String
    ) {
        viewModelScope.launch {
            val editing = _editingWork.value
            val record = WorkRecordEntity(
                id = editing?.id ?: System.currentTimeMillis().toString(),
                date = date,
                start = start,
                end = end,
                expenses = expenses.coerceAtLeast(0.0),
                advance = advance.coerceAtLeast(0.0),
                expenseNote = expenseNote.trim(),
                note = note.trim()
            )
            repository.upsertWorkRecord(record)
            _editingWork.value = null
            _snackbarEvents.tryEmit(if (editing != null) "تم حفظ تعديلات يوم العمل" else "تم حفظ يوم العمل")
        }
    }

    fun startEditWork(record: WorkRecordEntity) {
        _editingWork.value = record
    }

    fun cancelEditWork() {
        _editingWork.value = null
    }

    fun deleteWorkRecord(id: String) {
        viewModelScope.launch {
            if (_editingWork.value?.id == id) _editingWork.value = null
            repository.deleteWorkRecord(id)
            _snackbarEvents.tryEmit("تم حذف يوم العمل")
        }
    }

    fun saveTransaction(
        type: String,
        date: String,
        amount: Double,
        category: String,
        note: String
    ) {
        viewModelScope.launch {
            val editing = _editingTx.value
            val tx = MoneyTxEntity(
                id = editing?.id ?: System.currentTimeMillis().toString(),
                type = type,
                date = date,
                amount = amount.coerceAtLeast(0.0),
                category = category,
                note = note.trim()
            )
            repository.upsertTransaction(tx)
            _editingTx.value = null
            _snackbarEvents.tryEmit(if (editing != null) "تم حفظ تعديلات الحركة" else "تم حفظ الحركة المالية")
        }
    }

    fun startEditTx(tx: MoneyTxEntity) {
        _editingTx.value = tx
    }

    fun cancelEditTx() {
        _editingTx.value = null
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            if (_editingTx.value?.id == id) _editingTx.value = null
            repository.deleteTransaction(id)
            _snackbarEvents.tryEmit("تم حذف الحركة")
        }
    }

    fun saveReminder(name: String, amount: Double, dayOfMonth: Int) {
        viewModelScope.launch {
            val editing = _editingReminder.value
            val rem = ReminderEntity(
                id = editing?.id ?: System.currentTimeMillis().toString(),
                name = name.trim(),
                amount = amount.coerceAtLeast(0.0),
                dayOfMonth = dayOfMonth.coerceIn(1, 31),
                paidMonthKey = editing?.paidMonthKey
            )
            repository.upsertReminder(rem)
            _editingReminder.value = null
            _snackbarEvents.tryEmit(if (editing != null) "تم تعديل التذكير" else "تمت إضافة التذكير")
        }
    }

    fun startEditReminder(rem: ReminderEntity) {
        _editingReminder.value = rem
    }

    fun cancelEditReminder() {
        _editingReminder.value = null
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            if (_editingReminder.value?.id == id) _editingReminder.value = null
            repository.deleteReminder(id)
            _snackbarEvents.tryEmit("تم حذف التذكير")
        }
    }

    fun markReminderPaid(reminder: ReminderEntity, logAsExpense: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(paidMonthKey = WorkCalculator.currentJsMonthKey())
            repository.upsertReminder(updated)
            if (logAsExpense && reminder.amount > 0.0) {
                val cat = if (reminder.name.contains("إيجار") || reminder.name.contains("ايجار")) {
                    "إيجار"
                } else {
                    "أقساط وديون"
                }
                repository.upsertTransaction(
                    MoneyTxEntity(
                        id = System.currentTimeMillis().toString(),
                        type = "out",
                        date = WorkCalculator.todayDate(),
                        amount = reminder.amount,
                        category = cat,
                        note = reminder.name
                    )
                )
            }
            _snackbarEvents.tryEmit("تم تسجيل دفع «${reminder.name}»")
        }
    }

    fun saveDebt(dir: String, who: String, total: Double, dueDate: String, note: String) {
        viewModelScope.launch {
            val editing = _editingDebt.value
            val debt = DebtEntity(
                id = editing?.id ?: System.currentTimeMillis().toString(),
                dir = dir,
                who = who.trim(),
                total = total.coerceAtLeast(0.0),
                dueDate = dueDate.trim(),
                note = note.trim(),
                paymentsJson = editing?.paymentsJson ?: "[]"
            )
            repository.upsertDebt(debt)
            _editingDebt.value = null
            _snackbarEvents.tryEmit(if (editing != null) "تم حفظ تعديلات الدين" else "تم حفظ الدين")
        }
    }

    fun startEditDebt(debt: DebtEntity) {
        _editingDebt.value = debt
    }

    fun cancelEditDebt() {
        _editingDebt.value = null
    }

    fun deleteDebt(id: String) {
        viewModelScope.launch {
            if (_editingDebt.value?.id == id) _editingDebt.value = null
            repository.deleteDebt(id)
            _snackbarEvents.tryEmit("تم حذف الدين")
        }
    }

    fun recordDebtPayment(debt: DebtEntity, amount: Double, logAsExpense: Boolean) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            val today = WorkCalculator.todayDate()
            val payments = WorkCalculator.parseDebtPayments(debt.paymentsJson).toMutableList()
            payments.add(DebtPayment(date = today, amount = amount))
            repository.upsertDebt(
                debt.copy(paymentsJson = WorkCalculator.serializeDebtPayments(payments))
            )
            if (debt.dir == "owe" && logAsExpense) {
                repository.upsertTransaction(
                    MoneyTxEntity(
                        id = (System.currentTimeMillis() + 1).toString(),
                        type = "out",
                        date = today,
                        amount = amount,
                        category = "أقساط وديون",
                        note = "سداد: ${debt.who}"
                    )
                )
            }
            _snackbarEvents.tryEmit("تم تسجيل الدفعة")
        }
    }

    fun setNoteSearchQuery(query: String) {
        _noteSearchQuery.value = query
    }

    fun saveNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.upsertNote(note)
        }
    }

    fun deleteNote(id: String, showToast: Boolean = true) {
        viewModelScope.launch {
            repository.deleteNote(id)
            if (showToast) {
                _snackbarEvents.tryEmit("تم حذف الملاحظة")
            }
        }
    }

    suspend fun exportWorkCsvAll(): String = repository.exportWorkCsvAll()

    suspend fun exportMoneyCsvAll(): String = repository.exportMoneyCsvAll()

    suspend fun exportBackupJson(): String = repository.buildBackupJson()

    suspend fun importBackupJson(json: String): Result<ImportResult> {
        return try {
            val res = repository.importBackupJson(json)
            val totalAdded = res.addedWork + res.addedTx + res.addedReminders + res.addedDebts + res.addedNotes
            _snackbarEvents.tryEmit(
                when {
                    totalAdded > 0 -> "تم استرجاع $totalAdded عنصر بنجاح"
                    res.updatedConfig -> "تم تحديث إعدادات الأجر والعملة بنجاح"
                    else -> "كل البيانات في النسخة موجودة بالفعل"
                }
            )
            Result.success(res)
        } catch (e: Exception) {
            _snackbarEvents.tryEmit("ملف النسخة الاحتياطية غير صالح")
            Result.failure(e)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            _editingWork.value = null
            _editingTx.value = null
            _editingReminder.value = null
            _editingDebt.value = null
            repository.clearAll()
            _snackbarEvents.tryEmit("تم مسح جميع البيانات")
        }
    }

    fun emitMessage(msg: String) {
        _snackbarEvents.tryEmit(msg)
    }

    private data class DataBundle(
        val work: List<WorkRecordEntity>,
        val txs: List<MoneyTxEntity>,
        val rems: List<ReminderEntity>,
        val debts: List<DebtEntity>,
        val notes: List<NoteEntity>
    )
    private data class EditingState(
        val work: WorkRecordEntity?,
        val tx: MoneyTxEntity?,
        val reminder: ReminderEntity?,
        val debt: DebtEntity?
    )
}
