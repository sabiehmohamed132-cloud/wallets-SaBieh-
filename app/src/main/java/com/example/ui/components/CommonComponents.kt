package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ReportPeriod
import com.example.data.model.WorkCalculator
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.PlusJakartaFontFamily
import java.util.Calendar
import java.util.Locale

@Composable
fun SaBiehBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val c = LocalLedgerColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(c.bgTopGlow, c.bgBase, c.bgBase)
                )
            )
    ) {
        content()
    }
}

@Composable
fun LedgerPanel(
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = LocalLedgerColors.current
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (isEditing) c.goldBright else c.border
    val borderWidth = if (isEditing) 1.5.dp else 1.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(c.cardTop, c.cardBottom)
                )
            )
            .border(borderWidth, borderColor, shape)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun TopBrandHeader(
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(c.goldBright, c.goldDeep)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "S",
                    color = c.onGold,
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "SaBieh Work",
                    style = MaterialTheme.typography.titleLarge,
                    color = c.textPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "دفتر الشغل والدخل والمصروفات",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, c.border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.OfflinePin,
                    contentDescription = "يعمل بدون إنترنت",
                    tint = c.gold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "بدون إنترنت",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.gold
                )
            }
        }
    }
}

@Composable
fun HeroStatsSection(
    periodLabel: String,
    totalIncome: Double,
    totalOutgo: Double,
    grandNet: Double,
    selectedPeriod: ReportPeriod,
    onSelectPeriod: (ReportPeriod) -> Unit,
    modifier: Modifier = Modifier,
    currency: String = "ج"
) {
    val c = LocalLedgerColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReportPeriod.entries.forEach { period ->
                val selected = period == selectedPeriod
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectPeriod(period) }
                        .testTag("period_chip_${period.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) c.goldBright else c.secondaryButtonBg,
                    border = BorderStroke(1.dp, if (selected) c.goldBright else c.border)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = period.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) c.onGold else c.textMuted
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
            StatSummaryCard(
                label = "إجمالي الدخل — $periodLabel",
                value = WorkCalculator.formatMoney(totalIncome, currency),
                valueColor = c.gold,
                modifier = Modifier.weight(1f)
            )
            StatSummaryCard(
                label = "المصروفات والسُلف — $periodLabel",
                value = WorkCalculator.formatMoney(totalOutgo, currency),
                valueColor = c.red,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        StatSummaryCard(
            label = "الصافي — $periodLabel",
            value = WorkCalculator.formatMoney(grandNet, currency),
            valueColor = if (grandNet >= 0) c.green else c.red,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun StatSummaryCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    LedgerPanel(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EditBanner(text: String) {
    val c = LocalLedgerColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(11.dp),
        color = c.warnContainer,
        border = BorderStroke(1.dp, c.warnBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = c.goldBright,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun LedgerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    testTag: String = ""
) {
    val c = LocalLedgerColors.current
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, color = c.textMuted.copy(alpha = 0.55f), style = MaterialTheme.typography.bodyMedium) }
            } else null,
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = c.inputBg,
                unfocusedContainerColor = c.inputBg,
                focusedBorderColor = c.goldBright,
                unfocusedBorderColor = c.border,
                focusedTextColor = c.textPrimary,
                unfocusedTextColor = c.textPrimary,
                cursorColor = c.goldBright
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    dateStr: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    showDayHint: Boolean = true,
    allowClear: Boolean = false,
    testTag: String = ""
) {
    val c = LocalLedgerColors.current
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { showDialog = true }
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
            shape = RoundedCornerShape(10.dp),
            color = c.inputBg,
            border = BorderStroke(1.dp, c.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dateStr.ifBlank { "اختر التاريخ" },
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = PlusJakartaFontFamily),
                    color = if (dateStr.isBlank()) c.textMuted else c.textPrimary
                )
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "اختيار التاريخ",
                    tint = c.gold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (showDayHint && dateStr.isNotBlank()) {
            val dayName = WorkCalculator.arabicDayName(dateStr)
            if (dayName.isNotEmpty()) {
                Text(
                    text = "اليوم: $dayName",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.gold,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
        }
    }

    if (showDialog) {
        val initialMillis = remember(dateStr) {
            val cal = WorkCalculator.parseYmd(dateStr) ?: Calendar.getInstance()
            val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
            utc.set(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
            utc.set(Calendar.MILLISECOND, 0)
            utc.timeInMillis
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            val formatted = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                utc.get(Calendar.YEAR),
                                utc.get(Calendar.MONTH) + 1,
                                utc.get(Calendar.DAY_OF_MONTH)
                            )
                            onDateSelected(formatted)
                        }
                        showDialog = false
                    }
                ) {
                    Text("تأكيد", color = c.goldBright)
                }
            },
            dismissButton = {
                Row {
                    if (allowClear && dateStr.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onDateSelected("")
                                showDialog = false
                            }
                        ) {
                            Text("مسح", color = c.red)
                        }
                    }
                    TextButton(onClick = { showDialog = false }) {
                        Text("إلغاء", color = c.textMuted)
                    }
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerField(
    label: String,
    timeStr: String,
    onTimeSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val c = LocalLedgerColors.current
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { showDialog = true }
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
            shape = RoundedCornerShape(10.dp),
            color = c.inputBg,
            border = BorderStroke(1.dp, c.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = PlusJakartaFontFamily),
                    color = c.textPrimary
                )
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = "اختيار الوقت",
                    tint = c.gold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showDialog) {
        val parts = timeStr.split(":")
        val initHour = (parts.getOrNull(0)?.toIntOrNull() ?: 8).coerceIn(0, 23)
        val initMin = (parts.getOrNull(1)?.toIntOrNull() ?: 30).coerceIn(0, 59)
        val state = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = c.cardBottom,
            title = { Text(label, color = c.textPrimary, style = MaterialTheme.typography.titleMedium) },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimeSelected(String.format(Locale.US, "%02d:%02d", state.hour, state.minute))
                        showDialog = false
                    }
                ) {
                    Text("تأكيد", color = c.goldBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("إلغاء", color = c.textMuted)
                }
            }
        )
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val c = LocalLedgerColors.current
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.goldBright,
            contentColor = c.onGold
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondarySlateButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color? = null,
    testTag: String = ""
) {
    val c = LocalLedgerColors.current
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = c.secondaryButtonBg,
            contentColor = textColor ?: c.textPrimary
        ),
        border = BorderStroke(1.dp, c.border),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val c = LocalLedgerColors.current
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = c.dangerContainer,
            contentColor = c.dangerText
        ),
        border = BorderStroke(1.dp, c.dangerBorder),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun LedgerConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String = "إلغاء",
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalLedgerColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardBottom,
        title = { Text(title, color = c.textPrimary, style = MaterialTheme.typography.titleMedium) },
        text = { Text(message, color = c.textMuted, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = if (isDestructive) c.dangerText else c.goldBright)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissText, color = c.textMuted)
            }
        }
    )
}
