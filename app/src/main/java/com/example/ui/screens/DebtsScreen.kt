package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DebtDisplay
import com.example.data.model.DebtEntity
import com.example.data.model.WorkCalculator
import com.example.ui.components.DatePickerField
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LedgerConfirmDialog
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerTextField
import com.example.ui.components.SecondarySlateButton
import com.example.ui.components.StatSummaryCard
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.viewmodel.LedgerUiState

@Composable
fun DebtsScreen(
    uiState: LedgerUiState,
    onSaveDebt: (dir: String, who: String, total: Double, dueDate: String, note: String) -> Unit,
    onStartEditDebt: (DebtEntity) -> Unit,
    onCancelEditDebt: () -> Unit,
    onDeleteDebt: (String) -> Unit,
    onRecordPayment: (DebtEntity, Double, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    val cur = uiState.cfg.cur
    val editing = uiState.editingDebt

    var dir by remember { mutableStateOf("owe") }
    var who by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    var payCandidate by remember { mutableStateOf<DebtDisplay?>(null) }
    var deleteCandidate by remember { mutableStateOf<DebtEntity?>(null) }

    LaunchedEffect(editing) {
        if (editing != null) {
            dir = editing.dir
            who = editing.who
            totalText = editing.total.toString()
            dueDate = editing.dueDate
            note = editing.note
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatSummaryCard(
                    label = "عليّ (لازم أسدّد)",
                    value = WorkCalculator.formatMoney(uiState.totalOweRemaining, cur),
                    valueColor = c.red,
                    modifier = Modifier.weight(1f)
                )
                StatSummaryCard(
                    label = "ليّ عند الناس",
                    value = WorkCalculator.formatMoney(uiState.totalDueRemaining, cur),
                    valueColor = c.green,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            LedgerPanel(isEditing = editing != null) {
                Text(
                    text = if (editing != null) "✎ تعديل دين" else "＋ إضافة دين",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "النوع",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("owe" to "عليّ — أنا مديون", "due" to "ليّ — حد مديون لي").forEach { (key, label) ->
                        val selected = dir == key
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { dir = key }
                                .testTag("debt_dir_$key"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                if (key == "owe") c.redBadgeBg else c.greenBadgeBg
                            } else c.inputBg,
                            border = BorderStroke(
                                1.dp,
                                if (selected) {
                                    if (key == "owe") c.red else c.green
                                } else c.border
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) {
                                        if (key == "owe") c.redBadgeText else c.greenBadgeText
                                    } else c.textMuted
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LedgerTextField(
                        value = who,
                        onValueChange = { who = it },
                        label = "الاسم",
                        placeholder = "اسم الشخص أو الجهة",
                        modifier = Modifier.weight(1f),
                        testTag = "debt_who_input"
                    )
                    LedgerTextField(
                        value = totalText,
                        onValueChange = { totalText = it },
                        label = "إجمالي المبلغ ($cur)",
                        placeholder = "0.00",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "debt_amount_input"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DatePickerField(
                        label = "تاريخ الاستحقاق (اختياري)",
                        dateStr = dueDate,
                        onDateSelected = { dueDate = it },
                        allowClear = true,
                        modifier = Modifier.weight(1f),
                        testTag = "debt_due_date_picker"
                    )
                    LedgerTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = "ملاحظة (اختياري)",
                        modifier = Modifier.weight(1f),
                        testTag = "debt_note_input"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldPrimaryButton(
                        text = if (editing != null) "حفظ التعديلات" else "حفظ",
                        onClick = {
                            val total = totalText.toDoubleOrNull() ?: 0.0
                            if (who.isNotBlank() && total > 0.0) {
                                onSaveDebt(dir, who, total, dueDate, note)
                                who = ""
                                totalText = ""
                                dueDate = ""
                                note = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "debt_save_button"
                    )
                    SecondarySlateButton(
                        text = "تفريغ",
                        onClick = {
                            if (editing != null) onCancelEditDebt()
                            who = ""
                            totalText = ""
                            dueDate = ""
                            note = ""
                        },
                        testTag = "debt_reset_button"
                    )
                    if (editing != null) {
                        SecondarySlateButton(
                            text = "إلغاء",
                            onClick = {
                                onCancelEditDebt()
                                who = ""
                                totalText = ""
                                dueDate = ""
                                note = ""
                            },
                            testTag = "debt_cancel_edit_button"
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "قائمة الديون (${uiState.debts.size})",
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary
            )
        }

        if (uiState.debts.isEmpty()) {
            item {
                LedgerPanel {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = "لا توجد ديون",
                            tint = c.textMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "مفيش ديون مسجلة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted
                        )
                    }
                }
            }
        } else {
            items(uiState.debts, key = { it.debt.id }) { item ->
                DebtCard(
                    item = item,
                    currency = cur,
                    isEditing = editing?.id == item.debt.id,
                    onPay = { payCandidate = item },
                    onEdit = { onStartEditDebt(item.debt) },
                    onDelete = { deleteCandidate = item.debt }
                )
            }
        }
    }

    payCandidate?.let { item ->
        DebtPaymentDialog(
            item = item,
            currency = cur,
            onConfirm = { amt, logExpense ->
                onRecordPayment(item.debt, amt, logExpense)
                payCandidate = null
            },
            onDismiss = { payCandidate = null }
        )
    }

    deleteCandidate?.let { debt ->
        LedgerConfirmDialog(
            title = "حذف الدين",
            message = "تحذف دين «${debt.who}»؟",
            confirmText = "حذف",
            isDestructive = true,
            onConfirm = {
                onDeleteDebt(debt.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@Composable
private fun DebtCard(
    item: DebtDisplay,
    currency: String,
    isEditing: Boolean,
    onPay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val c = LocalLedgerColors.current
    val d = item.debt
    val isOwe = d.dir == "owe"

    val dueNote = remember(item) {
        if (d.dueDate.isBlank() || item.isPaidOff) ""
        else {
            val k = item.dueDaysDiff
            val suffix = when {
                k == null -> ""
                k < 0 -> " (متأخر ${-k} يوم)"
                k == 0 -> " (النهارده)"
                else -> " (باقي $k يوم)"
            }
            " — الاستحقاق: ${WorkCalculator.arabicDayName(d.dueDate)} ${d.dueDate}$suffix"
        }
    }

    LedgerPanel(
        isEditing = isEditing,
        modifier = Modifier.alpha(if (item.isPaidOff) 0.6f else 1f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = d.who,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isOwe) c.redBadgeBg else c.greenBadgeBg
                ) {
                    Text(
                        text = if (isOwe) "عليّ" else "ليّ",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOwe) c.redBadgeText else c.greenBadgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val statusLine = if (item.isPaidOff) {
            "تم السداد ✓"
        } else {
            "المتبقي ${WorkCalculator.formatMoney(item.remainingAmount, currency)} من ${WorkCalculator.formatMoney(d.total, currency)}"
        } + dueNote + (if (d.note.isNotBlank()) " — ${d.note}" else "")

        Text(
            text = statusLine,
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { item.progress },
            color = if (isOwe) c.red else c.greenBadgeText,
            trackColor = c.inputBg,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!item.isPaidOff) {
                GoldPrimaryButton(
                    text = if (isOwe) "سدّدت" else "استلمت",
                    onClick = onPay,
                    testTag = "pay_debt_${d.id}"
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("edit_debt_${d.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "تعديل الدين", tint = c.gold)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("delete_debt_${d.id}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف الدين", tint = c.dangerText)
                }
            }
        }
    }
}

@Composable
private fun DebtPaymentDialog(
    item: DebtDisplay,
    currency: String,
    onConfirm: (Double, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalLedgerColors.current
    val isOwe = item.debt.dir == "owe"
    var amtText by remember(item) { mutableStateOf(item.remainingAmount.toString()) }
    var logExpense by remember { mutableStateOf(isOwe) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardBottom,
        title = {
            Text(
                text = if (isOwe) "كام سدّدت لـ ${item.debt.who}؟" else "كام استلمت من ${item.debt.who}؟",
                color = c.textPrimary,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column {
                Text(
                    text = "المتبقي: ${WorkCalculator.formatMoney(item.remainingAmount, currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.gold
                )
                Spacer(modifier = Modifier.height(10.dp))
                LedgerTextField(
                    value = amtText,
                    onValueChange = { amtText = it },
                    label = "المبلغ ($currency)",
                    keyboardType = KeyboardType.Decimal,
                    testTag = "debt_payment_amount_input"
                )
                if (isOwe) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { logExpense = !logExpense }
                    ) {
                        Checkbox(
                            checked = logExpense,
                            onCheckedChange = { logExpense = it },
                            colors = CheckboxDefaults.colors(checkedColor = c.goldBright)
                        )
                        Text(
                            text = "تسجيل المبلغ كمصروف شخصي (أقساط وديون)",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val v = amtText.toDoubleOrNull() ?: 0.0
                    if (v > 0.0) onConfirm(v, logExpense)
                }
            ) {
                Text("تأكيد", color = c.goldBright)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = c.textMuted)
            }
        }
    )
}
