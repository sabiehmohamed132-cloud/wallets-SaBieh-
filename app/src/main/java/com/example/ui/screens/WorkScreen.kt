package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CalculatedWorkRecord
import com.example.data.model.ReminderStatus
import com.example.data.model.ReportPeriod
import com.example.data.model.WorkCalculator
import com.example.data.model.WorkRecordEntity
import com.example.ui.components.DatePickerField
import com.example.ui.components.EditBanner
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.HeroStatsSection
import com.example.ui.components.LedgerConfirmDialog
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerTextField
import com.example.ui.components.SecondarySlateButton
import com.example.ui.components.TimePickerField
import com.example.ui.components.TopBrandHeader
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.viewmodel.LedgerUiState

@Composable
fun WorkScreen(
    uiState: LedgerUiState,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onSaveWork: (date: String, start: String, end: String, expenses: Double, advance: Double, expenseNote: String, note: String) -> Unit,
    onStartEditWork: (WorkRecordEntity) -> Unit,
    onCancelEditWork: () -> Unit,
    onDeleteWork: (String) -> Unit,
    onOpenReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    val editing = uiState.editingWork

    var date by remember { mutableStateOf(WorkCalculator.todayDate()) }
    var note by remember { mutableStateOf("") }
    var start by remember { mutableStateOf("08:30") }
    var end by remember { mutableStateOf("17:30") }
    var expensesText by remember { mutableStateOf("0") }
    var advanceText by remember { mutableStateOf("0") }
    var expenseNote by remember { mutableStateOf("") }
    var deleteCandidate by remember { mutableStateOf<WorkRecordEntity?>(null) }

    LaunchedEffect(editing) {
        if (editing != null) {
            date = editing.date
            note = editing.note
            start = editing.start
            end = editing.end
            expensesText = if (editing.expenses == 0.0) "0" else editing.expenses.toString()
            advanceText = if (editing.advance == 0.0) "0" else editing.advance.toString()
            expenseNote = editing.expenseNote
        }
    }

    val previewCalc = remember(date, start, end, expensesText, advanceText) {
        WorkCalculator.calculate(
            WorkRecordEntity(
                id = "preview",
                date = date,
                start = start,
                end = end,
                expenses = expensesText.toDoubleOrNull() ?: 0.0,
                advance = advanceText.toDoubleOrNull() ?: 0.0,
                expenseNote = "",
                note = ""
            )
        )
    }

    val urgentReminders = remember(uiState.reminders) {
        uiState.reminders.filter { it.daysDiff <= 7 }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TopBrandHeader()
        }

        item {
            HeroStatsSection(
                periodLabel = uiState.periodNoun,
                totalIncome = uiState.totalIncome,
                totalOutgo = uiState.totalOutgo,
                grandNet = uiState.grandNet,
                selectedPeriod = uiState.filter.period,
                onSelectPeriod = onSelectPeriod
            )
        }

        if (urgentReminders.isNotEmpty()) {
            item {
                UrgentRemindersBanner(
                    reminders = urgentReminders,
                    onClick = onOpenReminders
                )
            }
        } else {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenReminders)
                        .testTag("open_reminders_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = c.cardTop,
                    border = BorderStroke(1.dp, c.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = "التذكيرات",
                                tint = c.gold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "⏰ التذكيرات (إيجار، جمعية...)",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.textPrimary
                            )
                        }
                        Text(
                            text = if (uiState.reminders.isEmpty()) "إضافة" else "${uiState.reminders.size} مسجّل ←",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.gold
                        )
                    }
                }
            }
        }

        item {
            LedgerPanel(isEditing = editing != null) {
                Text(
                    text = if (editing != null) "✎ تعديل يوم عمل" else "＋ تسجيل يوم عمل",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (editing != null) {
                    EditBanner("أنت دلوقتي بتعدّل يوم مسجّل. عدّل اللي عاوزه واضغط «حفظ التعديلات».")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DatePickerField(
                        label = "التاريخ",
                        dateStr = date,
                        onDateSelected = { date = it },
                        modifier = Modifier.weight(1f),
                        testTag = "work_date_picker"
                    )
                    LedgerTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = "ملاحظة (اختياري)",
                        placeholder = "وردية إضافية",
                        modifier = Modifier.weight(1f),
                        testTag = "work_note_input"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TimePickerField(
                        label = "وقت الحضور",
                        timeStr = start,
                        onTimeSelected = { start = it },
                        modifier = Modifier.weight(1f),
                        testTag = "work_start_time"
                    )
                    TimePickerField(
                        label = "وقت الانصراف",
                        timeStr = end,
                        onTimeSelected = { end = it },
                        modifier = Modifier.weight(1f),
                        testTag = "work_end_time"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live pay preview pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = c.inputBg,
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "معاينة: ${WorkCalculator.formatHours(previewCalc.totalMinutes)} س (إضافي ${WorkCalculator.formatHours(previewCalc.extraMinutes)} س)",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                        Text(
                            text = WorkCalculator.formatMoney(previewCalc.pay),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = c.goldBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LedgerTextField(
                        value = expensesText,
                        onValueChange = { expensesText = it },
                        label = "مصروفات اليوم (جنيه)",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "work_expenses_input"
                    )
                    LedgerTextField(
                        value = advanceText,
                        onValueChange = { advanceText = it },
                        label = "سُلف / خصومات (جنيه)",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "work_advance_input"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LedgerTextField(
                    value = expenseNote,
                    onValueChange = { expenseNote = it },
                    label = "تفاصيل المصروفات والخصومات",
                    placeholder = "مثلاً: 65 مواصلات، 130 أكل",
                    testTag = "work_expense_note_input"
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldPrimaryButton(
                        text = if (editing != null) "حفظ التعديلات" else "حفظ اليوم",
                        onClick = {
                            onSaveWork(
                                date,
                                start,
                                end,
                                expensesText.toDoubleOrNull() ?: 0.0,
                                advanceText.toDoubleOrNull() ?: 0.0,
                                expenseNote,
                                note
                            )
                            note = ""
                            start = "08:30"
                            end = "17:30"
                            expensesText = "0"
                            advanceText = "0"
                            expenseNote = ""
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "work_save_button"
                    )
                    SecondarySlateButton(
                        text = "تفريغ",
                        onClick = {
                            if (editing != null) onCancelEditWork()
                            note = ""
                            start = "08:30"
                            end = "17:30"
                            expensesText = "0"
                            advanceText = "0"
                            expenseNote = ""
                        },
                        testTag = "work_reset_button"
                    )
                    if (editing != null) {
                        SecondarySlateButton(
                            text = "إلغاء",
                            onClick = {
                                onCancelEditWork()
                                date = WorkCalculator.todayDate()
                                note = ""
                                start = "08:30"
                                end = "17:30"
                                expensesText = "0"
                                advanceText = "0"
                                expenseNote = ""
                            },
                            testTag = "work_cancel_edit_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = c.inputBg,
                    border = BorderStroke(1.dp, c.dashedBorder)
                ) {
                    Text(
                        text = "أول 9 ساعات = 300 جنيه. بعدها الإضافي = 46 جنيه للساعة. إكمال 6 ساعات ونصف إضافي بالضبط = 300 جنيه للفترة الثانية، وإكمال الفترتين = 600 جنيه.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "سجل أيام العمل (${uiState.filteredWork.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Text(
                    text = "${uiState.periodStart} ← ${uiState.periodEnd}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = PlusJakartaFontFamily),
                    color = c.textMuted
                )
            }
        }

        if (uiState.filteredWork.isEmpty()) {
            item {
                LedgerPanel {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkOutline,
                            contentDescription = "لا توجد أيام مسجلة",
                            tint = c.textMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "لسه مفيش أيام مسجلة في الفترة دي.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredWork, key = { it.record.id }) { item ->
                WorkRecordCard(
                    item = item,
                    isEditing = editing?.id == item.record.id,
                    onEdit = { onStartEditWork(item.record) },
                    onDelete = { deleteCandidate = item.record }
                )
            }
        }
    }

    deleteCandidate?.let { rec ->
        LedgerConfirmDialog(
            title = "حذف يوم العمل",
            message = "تحذف يوم ${WorkCalculator.arabicDayName(rec.date)} (${rec.date})؟",
            confirmText = "حذف",
            isDestructive = true,
            onConfirm = {
                onDeleteWork(rec.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@Composable
private fun UrgentRemindersBanner(
    reminders: List<ReminderStatus>,
    onClick: () -> Unit
) {
    val c = LocalLedgerColors.current
    val first = reminders.first()
    val badgeColor = if (first.daysDiff <= 3) c.redBadgeBg else c.warnContainer
    val textColor = if (first.daysDiff <= 3) c.redBadgeText else c.goldBright
    val dueText = when {
        first.daysDiff < 0 -> "متأخر ${-first.daysDiff} يوم"
        first.daysDiff == 0 -> "النهارده"
        first.daysDiff == 1 -> "بكرة"
        else -> "باقي ${first.daysDiff} يوم"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("urgent_reminders_banner"),
        shape = RoundedCornerShape(14.dp),
        color = badgeColor,
        border = BorderStroke(1.dp, if (first.daysDiff <= 3) c.dangerBorder else c.warnBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.Alarm,
                    contentDescription = "تذكير قريب",
                    tint = textColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${first.reminder.name} — $dueText",
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor
                    )
                    if (reminders.size > 1) {
                        Text(
                            text = "و ${reminders.size - 1} تذكيرات أخرى قريبة — اضغط للعرض",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }
                }
            }
            Text(
                text = "التذكيرات",
                style = MaterialTheme.typography.labelMedium,
                color = textColor
            )
        }
    }
}

@Composable
private fun WorkRecordCard(
    item: CalculatedWorkRecord,
    isEditing: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val c = LocalLedgerColors.current
    val r = item.record
    LedgerPanel(isEditing = isEditing) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${WorkCalculator.arabicDayName(r.date)} • ${r.date}",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.gold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${r.start} – ${r.end}  (${WorkCalculator.formatHours(item.totalMinutes)} س${if (item.extraMinutes > 0) " • إضافي ${WorkCalculator.formatHours(item.extraMinutes)} س" else ""})",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = PlusJakartaFontFamily),
                    color = c.textMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = WorkCalculator.formatMoney(item.pay),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = c.goldBright
                )
                if (item.totalOutgo > 0) {
                    Text(
                        text = "- ${WorkCalculator.formatMoney(item.totalOutgo)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = PlusJakartaFontFamily),
                        color = c.red
                    )
                }
            }
        }

        if (r.note.isNotBlank() || r.expenseNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            if (r.note.isNotBlank()) {
                Text(
                    text = "ملاحظة: ${r.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textPrimary
                )
            }
            if (r.expenseNote.isNotBlank()) {
                Text(
                    text = "تفاصيل الخصم/المصروف: ${r.expenseNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("edit_work_${r.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "تعديل اليوم",
                    tint = c.gold
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("delete_work_${r.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "حذف اليوم",
                    tint = c.dangerText
                )
            }
        }
    }
}
