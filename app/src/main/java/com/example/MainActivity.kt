package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.SaBiehBackground
import com.example.ui.screens.DebtsScreen
import com.example.ui.screens.MoneyScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.WorkScreen
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.SaBiehWorkTheme
import com.example.ui.viewmodel.LedgerViewModel

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    WORK("الشغل", Icons.Filled.Work, Icons.Outlined.WorkOutline, "nav_work"),
    MONEY("الحركات", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_money"),
    DEBTS("الديون", Icons.Filled.CreditCard, Icons.Outlined.CreditCard, "nav_debts"),
    NOTES("الملاحظات", Icons.Filled.EditNote, Icons.Outlined.EditNote, "nav_notes"),
    REPORTS("التقارير", Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_reports")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SaBiehWorkTheme {
                SaBiehWorkApp()
            }
        }
    }
}

@Composable
fun SaBiehWorkApp(
    viewModel: LedgerViewModel = viewModel()
) {
    val c = LocalLedgerColors.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.WORK) }
    var showReminders by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = showReminders || currentTab != AppTab.WORK) {
        if (showReminders) {
            showReminders = false
        } else {
            currentTab = AppTab.WORK
        }
    }

    SaBiehBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = c.cardBottom,
                            contentColor = c.textPrimary,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = !showReminders && tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        showReminders = false
                                        currentTab = tab
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = c.onGold,
                                        selectedTextColor = c.goldBright,
                                        indicatorColor = c.goldBright,
                                        unselectedIconColor = c.textMuted,
                                        unselectedTextColor = c.textMuted
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = c.cardBottom,
                            contentColor = c.textPrimary,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = !showReminders && tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        showReminders = false
                                        currentTab = tab
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = c.onGold,
                                        selectedTextColor = c.goldBright,
                                        indicatorColor = c.goldBright,
                                        unselectedIconColor = c.textMuted,
                                        unselectedTextColor = c.textMuted
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        if (showReminders) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { showReminders = false },
                                        modifier = Modifier.testTag("reminders_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "رجوع للشغل",
                                            tint = c.goldBright
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "رجوع إلى الشغل",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.goldBright
                                    )
                                }
                                RemindersScreen(
                                    uiState = uiState,
                                    onSaveReminder = viewModel::saveReminder,
                                    onStartEditReminder = viewModel::startEditReminder,
                                    onCancelEditReminder = viewModel::cancelEditReminder,
                                    onDeleteReminder = viewModel::deleteReminder,
                                    onMarkPaid = viewModel::markReminderPaid,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            when (currentTab) {
                                AppTab.WORK -> WorkScreen(
                                    uiState = uiState,
                                    onSelectPeriod = viewModel::setPeriod,
                                    onSaveWork = viewModel::saveWorkRecord,
                                    onStartEditWork = viewModel::startEditWork,
                                    onCancelEditWork = viewModel::cancelEditWork,
                                    onDeleteWork = viewModel::deleteWorkRecord,
                                    onUpdateWageConfig = { cfg ->
                                        viewModel.updateWageConfig(cfg)
                                        viewModel.emitMessage("تم تحديث إعدادات الأجر والعملة")
                                    },
                                    onOpenReminders = { showReminders = true }
                                )

                                AppTab.MONEY -> MoneyScreen(
                                    uiState = uiState,
                                    onSaveTx = viewModel::saveTransaction,
                                    onStartEditTx = viewModel::startEditTx,
                                    onCancelEditTx = viewModel::cancelEditTx,
                                    onDeleteTx = viewModel::deleteTransaction
                                )

                                AppTab.DEBTS -> DebtsScreen(
                                    uiState = uiState,
                                    onSaveDebt = viewModel::saveDebt,
                                    onStartEditDebt = viewModel::startEditDebt,
                                    onCancelEditDebt = viewModel::cancelEditDebt,
                                    onDeleteDebt = viewModel::deleteDebt,
                                    onRecordPayment = viewModel::recordDebtPayment
                                )

                                AppTab.NOTES -> NotesScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::setNoteSearchQuery,
                                    onSaveNote = viewModel::saveNote,
                                    onDeleteNote = viewModel::deleteNote
                                )

                                AppTab.REPORTS -> ReportsScreen(
                                    uiState = uiState,
                                    onSelectPeriod = viewModel::setPeriod,
                                    onSelectWeekDate = viewModel::setWeekDate,
                                    onSelectMonthYear = viewModel::setMonthYear,
                                    onSelectYear = viewModel::setYear,
                                    onResetCurrentPeriod = viewModel::resetToCurrentPeriod,
                                    onExportWorkCsv = viewModel::exportWorkCsvAll,
                                    onExportMoneyCsv = viewModel::exportMoneyCsvAll,
                                    onExportBackupJson = viewModel::exportBackupJson,
                                    onImportBackupJson = { json -> viewModel.importBackupJson(json) },
                                    onClearAllData = viewModel::clearAllData,
                                    onNotify = viewModel::emitMessage
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
