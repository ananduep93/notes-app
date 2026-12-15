package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KeepYellow
import com.example.ui.viewmodel.NotesSection

@Composable
fun KeepDrawer(
    currentSection: NotesSection,
    selectedLabel: String?,
    labels: List<String>,
    onSelectSection: (NotesSection) -> Unit,
    onSelectLabel: (String) -> Unit,
    onAddLabel: (String) -> Unit,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier,
    onCloud: () -> Unit = {},
    onUpdates: () -> Unit = {}
) {
    var showCreateLabelDialog by remember { mutableStateOf(false) }
    var newLabelInput by remember { mutableStateOf("") }

    ModalDrawerSheet(
        modifier = modifier
            .width(300.dp)
            .fillMaxHeight(),
        drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        ) {
            // Header: Google Keep style
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(KeepYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = "Notes icon",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main sections
            DrawerSectionItem(
                label = "Notes",
                icon = if (currentSection == NotesSection.NOTES && selectedLabel == null) Icons.Filled.Description else Icons.Outlined.Description,
                selected = currentSection == NotesSection.NOTES && selectedLabel == null,
                onClick = {
                    onSelectSection(NotesSection.NOTES)
                    onCloseDrawer()
                },
                testTag = "drawer_notes_item"
            )

            DrawerSectionItem(
                label = "Reminders",
                icon = if (currentSection == NotesSection.REMINDERS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                selected = currentSection == NotesSection.REMINDERS,
                onClick = {
                    onSelectSection(NotesSection.REMINDERS)
                    onCloseDrawer()
                },
                testTag = "drawer_reminders_item"
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

            DrawerSectionItem(
                label = "Cloud backup", icon = Icons.Outlined.CloudUpload, selected = false,
                onClick = { onCloseDrawer(); onCloud() }, testTag = "cloud_backup"
            )
            DrawerSectionItem(
                label = "Check for updates", icon = Icons.Outlined.SystemUpdate, selected = false,
                onClick = { onCloseDrawer(); onUpdates() }, testTag = "check_updates"
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

            // Labels Section Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LABELS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Edit",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = KeepYellow,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { showCreateLabelDialog = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // List of labels
            labels.forEach { label ->
                val isSelected = currentSection == NotesSection.NOTES && selectedLabel == label
                DrawerSectionItem(
                    label = label,
                    icon = if (isSelected) Icons.Filled.Label else Icons.Outlined.Label,
                    selected = isSelected,
                    onClick = {
                        onSelectLabel(label)
                        onCloseDrawer()
                    },
                    testTag = "drawer_label_$label"
                )
            }

            // Create new label button
            DrawerSectionItem(
                label = "Create new label",
                icon = Icons.Default.Add,
                selected = false,
                onClick = {
                    showCreateLabelDialog = true
                },
                testTag = "drawer_create_label_button"
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

            // Archive
            DrawerSectionItem(
                label = "Archive",
                icon = if (currentSection == NotesSection.ARCHIVE) Icons.Filled.Archive else Icons.Outlined.Archive,
                selected = currentSection == NotesSection.ARCHIVE,
                onClick = {
                    onSelectSection(NotesSection.ARCHIVE)
                    onCloseDrawer()
                },
                testTag = "drawer_archive_item"
            )

            // Trash
            DrawerSectionItem(
                label = "Trash",
                icon = if (currentSection == NotesSection.TRASH) Icons.Filled.Delete else Icons.Outlined.Delete,
                selected = currentSection == NotesSection.TRASH,
                onClick = {
                    onSelectSection(NotesSection.TRASH)
                    onCloseDrawer()
                },
                testTag = "drawer_trash_item"
            )
        }
    }

    if (showCreateLabelDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateLabelDialog = false
                newLabelInput = ""
            },
            title = { Text("Create new label") },
            text = {
                OutlinedTextField(
                    value = newLabelInput,
                    onValueChange = { newLabelInput = it },
                    label = { Text("Label name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newLabelInput.isNotBlank()) {
                            onAddLabel(newLabelInput.trim())
                            newLabelInput = ""
                            showCreateLabelDialog = false
                        }
                    }
                ) {
                    Text("Create", color = KeepYellow)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateLabelDialog = false
                        newLabelInput = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DrawerSectionItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = KeepYellow.copy(alpha = 0.25f),
            unselectedContainerColor = androidx.compose.ui.graphics.Color.Transparent
        )
    )
}
