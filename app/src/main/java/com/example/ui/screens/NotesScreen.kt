package com.example.ui.screens

import android.graphics.Typeface
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.text.HtmlCompat
import com.example.data.model.AppConstants
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteDisplay
import com.example.data.model.NoteEntity
import com.example.data.model.WorkCalculator
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LedgerConfirmDialog
import com.example.ui.components.LedgerPanel
import com.example.ui.components.SecondarySlateButton
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.viewmodel.LedgerUiState

private val HIGHLIGHT_BG = Color(0xFF8A6D1A)

@Composable
fun NotesScreen(
    uiState: LedgerUiState,
    onSearchChange: (String) -> Unit,
    onSaveNote: (NoteEntity) -> Unit,
    onDeleteNote: (id: String, showToast: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalLedgerColors.current
    var activeNote by remember { mutableStateOf<NoteEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        LedgerPanel {
            Text(
                text = "📝 الملاحظات",
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.noteSearchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        "🔍 ابحث في الملاحظات",
                        color = c.textMuted.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث",
                        tint = c.gold
                    )
                },
                trailingIcon = {
                    if (uiState.noteSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "مسح البحث",
                                tint = c.textMuted
                            )
                        }
                    }
                },
                singleLine = true,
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
                    .testTag("notes_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldPrimaryButton(
                    text = "＋ ملاحظة",
                    onClick = {
                        val now = System.currentTimeMillis()
                        val newNote = NoteEntity(
                            id = now.toString(),
                            title = "",
                            type = "text",
                            html = "",
                            itemsJson = "[]",
                            color = AppConstants.NOTE_COLORS.first(),
                            pin = false,
                            ts = now
                        )
                        onSaveNote(newNote)
                        activeNote = newNote
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "note_new_text_button"
                )
                SecondarySlateButton(
                    text = "☑ قائمة مهام",
                    onClick = {
                        val now = System.currentTimeMillis()
                        val initialItems = listOf(ChecklistItem(text = "", done = false))
                        val newNote = NoteEntity(
                            id = now.toString(),
                            title = "",
                            type = "list",
                            html = "",
                            itemsJson = WorkCalculator.serializeChecklistItems(initialItems),
                            color = AppConstants.NOTE_COLORS.first(),
                            pin = false,
                            ts = now
                        )
                        onSaveNote(newNote)
                        activeNote = newNote
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "note_new_list_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.notes.isEmpty()) {
            LedgerPanel {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = "لا توجد ملاحظات",
                        tint = c.textMuted,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "مفيش ملاحظات — اضغط «＋ ملاحظة» أو «☑ قائمة مهام».",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textMuted
                    )
                }
            }
        } else {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                verticalItemSpacing = 10.dp,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.notes, key = { it.note.id }, span = { StaggeredGridItemSpan.SingleLane }) { item ->
                    NoteGridCard(
                        item = item,
                        currency = uiState.cfg.cur,
                        onClick = { activeNote = item.note }
                    )
                }
            }
        }
    }

    activeNote?.let { note ->
        NoteEditorOverlay(
            initialNote = note,
            currency = uiState.cfg.cur,
            onSave = onSaveNote,
            onDelete = { id, showToast ->
                onDeleteNote(id, showToast)
                activeNote = null
            },
            onClose = { finalNote ->
                val plain = WorkCalculator.notePlainText(finalNote).trim()
                if (finalNote.title.trim().isEmpty() && plain.isEmpty()) {
                    onDeleteNote(finalNote.id, false)
                } else {
                    onSaveNote(finalNote)
                }
                activeNote = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteGridCard(
    item: NoteDisplay,
    currency: String,
    onClick: () -> Unit
) {
    val c = LocalLedgerColors.current
    val n = item.note
    val bgColor = remember(n.color) { parseHexColor(n.color, c.cardTop) }
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp, max = 290.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("note_card_${n.id}"),
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.dp, if (n.pin) c.gold.copy(alpha = 0.7f) else c.border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (n.title.isNotBlank()) {
                    Text(
                        text = n.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (n.pin) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = "مثبّتة",
                        tint = c.goldBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (n.type == "list") {
                if (item.items.isNotEmpty()) {
                    if (n.title.isNotBlank()) Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        item.items.take(6).forEach { ci ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (ci.done) 0.5f else 1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (ci.done) "☑" else "☐",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textPrimary
                                )
                                Text(
                                    text = ci.text.ifBlank { " " },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textDecoration = if (ci.done) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = c.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (ci.amount > 0.0) {
                                    Text(
                                        text = WorkCalculator.formatCompactNumber(ci.amount),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = c.goldBright
                                    )
                                }
                            }
                        }
                        if (item.items.size > 6) {
                            Text(
                                text = "+${item.items.size - 6} أخرى",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                        }
                    }
                    if (item.totalAmount > 0.0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            NoteTotalLabel("الإجمالي", item.totalAmount, currency, c.textMuted, c.goldBright)
                            NoteTotalLabel("تم", item.doneAmount, currency, c.textMuted, c.goldBright)
                            NoteTotalLabel("المتبقي", item.remainingAmount, currency, c.textMuted, c.goldBright)
                        }
                    }
                }
            } else if (item.plainPreview.isNotBlank()) {
                if (n.title.isNotBlank()) Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.plainPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.formattedTime,
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NoteTotalLabel(
    label: String,
    value: Double,
    currency: String,
    labelColor: Color,
    valueColor: Color
) {
    Text(
        text = buildAnnotatedString {
            append("$label ")
            withStyle(SpanStyle(color = valueColor, fontWeight = FontWeight.Bold)) {
                append("${WorkCalculator.formatCompactNumber(value)} $currency")
            }
        },
        style = MaterialTheme.typography.labelSmall,
        color = labelColor
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteEditorOverlay(
    initialNote: NoteEntity,
    currency: String,
    onSave: (NoteEntity) -> Unit,
    onDelete: (id: String, showToast: Boolean) -> Unit,
    onClose: (NoteEntity) -> Unit
) {
    val c = LocalLedgerColors.current

    var title by remember(initialNote.id) { mutableStateOf(initialNote.title) }
    var noteType by remember(initialNote.id) { mutableStateOf(initialNote.type) }
    var colorHex by remember(initialNote.id) { mutableStateOf(initialNote.color) }
    var pinned by remember(initialNote.id) { mutableStateOf(initialNote.pin) }
    var timestamp by remember(initialNote.id) { mutableLongStateOf(initialNote.ts) }

    var bodyField by remember(initialNote.id) {
        val initialAnnotated = htmlToAnnotatedString(initialNote.html)
        mutableStateOf(
            TextFieldValue(
                annotatedString = initialAnnotated,
                selection = TextRange(initialAnnotated.length)
            )
        )
    }

    var checklistItems by remember(initialNote.id) {
        val parsed = WorkCalculator.parseChecklistItems(initialNote.itemsJson)
        mutableStateOf(parsed.ifEmpty { listOf(ChecklistItem("", 0.0, false)) })
    }
    var amountTexts by remember(initialNote.id) {
        val parsed = WorkCalculator.parseChecklistItems(initialNote.itemsJson)
            .ifEmpty { listOf(ChecklistItem("", 0.0, false)) }
        mutableStateOf(parsed.map { if (it.amount > 0.0) WorkCalculator.formatCompactNumber(it.amount) else "" })
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showExtractConfirm by remember { mutableStateOf(false) }

    fun syncChecklist(next: List<ChecklistItem>) {
        checklistItems = next
        amountTexts = next.map { if (it.amount > 0.0) WorkCalculator.formatCompactNumber(it.amount) else "" }
        timestamp = System.currentTimeMillis()
    }

    fun buildCurrentNote(updateTimestamp: Boolean = true): NoteEntity {
        val ts = if (updateTimestamp) System.currentTimeMillis() else timestamp
        if (updateTimestamp) timestamp = ts
        val html = if (noteType == "text") {
            annotatedStringToHtml(bodyField.annotatedString)
        } else {
            initialNote.html
        }
        val itemsJson = if (noteType == "list") {
            WorkCalculator.serializeChecklistItems(checklistItems)
        } else {
            initialNote.itemsJson
        }
        return NoteEntity(
            id = initialNote.id,
            title = title,
            type = noteType,
            html = html,
            itemsJson = itemsJson,
            color = colorHex,
            pin = pinned,
            ts = ts
        )
    }

    // Auto-save whenever content changes
    LaunchedEffect(title, noteType, bodyField.annotatedString, checklistItems, colorHex, pinned) {
        kotlinx.coroutines.delay(350)
        onSave(buildCurrentNote(updateTimestamp = false))
    }

    fun closeEditor() {
        onClose(buildCurrentNote(updateTimestamp = false))
    }

    val bgColor = remember(colorHex) { parseHexColor(colorHex, c.cardTop) }

    Dialog(
        onDismissRequest = { closeEditor() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { closeEditor() }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            color = bgColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SecondarySlateButton(
                        text = "← رجوع",
                        onClick = { closeEditor() },
                        testTag = "note_editor_back"
                    )
                    Text(
                        text = WorkCalculator.formatNoteTimestamp(timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                pinned = !pinned
                                onSave(buildCurrentNote(updateTimestamp = true))
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("note_editor_pin")
                        ) {
                            Icon(
                                imageVector = if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (pinned) "إلغاء التثبيت" else "تثبيت",
                                tint = if (pinned) c.goldBright else c.textMuted
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("note_editor_delete")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "حذف الملاحظة",
                                tint = c.dangerText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title input
                BasicTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        timestamp = System.currentTimeMillis()
                    },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        color = c.textPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(c.goldBright),
                    singleLine = true,
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            if (title.isEmpty()) {
                                Text(
                                    text = "العنوان",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = c.textMuted.copy(alpha = 0.6f)
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_editor_title")
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                Spacer(modifier = Modifier.height(10.dp))

                // Formatting & Convert toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (noteType == "text") {
                        FormatChip("B", FontWeight.Bold) {
                            bodyField = toggleSpanStyle(bodyField, SpanStyle(fontWeight = FontWeight.Bold))
                            timestamp = System.currentTimeMillis()
                        }
                        FormatChip("I", fontStyle = FontStyle.Italic) {
                            bodyField = toggleSpanStyle(bodyField, SpanStyle(fontStyle = FontStyle.Italic))
                            timestamp = System.currentTimeMillis()
                        }
                        FormatChip("U", textDecoration = TextDecoration.Underline) {
                            bodyField = toggleSpanStyle(bodyField, SpanStyle(textDecoration = TextDecoration.Underline))
                            timestamp = System.currentTimeMillis()
                        }
                        FormatChip("S", textDecoration = TextDecoration.LineThrough) {
                            bodyField = toggleSpanStyle(bodyField, SpanStyle(textDecoration = TextDecoration.LineThrough))
                            timestamp = System.currentTimeMillis()
                        }
                        FormatChip("• نقاط") {
                            bodyField = insertBulletAtCursor(bodyField)
                            timestamp = System.currentTimeMillis()
                        }
                        FormatChip("🖍 تظليل") {
                            bodyField = toggleSpanStyle(bodyField, SpanStyle(background = HIGHLIGHT_BG))
                            timestamp = System.currentTimeMillis()
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (noteType == "text") {
                                    val lines = bodyField.text
                                        .split("\n")
                                        .map { it.trim().removePrefix("• ").trim() }
                                        .filter { it.isNotEmpty() }
                                    val next = if (lines.isEmpty()) {
                                        listOf(ChecklistItem("", 0.0, false))
                                    } else {
                                        lines.map { ChecklistItem(it, 0.0, false) }
                                    }
                                    syncChecklist(next)
                                    noteType = "list"
                                } else {
                                    val combined = checklistItems
                                        .filter { it.text.isNotBlank() || it.amount > 0.0 }
                                        .joinToString("\n") { item ->
                                            val amtPart = if (item.amount > 0.0) {
                                                " — ${WorkCalculator.formatCompactNumber(item.amount)}"
                                            } else ""
                                            item.text.trim() + amtPart
                                        }
                                    bodyField = TextFieldValue(
                                        annotatedString = AnnotatedString(combined),
                                        selection = TextRange(combined.length)
                                    )
                                    noteType = "text"
                                    timestamp = System.currentTimeMillis()
                                }
                            }
                            .testTag("note_convert_type"),
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckBox,
                                contentDescription = null,
                                tint = c.goldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "☑ ⇄ قائمة",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.textPrimary
                            )
                        }
                    }

                    if (noteType == "list") {
                        FormatChip(
                            label = "🪄 استخراج المبالغ",
                            fontWeight = FontWeight.Bold,
                            onClick = { showExtractConfirm = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Body or Checklist
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (noteType == "text") {
                        BasicTextField(
                            value = bodyField,
                            onValueChange = {
                                bodyField = it
                                timestamp = System.currentTimeMillis()
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = c.textPrimary,
                                lineHeight = 26.sp
                            ),
                            cursorBrush = SolidColor(c.goldBright),
                            decorationBox = { inner ->
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (bodyField.text.isEmpty()) {
                                        Text(
                                            text = "اكتب هنا...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = c.textMuted.copy(alpha = 0.6f)
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("note_editor_body")
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(checklistItems.size) { index ->
                                val item = checklistItems[index]
                                val amtText = amountTexts.getOrElse(index) {
                                    if (item.amount > 0.0) WorkCalculator.formatCompactNumber(item.amount) else ""
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Checkbox(
                                            checked = item.done,
                                            onCheckedChange = { checked ->
                                                checklistItems = checklistItems.toMutableList().also {
                                                    it[index] = item.copy(done = checked)
                                                }
                                                timestamp = System.currentTimeMillis()
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = c.goldBright,
                                                checkmarkColor = c.onGold,
                                                uncheckedColor = c.textMuted
                                            )
                                        )
                                        BasicTextField(
                                            value = item.text,
                                            onValueChange = { newText ->
                                                checklistItems = checklistItems.toMutableList().also {
                                                    it[index] = item.copy(text = newText)
                                                }
                                                timestamp = System.currentTimeMillis()
                                            },
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                color = c.textPrimary,
                                                textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                                            ),
                                            cursorBrush = SolidColor(c.goldBright),
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                            keyboardActions = KeyboardActions(
                                                onNext = {
                                                    val nextItems = checklistItems.toMutableList().also {
                                                        it.add(index + 1, ChecklistItem("", 0.0, false))
                                                    }
                                                    val nextTexts = amountTexts.toMutableList().also {
                                                        while (it.size < checklistItems.size) it.add("")
                                                        it.add(index + 1, "")
                                                    }
                                                    checklistItems = nextItems
                                                    amountTexts = nextTexts
                                                    timestamp = System.currentTimeMillis()
                                                }
                                            ),
                                            decorationBox = { inner ->
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .alpha(if (item.done) 0.5f else 1f)
                                                        .padding(vertical = 8.dp)
                                                ) {
                                                    if (item.text.isEmpty()) {
                                                        Text(
                                                            text = "المهمة",
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            color = c.textMuted.copy(alpha = 0.5f)
                                                        )
                                                    }
                                                    inner()
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        BasicTextField(
                                            value = amtText,
                                            onValueChange = { raw ->
                                                val parsed = raw.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                                amountTexts = amountTexts.toMutableList().also { list ->
                                                    while (list.size < checklistItems.size) list.add("")
                                                    list[index] = raw
                                                }
                                                checklistItems = checklistItems.toMutableList().also { list ->
                                                    list[index] = item.copy(amount = parsed)
                                                }
                                                timestamp = System.currentTimeMillis()
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                color = c.goldBright,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            ),
                                            cursorBrush = SolidColor(c.goldBright),
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            decorationBox = { inner ->
                                                Box(
                                                    modifier = Modifier
                                                        .width(84.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(Color.Black.copy(alpha = 0.28f))
                                                        .border(
                                                            1.dp,
                                                            Color.White.copy(alpha = 0.12f),
                                                            RoundedCornerShape(10.dp)
                                                        )
                                                        .alpha(if (item.done) 0.5f else 1f)
                                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (amtText.isEmpty()) {
                                                        Text(
                                                            text = "المبلغ",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = c.textMuted.copy(alpha = 0.55f)
                                                        )
                                                    }
                                                    inner()
                                                }
                                            }
                                        )
                                        IconButton(
                                            onClick = {
                                                val nextItems = checklistItems.toMutableList().also { list ->
                                                    list.removeAt(index)
                                                }
                                                if (nextItems.isEmpty()) {
                                                    syncChecklist(listOf(ChecklistItem("", 0.0, false)))
                                                } else {
                                                    val nextTexts = amountTexts.toMutableList().also { list ->
                                                        if (index < list.size) list.removeAt(index)
                                                    }
                                                    checklistItems = nextItems
                                                    amountTexts = nextTexts
                                                    timestamp = System.currentTimeMillis()
                                                }
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "حذف العنصر",
                                                tint = c.textMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                SecondarySlateButton(
                                    text = "＋ مهمة",
                                    onClick = {
                                        checklistItems = checklistItems + ChecklistItem("", 0.0, false)
                                        amountTexts = amountTexts + ""
                                        timestamp = System.currentTimeMillis()
                                    },
                                    testTag = "note_list_add_item"
                                )
                            }
                            val totalAmt = checklistItems.sumOf { it.amount }
                            if (totalAmt > 0.0) {
                                val doneAmt = checklistItems.filter { it.done }.sumOf { it.amount }
                                val remAmt = totalAmt - doneAmt
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.Black.copy(alpha = 0.24f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                    ) {
                                        FlowRow(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            NoteTotalLabel("الإجمالي", totalAmt, currency, c.textPrimary, c.goldBright)
                                            NoteTotalLabel("تم", doneAmt, currency, c.textPrimary, c.goldBright)
                                            NoteTotalLabel("المتبقي", remAmt, currency, c.textPrimary, c.goldBright)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Spacer(modifier = Modifier.height(10.dp))

                // Color dots picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppConstants.NOTE_COLORS.forEach { hex ->
                        val selected = hex.equals(colorHex, ignoreCase = true)
                        val dotColor = parseHexColor(hex, c.cardTop)
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(
                                    width = if (selected) 2.5.dp else 1.5.dp,
                                    color = if (selected) c.goldBright else Color.White.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    colorHex = hex
                                    timestamp = System.currentTimeMillis()
                                }
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        LedgerConfirmDialog(
            title = "حذف الملاحظة",
            message = "تحذف الملاحظة دي نهائياً؟",
            confirmText = "حذف",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirm = false
                onDelete(initialNote.id, true)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    if (showExtractConfirm) {
        LedgerConfirmDialog(
            title = "استخراج المبالغ",
            message = "هستخرج المبالغ من نص المهام، وأعلّم اللي فيه [v] كمنجز، وأمسح الأسطر الفاضية. موافق؟",
            confirmText = "استخراج",
            onConfirm = {
                showExtractConfirm = false
                syncChecklist(WorkCalculator.extractChecklistAmounts(checklistItems))
            },
            onDismiss = { showExtractConfirm = false }
        )
    }
}

@Composable
private fun FormatChip(
    label: String,
    fontWeight: FontWeight = FontWeight.Bold,
    fontStyle: FontStyle = FontStyle.Normal,
    textDecoration: TextDecoration = TextDecoration.None,
    onClick: () -> Unit
) {
    val c = LocalLedgerColors.current
    Surface(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = fontWeight,
                    fontStyle = fontStyle,
                    textDecoration = textDecoration
                ),
                color = c.textPrimary
            )
        }
    }
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

private fun toggleSpanStyle(value: TextFieldValue, style: SpanStyle): TextFieldValue {
    val start = minOf(value.selection.start, value.selection.end)
    val end = maxOf(value.selection.start, value.selection.end)
    if (start == end) {
        return value
    }
    val updated = buildAnnotatedString {
        append(value.annotatedString)
        addStyle(style, start, end)
    }
    return value.copy(annotatedString = updated)
}

private fun insertBulletAtCursor(value: TextFieldValue): TextFieldValue {
    val pos = value.selection.start.coerceIn(0, value.text.length)
    val prefix = if (pos == 0 || value.text[pos - 1] == '\n') "• " else "\n• "
    val updated = buildAnnotatedString {
        append(value.annotatedString.subSequence(0, pos))
        append(prefix)
        append(value.annotatedString.subSequence(pos, value.text.length))
    }
    val nextPos = pos + prefix.length
    return value.copy(annotatedString = updated, selection = TextRange(nextPos))
}

private fun htmlToAnnotatedString(html: String): AnnotatedString {
    if (html.isBlank()) return AnnotatedString("")
    val sanitized = html
        .replace(Regex("(?i)<(script|style|iframe|object|embed|link|meta)[^>]*>.*?</\\1>", RegexOption.DOT_MATCHES_ALL), "")
    val spanned: Spanned = HtmlCompat.fromHtml(sanitized, HtmlCompat.FROM_HTML_MODE_COMPACT)
    val rawText = spanned.toString().trimEnd('\n')
    return buildAnnotatedString {
        append(rawText)
        val spans = spanned.getSpans(0, rawText.length, Any::class.java)
        for (span in spans) {
            val s = spanned.getSpanStart(span).coerceIn(0, rawText.length)
            val e = spanned.getSpanEnd(span).coerceIn(0, rawText.length)
            if (s >= e) continue
            when (span) {
                is StyleSpan -> when (span.style) {
                    Typeface.BOLD -> addStyle(SpanStyle(fontWeight = FontWeight.Bold), s, e)
                    Typeface.ITALIC -> addStyle(SpanStyle(fontStyle = FontStyle.Italic), s, e)
                    Typeface.BOLD_ITALIC -> addStyle(
                        SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic),
                        s,
                        e
                    )
                }
                is UnderlineSpan -> addStyle(SpanStyle(textDecoration = TextDecoration.Underline), s, e)
                is StrikethroughSpan -> addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), s, e)
                is BackgroundColorSpan -> addStyle(SpanStyle(background = Color(span.backgroundColor)), s, e)
            }
        }
    }
}

private fun annotatedStringToHtml(annotated: AnnotatedString): String {
    val text = annotated.text
    if (text.isEmpty()) return ""
    val sb = StringBuilder()
    var i = 0
    while (i < text.length) {
        if (text[i] == '\n') {
            sb.append("<br>")
            i++
            continue
        }
        val nextBreak = text.indexOf('\n', i).let { if (it == -1) text.length else it }
        val activeSpans = annotated.spanStyles.filter { it.start <= i && it.end > i }
        var chunkEnd = nextBreak
        annotated.spanStyles.forEach { sp ->
            if (sp.start > i && sp.start < chunkEnd) chunkEnd = sp.start
            if (sp.end > i && sp.end < chunkEnd) chunkEnd = sp.end
        }
        val chunk = escapeHtml(text.substring(i, chunkEnd))
        val bold = activeSpans.any { it.item.fontWeight == FontWeight.Bold }
        val italic = activeSpans.any { it.item.fontStyle == FontStyle.Italic }
        val underline = activeSpans.any { it.item.textDecoration == TextDecoration.Underline }
        val strike = activeSpans.any { it.item.textDecoration == TextDecoration.LineThrough }
        val highlight = activeSpans.any { it.item.background != Color.Unspecified }

        var wrapped = chunk
        if (highlight) wrapped = "<span style=\"background-color:#8a6d1a\">$wrapped</span>"
        if (strike) wrapped = "<s>$wrapped</s>"
        if (underline) wrapped = "<u>$wrapped</u>"
        if (italic) wrapped = "<i>$wrapped</i>"
        if (bold) wrapped = "<b>$wrapped</b>"
        sb.append(wrapped)
        i = chunkEnd
    }
    return sb.toString()
}

private fun escapeHtml(s: String): String {
    return buildString(s.length) {
        for (ch in s) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(ch)
            }
        }
    }
}
