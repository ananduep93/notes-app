package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ColorPickerBottomSheet
import com.example.ui.components.LabelPickerDialog
import com.example.ui.theme.KeepYellow
import com.example.ui.theme.cardBackground
import com.example.ui.theme.getKeepColor
import com.example.ui.viewmodel.NoteEditorState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun NoteEditorScreen(
    editorState: NoteEditorState,
    allLabels: List<String>,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onToggleChecklistMode: () -> Unit,
    onAddChecklistItem: () -> Unit,
    onUpdateChecklistItem: (String, String) -> Unit,
    onToggleChecklistItem: (String) -> Unit,
    onDeleteChecklistItem: (String) -> Unit,
    onColorSelect: (Int) -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleLabel: (String) -> Unit,
    onAddNewLabel: (String) -> Unit,
    onSetReminder: (Long) -> Unit,
    onTrashNote: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showColorPicker by remember { mutableStateOf(false) }
    var showLabelPicker by remember { mutableStateOf(false) }
    var showReminderMenu by remember { mutableStateOf(false) }
    var showCompletedItems by remember { mutableStateOf(true) }

    val keepColor = getKeepColor(editorState.colorIndex)
    val bgColor = keepColor.cardBackground()

    val uncheckedItems = editorState.checklistItems.filter { !it.isChecked }
    val checkedItems = editorState.checklistItems.filter { it.isChecked }

    val formattedDate = remember(editorState.updatedAt) {
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        sdf.format(Date(editorState.updatedAt))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("note_editor_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Save and go back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Pin button
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.testTag("editor_pin_button")
                    ) {
                        Icon(
                            imageVector = if (editorState.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (editorState.isPinned) "Unpin" else "Pin",
                            tint = if (editorState.isPinned) KeepYellow else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Reminder button
                    Box {
                        IconButton(
                            onClick = { showReminderMenu = true },
                            modifier = Modifier.testTag("editor_reminder_button")
                        ) {
                            Icon(
                                imageVector = if (editorState.reminderTime > 0) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                contentDescription = "Add reminder",
                                tint = if (editorState.reminderTime > 0) KeepYellow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showReminderMenu,
                            onDismissRequest = { showReminderMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Later today (6:00 PM)") },
                                onClick = {
                                    val time = System.currentTimeMillis() + 4 * 3600 * 1000
                                    onSetReminder(time)
                                    showReminderMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Tomorrow morning (8:00 AM)") },
                                onClick = {
                                    val time = System.currentTimeMillis() + 24 * 3600 * 1000
                                    onSetReminder(time)
                                    showReminderMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Next week (Monday 8:00 AM)") },
                                onClick = {
                                    val time = System.currentTimeMillis() + 7 * 24 * 3600 * 1000
                                    onSetReminder(time)
                                    showReminderMenu = false
                                }
                            )
                            if (editorState.reminderTime > 0) {
                                DropdownMenuItem(
                                    text = { Text("Remove reminder", color = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        onSetReminder(0L)
                                        showReminderMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Archive button
                    IconButton(
                        onClick = onToggleArchive,
                        modifier = Modifier.testTag("editor_archive_button")
                    ) {
                        Icon(
                            imageVector = if (editorState.isArchived) Icons.Filled.Archive else Icons.Outlined.Archive,
                            contentDescription = if (editorState.isArchived) "Unarchive" else "Archive",
                            tint = if (editorState.isArchived) KeepYellow else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                // Title Field
                item {
                    BasicTextField(
                        value = editorState.title,
                        onValueChange = onTitleChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .testTag("editor_title_input"),
                        textStyle = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 28.sp
                        ),
                        cursorBrush = SolidColor(KeepYellow),
                        decorationBox = { innerTextField ->
                            if (editorState.title.isEmpty()) {
                                Text(
                                    text = "Title",
                                    style = TextStyle(
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                // Active Labels row
                if (editorState.labels.isNotEmpty() || editorState.reminderTime > 0) {
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            if (editorState.reminderTime > 0) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = null,
                                            tint = KeepYellow,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Reminder set",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            editorState.labels.forEach { label ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove label $label",
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable { onToggleLabel(label) },
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Note Body: Text or Checklist
                if (!editorState.isChecklist) {
                    item {
                        BasicTextField(
                            value = editorState.content,
                            onValueChange = onContentChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .testTag("editor_body_input"),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 24.sp
                            ),
                            cursorBrush = SolidColor(KeepYellow),
                            decorationBox = { innerTextField ->
                                if (editorState.content.isEmpty()) {
                                    Text(
                                        text = "Note",
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                } else {
                    // Checklist mode
                    itemsIndexed(uncheckedItems, key = { _, item -> item.id }) { _, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onToggleChecklistItem(item.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = "Check item",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            BasicTextField(
                                value = item.text,
                                onValueChange = { onUpdateChecklistItem(item.id, it) },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 6.dp),
                                textStyle = TextStyle(
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(KeepYellow),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { onAddChecklistItem() }),
                                decorationBox = { innerTextField ->
                                    if (item.text.isEmpty()) {
                                        Text(
                                            text = "List item",
                                            style = TextStyle(
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                            IconButton(
                                onClick = { onDeleteChecklistItem(item.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Delete item",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // "+ List item" prompt row
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAddChecklistItem() }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add list item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(start = 6.dp)
                                    .size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "List item",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }

                    // Completed Items Collapsible Section
                    if (checkedItems.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showCompletedItems = !showCompletedItems }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (showCompletedItems) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Toggle completed items",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${checkedItems.size} Completed items",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        if (showCompletedItems) {
                            itemsIndexed(checkedItems, key = { _, item -> item.id }) { _, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { onToggleChecklistItem(item.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = "Uncheck item",
                                            tint = KeepYellow,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = item.text,
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            color = Color.Gray,
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(vertical = 6.dp)
                                    )
                                    IconButton(
                                        onClick = { onDeleteChecklistItem(item.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Delete item",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Toolbar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = bgColor,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Color palette button
                        IconButton(
                            onClick = { showColorPicker = true },
                            modifier = Modifier.testTag("editor_color_palette_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Color options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Labels button
                        IconButton(
                            onClick = { showLabelPicker = true },
                            modifier = Modifier.testTag("editor_labels_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Label,
                                contentDescription = "Edit labels",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Toggle checklist mode
                        IconButton(
                            onClick = onToggleChecklistMode,
                            modifier = Modifier.testTag("editor_toggle_checklist_button")
                        ) {
                            Icon(
                                imageVector = if (editorState.isChecklist) Icons.Outlined.TextSnippet else Icons.Outlined.CheckBox,
                                contentDescription = if (editorState.isChecklist) "Convert to text" else "Convert to checklist",
                                tint = if (editorState.isChecklist) KeepYellow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Trash note
                        IconButton(
                            onClick = onTrashNote,
                            modifier = Modifier.testTag("editor_trash_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete note",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Timestamp
                    Text(
                        text = "Edited $formattedDate",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerBottomSheet(
            selectedColorIndex = editorState.colorIndex,
            onColorSelected = onColorSelect,
            onDismiss = { showColorPicker = false }
        )
    }

    if (showLabelPicker) {
        LabelPickerDialog(
            allLabels = allLabels,
            selectedLabels = editorState.labels,
            onToggleLabel = onToggleLabel,
            onAddNewLabel = onAddNewLabel,
            onDismiss = { showLabelPicker = false }
        )
    }
}
