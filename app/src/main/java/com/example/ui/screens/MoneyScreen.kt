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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.example.data.model.AppConstants
import com.example.data.model.MoneyTxEntity
import com.example.data.model.WorkCalculator
import com.example.ui.components.DatePickerField
import com.example.ui.components.EditBanner
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LedgerConfirmDialog
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerTextField
import com.example.ui.components.SecondarySlateButton
import com.example.ui.components.StatSummaryCard
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.viewmodel.LedgerUiState

@Composable
fun MoneyScreen(
    uiState: LedgerUiState,
    onSaveTx: (type: String, date: String, amount: Double, category: String, note: String) -> Unit,
    onStartEditTx: (MoneyTxEntity) -> Unit,
    onCancelEditTx: () -> Unit,
    onDeleteTx: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    val cur = uiState.cfg.cur
    val editing = uiState.editingTx

    var txType by remember { mutableStateOf("out") }
    var date by remember { mutableStateOf(WorkCalculator.todayDate()) }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AppConstants.EXPENSE_CATEGORIES.first()) }
    var note by remember { mutableStateOf("") }
    var catMenuExpanded by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<MoneyTxEntity?>(null) }

    val categories = remember(txType) {
        if (txType == "in") AppConstants.INCOME_CATEGORIES else AppConstants.EXPENSE_CATEGORIES
    }

    LaunchedEffect(editing) {
        if (editing != null) {
            txType = editing.type
            date = editing.date
            amountText = editing.amount.toString()
            category = editing.category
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
                    label = "دخل إضافي — ${uiState.periodNoun}",
                    value = WorkCalculator.formatMoney(uiState.extraIncome, cur),
                    valueColor = c.green,
                    modifier = Modifier.weight(1f)
                )
                StatSummaryCard(
                    label = "مصاريف شخصية — ${uiState.periodNoun}",
                    value = WorkCalculator.formatMoney(uiState.personalExpenses, cur),
                    valueColor = c.red,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            LedgerPanel(isEditing = editing != null) {
                Text(
                    text = if (editing != null) "✎ تعديل حركة مالية" else "＋ تسجيل حركة مالية",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (editing != null) {
                    EditBanner("أنت دلوقتي بتعدّل حركة مسجّلة. عدّل واضغط «حفظ التعديلات».")
                }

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
                    listOf("out" to "مصروف شخصي", "in" to "دخل إضافي").forEach { (key, label) ->
                        val selected = txType == key
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (txType != key) {
                                        txType = key
                                        category = if (key == "in") {
                                            AppConstants.INCOME_CATEGORIES.first()
                                        } else {
                                            AppConstants.EXPENSE_CATEGORIES.first()
                                        }
                                    }
                                }
                                .testTag("tx_type_$key"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                if (key == "in") c.greenBadgeBg else c.redBadgeBg
                            } else c.inputBg,
                            border = BorderStroke(
                                1.dp,
                                if (selected) {
                                    if (key == "in") c.green else c.red
                                } else c.border
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        if (key == "in") c.greenBadgeText else c.redBadgeText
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
                    DatePickerField(
                        label = "التاريخ",
                        dateStr = date,
                        onDateSelected = { date = it },
                        modifier = Modifier.weight(1f),
                        testTag = "tx_date_picker"
                    )
                    LedgerTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = "المبلغ ($cur)",
                        placeholder = "0.00",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "tx_amount_input"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "التصنيف",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                        Box {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { catMenuExpanded = true }
                                    .testTag("tx_category_dropdown"),
                                shape = RoundedCornerShape(10.dp),
                                color = c.inputBg,
                                border = BorderStroke(1.dp, c.border)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = c.textPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "اختر التصنيف",
                                        tint = c.gold
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = catMenuExpanded,
                                onDismissRequest = { catMenuExpanded = false }
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            category = cat
                                            catMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    LedgerTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = "ملاحظة (اختياري)",
                        placeholder = "فاتورة الكهرباء",
                        modifier = Modifier.weight(1f),
                        testTag = "tx_note_input"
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
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0.0) {
                                onSaveTx(txType, date, amt, category, note)
                                amountText = ""
                                note = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "tx_save_button"
                    )
                    SecondarySlateButton(
                        text = "تفريغ",
                        onClick = {
                            if (editing != null) onCancelEditTx()
                            amountText = ""
                            note = ""
                        },
                        testTag = "tx_reset_button"
                    )
                    if (editing != null) {
                        SecondarySlateButton(
                            text = "إلغاء",
                            onClick = {
                                onCancelEditTx()
                                amountText = ""
                                note = ""
                                date = WorkCalculator.todayDate()
                            },
                            testTag = "tx_cancel_edit_button"
                        )
                    }
                }
            }
        }

        item {
            Column {
                Text(
                    text = "سجل الدخل والمصاريف الأخرى (${uiState.filteredTransactions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Text(
                    text = "بيعرض فترة ${uiState.periodNoun} (${uiState.periodStart} ← ${uiState.periodEnd})",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
        }

        if (uiState.filteredTransactions.isEmpty()) {
            item {
                LedgerPanel {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "لا توجد حركات",
                            tint = c.textMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "لسه مفيش حركات مسجلة في الفترة دي.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredTransactions, key = { it.id }) { tx ->
                TransactionCard(
                    tx = tx,
                    currency = cur,
                    isEditing = editing?.id == tx.id,
                    onEdit = { onStartEditTx(tx) },
                    onDelete = { deleteCandidate = tx }
                )
            }
        }
    }

    deleteCandidate?.let { tx ->
        LedgerConfirmDialog(
            title = "حذف الحركة",
            message = "تحذف حركة «${tx.category}» بقيمة ${WorkCalculator.formatMoney(tx.amount, cur)}؟",
            confirmText = "حذف",
            isDestructive = true,
            onConfirm = {
                onDeleteTx(tx.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@Composable
private fun TransactionCard(
    tx: MoneyTxEntity,
    currency: String,
    isEditing: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val c = LocalLedgerColors.current
    val isIn = tx.type == "in"
    LedgerPanel(isEditing = isEditing) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isIn) c.greenBadgeBg else c.redBadgeBg
                    ) {
                        Text(
                            text = if (isIn) "دخل" else "مصروف",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isIn) c.greenBadgeText else c.redBadgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = tx.category,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${WorkCalculator.arabicDayName(tx.date)} • ${tx.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.gold
                )
                if (tx.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted
                    )
                }
            }
            Text(
                text = WorkCalculator.formatMoney(tx.amount, currency),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isIn) c.green else c.red
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("edit_tx_${tx.id}")
            ) {
                Icon(Icons.Default.Edit, contentDescription = "تعديل الحركة", tint = c.gold)
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("delete_tx_${tx.id}")
            ) {
                Icon(Icons.Default.Delete, contentDescription = "حذف الحركة", tint = c.dangerText)
            }
        }
    }
}
