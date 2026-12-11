package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ReminderEntity
import com.example.data.model.ReminderStatus
import com.example.data.model.WorkCalculator
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LedgerConfirmDialog
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerTextField
import com.example.ui.components.SecondarySlateButton
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.viewmodel.LedgerUiState

@Composable
fun RemindersScreen(
    uiState: LedgerUiState,
    onSaveReminder: (name: String, amount: Double, dayOfMonth: Int) -> Unit,
    onStartEditReminder: (ReminderEntity) -> Unit,
    onCancelEditReminder: () -> Unit,
    onDeleteReminder: (String) -> Unit,
    onMarkPaid: (ReminderEntity, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    val cur = uiState.cfg.cur
    val editing = uiState.editingReminder

    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dayText by remember { mutableStateOf("") }

    var paidConfirmCandidate by remember { mutableStateOf<ReminderEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<ReminderEntity?>(null) }

    LaunchedEffect(editing) {
        if (editing != null) {
            name = editing.name
            amountText = if (editing.amount > 0.0) editing.amount.toString() else ""
            dayText = editing.dayOfMonth.toString()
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
            LedgerPanel(isEditing = editing != null) {
                Text(
                    text = if (editing != null) "✎ تعديل تذكير" else "⏰ التذكيرات (إيجار، جمعية...)",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondarySlateButton(
                        text = "+ إيجار",
                        onClick = {
                            if (editing != null) onCancelEditReminder()
                            name = "إيجار"
                        },
                        testTag = "quick_rent_chip"
                    )
                    SecondarySlateButton(
                        text = "+ جمعية",
                        onClick = {
                            if (editing != null) onCancelEditReminder()
                            name = "جمعية"
                        },
                        testTag = "quick_gam3eya_chip"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LedgerTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "الاسم",
                    placeholder = "إيجار، جمعية، فاتورة...",
                    testTag = "reminder_name_input"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LedgerTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = "المبلغ (اختياري)",
                        placeholder = "0.00",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "reminder_amount_input"
                    )
                    LedgerTextField(
                        value = dayText,
                        onValueChange = { dayText = it },
                        label = "يوم الدفع من الشهر (1-31)",
                        placeholder = "1",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                        testTag = "reminder_day_input"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldPrimaryButton(
                        text = if (editing != null) "حفظ التعديل" else "إضافة",
                        onClick = {
                            val d = dayText.toIntOrNull()
                            if (name.isNotBlank() && d != null) {
                                onSaveReminder(
                                    name,
                                    amountText.toDoubleOrNull() ?: 0.0,
                                    d.coerceIn(1, 31)
                                )
                                name = ""
                                amountText = ""
                                dayText = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "reminder_save_button"
                    )
                    if (editing != null) {
                        SecondarySlateButton(
                            text = "إلغاء",
                            onClick = {
                                onCancelEditReminder()
                                name = ""
                                amountText = ""
                                dayText = ""
                            },
                            testTag = "reminder_cancel_edit_button"
                        )
                    }
                }
            }
        }

        if (uiState.reminders.isEmpty()) {
            item {
                LedgerPanel {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = "لا توجد تذكيرات",
                            tint = c.textMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "مفيش تذكيرات لسه — ضيف الإيجار أو الجمعية من فوق.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted
                        )
                    }
                }
            }
        } else {
            items(uiState.reminders, key = { it.reminder.id }) { status ->
                ReminderCard(
                    status = status,
                    currency = cur,
                    isEditing = editing?.id == status.reminder.id,
                    onMarkPaid = {
                        if (status.reminder.amount > 0.0) {
                            paidConfirmCandidate = status.reminder
                        } else {
                            onMarkPaid(status.reminder, false)
                        }
                    },
                    onEdit = { onStartEditReminder(status.reminder) },
                    onDelete = { deleteCandidate = status.reminder }
                )
            }
        }
    }

    paidConfirmCandidate?.let { rem ->
        LedgerConfirmDialog(
            title = "تسجيل كمصروف؟",
            message = "أسجّل ${WorkCalculator.formatMoney(rem.amount, cur)} كمصروف شخصي النهارده؟",
            confirmText = "نعم، سجّل كمصروف",
            dismissText = "دفع فقط",
            onConfirm = {
                onMarkPaid(rem, true)
                paidConfirmCandidate = null
            },
            onDismiss = {
                onMarkPaid(rem, false)
                paidConfirmCandidate = null
            }
        )
    }

    deleteCandidate?.let { rem ->
        LedgerConfirmDialog(
            title = "حذف التذكير",
            message = "تحذف تذكير «${rem.name}»؟",
            confirmText = "حذف",
            isDestructive = true,
            onConfirm = {
                onDeleteReminder(rem.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@Composable
private fun ReminderCard(
    status: ReminderStatus,
    currency: String,
    isEditing: Boolean,
    onMarkPaid: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val c = LocalLedgerColors.current
    val r = status.reminder
    val (badgeBg, badgeText) = when {
        status.daysDiff <= 3 -> c.redBadgeBg to c.redBadgeText
        status.daysDiff <= 7 -> c.warnContainer to c.goldBright
        else -> c.greenBadgeBg to c.greenBadgeText
    }
    val label = when {
        status.daysDiff < 0 -> "متأخر ${-status.daysDiff} يوم"
        status.daysDiff == 0 -> "النهارده"
        status.daysDiff == 1 -> "بكرة"
        else -> "${status.daysDiff} يوم"
    }

    LedgerPanel(isEditing = isEditing) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (r.amount > 0.0) "${r.name} — ${WorkCalculator.formatMoney(r.amount, currency)}" else r.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${WorkCalculator.arabicDayName(status.nextDueDate)} ${status.nextDueDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = badgeBg
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = badgeText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GoldPrimaryButton(
                text = "دفعت",
                onClick = onMarkPaid,
                testTag = "pay_reminder_${r.id}"
            )
            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("edit_reminder_${r.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "تعديل التذكير", tint = c.gold)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("delete_reminder_${r.id}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف التذكير", tint = c.dangerText)
                }
            }
        }
    }
}
