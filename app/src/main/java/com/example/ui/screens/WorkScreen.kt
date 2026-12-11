package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Settings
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
import com.example.data.model.WageConfig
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
    onUpdateWageConfig: (WageConfig) -> Unit,
    onOpenReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    val cfg = uiState.cfg
    val cur = cfg.cur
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

    val previewCalc = remember(date, start, end, expensesText, advanceText, cfg) {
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
            ),
            cfg = cfg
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
                onSelectPeriod = onSelectPeriod,
                currency = cur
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
                            text = WorkCalculator.formatMoney(previewCalc.pay, cur),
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
                        label = "مصروفات اليوم ($cur)",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "work_expenses_input"
                    )
                    LedgerTextField(
                        value = advanceText,
                        onValueChange = { advanceText = it },
                        label = "سُلف / خصومات ($cur)",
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

                val rateNoteText = remember(cfg) {
                    val unit = cfg.cur.ifBlank { "ج" }
                    buildString {
                        append("أول ${WorkCalculator.formatCompactNumber(cfg.hrs)} ساعات = ${WorkCalculator.formatCompactNumber(cfg.day)} $unit. ")
                        append("بعدها الإضافي = ${WorkCalculator.formatCompactNumber(cfg.otRate)} $unit للساعة.")
                        if (cfg.blkH > 0.0) {
                            append(" وإكمال ${WorkCalculator.formatCompactNumber(cfg.blkH)} ساعة إضافي = ${WorkCalculator.formatCompactNumber(cfg.blk)} $unit للفترة الثانية، وإكمال الفترتين = ${WorkCalculator.formatCompactNumber(cfg.day + cfg.blk)} $unit.")
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = c.inputBg,
                    border = BorderStroke(1.dp, c.dashedBorder)
                ) {
                    Text(
                        text = rateNoteText,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                WageConfigSection(
                    cfg = cfg,
                    onApply = onUpdateWageConfig
                )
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
                    currency = cur,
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
private fun WageConfigSection(
    cfg: WageConfig,
    onApply: (WageConfig) -> Unit
) {
    val c = LocalLedgerColors.current
    var expanded by remember { mutableStateOf(false) }

    var dayText by remember(cfg) { mutableStateOf(WorkCalculator.formatCompactNumber(cfg.day)) }
    var hrsText by remember(cfg) { mutableStateOf(WorkCalculator.formatCompactNumber(cfg.hrs)) }
    var otText by remember(cfg) { mutableStateOf(WorkCalculator.formatCompactNumber(cfg.otRate)) }
    var curText by remember(cfg) { mutableStateOf(cfg.cur) }
    var blkHText by remember(cfg) { mutableStateOf(WorkCalculator.formatCompactNumber(cfg.blkH)) }
    var blkText by remember(cfg) { mutableStateOf(WorkCalculator.formatCompactNumber(cfg.blk)) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = c.inputBg,
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("wage_settings_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "إعدادات الأجر والعملة",
                        tint = c.goldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "⚙ إعدادات الأجر والعملة",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.goldBright
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "إخفاء الإعدادات" else "عرض الإعدادات",
                    tint = c.gold
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LedgerTextField(
                            value = dayText,
                            onValueChange = { dayText = it },
                            label = "أجر اليومية",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f),
                            testTag = "cfg_day_input"
                        )
                        LedgerTextField(
                            value = hrsText,
                            onValueChange = { hrsText = it },
                            label = "ساعات اليوم الأساسية",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f),
                            testTag = "cfg_hrs_input"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LedgerTextField(
                            value = otText,
                            onValueChange = { otText = it },
                            label = "سعر ساعة الإضافي",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f),
                            testTag = "cfg_ot_input"
                        )
                        LedgerTextField(
                            value = curText,
                            onValueChange = { if (it.length <= 8) curText = it },
                            label = "العملة",
                            placeholder = "ج",
                            modifier = Modifier.weight(1f),
                            testTag = "cfg_cur_input"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LedgerTextField(
                            value = blkHText,
                            onValueChange = { blkHText = it },
                            label = "ساعات الفترة الإضافية (0 = مفيش)",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f),
                            testTag = "cfg_blkh_input"
                        )
                        LedgerTextField(
                            value = blkText,
                            onValueChange = { blkText = it },
                            label = "أجر الفترة الإضافية الكاملة",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f),
                            testTag = "cfg_blk_input"
                        )
                    }

                    Text(
                        text = "التعديل بيتطبّق على كل الأيام المسجلة (القديمة والجديدة).",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "حفظ الإعدادات",
                            onClick = {
                                val next = WageConfig(
                                    day = (dayText.toDoubleOrNull() ?: cfg.day).coerceAtLeast(0.0),
                                    hrs = (hrsText.toDoubleOrNull() ?: cfg.hrs).let { if (it > 0.0) it else 9.0 },
                                    otRate = (otText.toDoubleOrNull() ?: cfg.otRate).coerceAtLeast(0.0),
                                    blkH = (blkHText.toDoubleOrNull() ?: cfg.blkH).coerceAtLeast(0.0),
                                    blk = (blkText.toDoubleOrNull() ?: cfg.blk).coerceAtLeast(0.0),
                                    cur = curText.trim().take(8).ifBlank { "ج" }
                                )
                                onApply(next)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "cfg_save_button"
                        )
                        SecondarySlateButton(
                            text = "افتراضي",
                            onClick = { onApply(WageConfig()) },
                            testTag = "cfg_reset_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkRecordCard(
    item: CalculatedWorkRecord,
    currency: String,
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
                    text = WorkCalculator.formatMoney(item.pay, currency),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = c.goldBright
                )
                if (item.totalOutgo > 0) {
                    Text(
                        text = "- ${WorkCalculator.formatMoney(item.totalOutgo, currency)}",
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
