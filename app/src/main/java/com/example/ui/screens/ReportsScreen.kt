package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ReportPeriod
import com.example.data.model.WorkCalculator
import com.example.ui.components.DangerButton
import com.example.ui.components.DatePickerField
import com.example.ui.components.LedgerConfirmDialog
import com.example.ui.components.LedgerPanel
import com.example.ui.components.SecondarySlateButton
import com.example.ui.components.StatSummaryCard
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.viewmodel.LedgerUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun ReportsScreen(
    uiState: LedgerUiState,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onSelectWeekDate: (String) -> Unit,
    onSelectMonthYear: (String) -> Unit,
    onSelectYear: (Int) -> Unit,
    onResetCurrentPeriod: () -> Unit,
    onExportWorkCsv: suspend () -> String,
    onExportMoneyCsv: suspend () -> String,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: suspend (String) -> Unit,
    onClearAllData: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    val cur = uiState.cfg.cur
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showClearConfirm by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    val workCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val csv = onExportWorkCsv()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess {
                    onNotify("تم تصدير ملف أيام الشغل (CSV)")
                }.onFailure {
                    onNotify("تعذر حفظ الملف")
                }
            }
        }
    }

    val moneyCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val csv = onExportMoneyCsv()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess {
                    onNotify("تم تصدير ملف الحركات (CSV)")
                }.onFailure {
                    onNotify("تعذر حفظ الملف")
                }
            }
        }
    }

    val backupJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess {
                    onNotify("تم حفظ النسخة الاحتياطية (JSON)")
                }.onFailure {
                    onNotify("تعذر حفظ النسخة الاحتياطية")
                }
            }
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                if (!content.isNullOrBlank()) {
                    pendingRestoreJson = content
                } else {
                    onNotify("تعذر قراءة الملف")
                }
            }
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
            LedgerPanel {
                Text(
                    text = "ملخص الدخل والتقارير",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReportPeriod.entries.forEach { period ->
                        val selected = period == uiState.filter.period
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectPeriod(period) }
                                .testTag("report_period_${period.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) c.goldBright else c.secondaryButtonBg,
                            border = BorderStroke(1.dp, if (selected) c.goldBright else c.border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = period.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) c.onGold else c.textMuted
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (uiState.filter.period) {
                    ReportPeriod.WEEK -> {
                        DatePickerField(
                            label = "اختار أي يوم من الأسبوع (${uiState.periodStart} ← ${uiState.periodEnd})",
                            dateStr = uiState.filter.weekDate,
                            onDateSelected = onSelectWeekDate,
                            showDayHint = true,
                            testTag = "report_week_picker"
                        )
                    }

                    ReportPeriod.MONTH -> {
                        MonthYearStepper(
                            yearMonth = uiState.filter.monthYear,
                            onChange = onSelectMonthYear
                        )
                    }

                    ReportPeriod.YEAR -> {
                        YearStepper(
                            year = uiState.filter.year,
                            onChange = onSelectYear
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                SecondarySlateButton(
                    text = "الفترة الحالية",
                    onClick = onResetCurrentPeriod,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "report_current_period_button"
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatSummaryCard(
                        label = "أيام العمل",
                        value = uiState.filteredWork.size.toString(),
                        valueColor = c.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatSummaryCard(
                        label = "إجمالي الساعات",
                        value = WorkCalculator.formatHours(uiState.totalMinutes),
                        valueColor = c.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatSummaryCard(
                        label = "ساعات إضافي",
                        value = WorkCalculator.formatHours(uiState.extraMinutes),
                        valueColor = c.gold,
                        modifier = Modifier.weight(1f)
                    )
                    StatSummaryCard(
                        label = "صافي الشغل — ${uiState.periodNoun}",
                        value = WorkCalculator.formatMoney(uiState.workNet, cur),
                        valueColor = c.green,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatSummaryCard(
                        label = "مصروفات الشغل",
                        value = WorkCalculator.formatMoney(uiState.workExpenses, cur),
                        valueColor = c.red,
                        modifier = Modifier.weight(1f)
                    )
                    StatSummaryCard(
                        label = "سُلف وخصومات",
                        value = WorkCalculator.formatMoney(uiState.workAdvances, cur),
                        valueColor = c.red,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatSummaryCard(
                        label = "دخل إضافي",
                        value = WorkCalculator.formatMoney(uiState.extraIncome, cur),
                        valueColor = c.green,
                        modifier = Modifier.weight(1f)
                    )
                    StatSummaryCard(
                        label = "مصاريف شخصية",
                        value = WorkCalculator.formatMoney(uiState.personalExpenses, cur),
                        valueColor = c.red,
                        modifier = Modifier.weight(1f)
                    )
                }

                StatSummaryCard(
                    label = "الصافي الكلي (شغل + إضافي − شخصي)",
                    value = WorkCalculator.formatMoney(uiState.grandNet, cur),
                    valueColor = c.goldBright,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (uiState.categoryBreakdown.isNotEmpty()) {
            item {
                LedgerPanel {
                    Text(
                        text = "المصاريف الشخصية حسب التصنيف",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    uiState.categoryBreakdown.forEach { cat ->
                        Column(modifier = Modifier.padding(bottom = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cat.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textPrimary
                                )
                                Text(
                                    text = WorkCalculator.formatMoney(cat.amount, cur),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = PlusJakartaFontFamily),
                                    color = c.red
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { cat.fraction },
                                color = c.red,
                                trackColor = c.inputBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }

        item {
            LedgerPanel {
                Text(
                    text = "التصدير والنسخ الاحتياطي",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondarySlateButton(
                        text = "تصدير أيام الشغل",
                        onClick = { workCsvLauncher.launch("SaBieh-Work.csv") },
                        modifier = Modifier.weight(1f),
                        testTag = "export_work_csv_button"
                    )
                    SecondarySlateButton(
                        text = "تصدير الحركات",
                        onClick = { moneyCsvLauncher.launch("SaBieh-Money.csv") },
                        modifier = Modifier.weight(1f),
                        testTag = "export_money_csv_button"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondarySlateButton(
                        text = "نسخة احتياطية كاملة",
                        onClick = { backupJsonLauncher.launch("SaBieh-Work-backup.json") },
                        modifier = Modifier.weight(1f),
                        testTag = "backup_json_button"
                    )
                    SecondarySlateButton(
                        text = "استرجاع نسخة",
                        onClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f),
                        testTag = "restore_json_button"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                DangerButton(
                    text = "مسح كل البيانات",
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "clear_all_data_button"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "الحفظ تلقائي على الجهاز بدون إنترنت. اعمل نسخة احتياطية JSON من وقت للتاني، وتقدر تسترجعها أو تنقلها من نسخة الويب.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "✓ البيانات محفوظة تلقائياً على الجهاز",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.green
                )
            }
        }
    }

    if (showClearConfirm) {
        LedgerConfirmDialog(
            title = "مسح كل البيانات",
            message = "مسح كل البيانات نهائياً من الجهاز؟ لا يمكن التراجع بعد المسح.",
            confirmText = "مسح الكل",
            isDestructive = true,
            onConfirm = {
                onClearAllData()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }

    pendingRestoreJson?.let { json ->
        LedgerConfirmDialog(
            title = "استرجاع نسخة احتياطية",
            message = "هيتم إضافة بيانات النسخة للبيانات الحالية بدون حذف الموجود. متأكد؟",
            confirmText = "استرجاع",
            onConfirm = {
                pendingRestoreJson = null
                scope.launch { onImportBackupJson(json) }
            },
            onDismiss = { pendingRestoreJson = null }
        )
    }
}

@Composable
private fun MonthYearStepper(
    yearMonth: String,
    onChange: (String) -> Unit
) {
    val c = LocalLedgerColors.current
    val parts = yearMonth.split("-")
    val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
    val month = (parts.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 12)

    fun shift(delta: Int) {
        var m = month + delta
        var y = year
        while (m > 12) {
            m -= 12
            y += 1
        }
        while (m < 1) {
            m += 12
            y -= 1
        }
        onChange(String.format(Locale.US, "%04d-%02d", y.coerceIn(2000, 2100), m))
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = c.inputBg,
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { shift(-1) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "الشهر السابق", tint = c.gold)
            }
            Text(
                text = "الشهر: $yearMonth",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = c.textPrimary
            )
            IconButton(onClick = { shift(1) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.Add, contentDescription = "الشهر التالي", tint = c.gold)
            }
        }
    }
}

@Composable
private fun YearStepper(
    year: Int,
    onChange: (Int) -> Unit
) {
    val c = LocalLedgerColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = c.inputBg,
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onChange((year - 1).coerceAtLeast(2000)) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "السنة السابقة", tint = c.gold)
            }
            Text(
                text = "السنة: $year",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = c.textPrimary
            )
            IconButton(onClick = { onChange((year + 1).coerceAtMost(2100)) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.Add, contentDescription = "السنة التالية", tint = c.gold)
            }
        }
    }
}
