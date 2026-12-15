package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NoteEntity
import com.example.ui.components.ColorPickerBottomSheet
import com.example.ui.components.KeepBottomBar
import com.example.ui.components.KeepDrawer
import com.example.ui.components.KeepNoteCard
import com.example.ui.components.KeepSearchBar
import com.example.ui.theme.KeepYellow
import com.example.ui.viewmodel.NotesSection
import com.example.ui.viewmodel.NotesViewModel
import kotlinx.coroutines.launch

@Composable
fun NotesListScreen(
    viewModel: NotesViewModel,
    displayedNotes: List<NoteEntity>,
    currentSection: NotesSection,
    selectedLabel: String?,
    searchQuery: String,
    isGridView: Boolean,
    allLabels: List<String>,
    modifier: Modifier = Modifier,
    onCloud: () -> Unit = {},
    onUpdates: () -> Unit = {}
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var confirmEmptyTrash by remember { mutableStateOf(false) }
    var showQuickColorPicker by remember { mutableStateOf(false) }
    var selectedFilterType by remember { mutableStateOf("All") } // "All", "Notes", "Checklists"

    // Filter notes based on local filter type (All, Notes only, Checklists only)
    val filteredNotes = remember(displayedNotes, selectedFilterType) {
        when (selectedFilterType) {
            "Checklists" -> displayedNotes.filter { it.isChecklist }
            "Notes" -> displayedNotes.filter { !it.isChecklist }
            else -> displayedNotes
        }
    }

    val pinnedNotes = remember(filteredNotes) { filteredNotes.filter { it.isPinned } }
    val otherNotes = remember(filteredNotes) { filteredNotes.filter { !it.isPinned } }

    if (confirmEmptyTrash) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmEmptyTrash = false },
            title = { Text("Empty trash?") },
            text = { Text("This permanently deletes all notes in this device’s trash.") },
            confirmButton = { TextButton(onClick = {
                confirmEmptyTrash = false
                viewModel.emptyTrash()
            }) { Text("Empty trash") } },
            dismissButton = { TextButton(onClick = { confirmEmptyTrash = false }) { Text("Cancel") } }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            KeepDrawer(
                currentSection = currentSection,
                selectedLabel = selectedLabel,
                labels = allLabels,
                onSelectSection = { viewModel.setSection(it) },
                onSelectLabel = { viewModel.setLabelFilter(it) },
                onAddLabel = { viewModel.addCustomLabel(it) },
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onCloud = onCloud,
                onUpdates = onUpdates
            )
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    if (searchQuery.isBlank()) {
                        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp)) {
                            Text(
                                text = selectedLabel ?: when (currentSection) {
                                    NotesSection.NOTES -> "Your notes"
                                    NotesSection.REMINDERS -> "Reminders"
                                    NotesSection.ARCHIVE -> "Archive"
                                    NotesSection.TRASH -> "Trash"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val count = displayedNotes.size
                            Text(
                                if (count == 1) "1 note" else "$count notes",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    KeepSearchBar(
                        query = searchQuery,
                        onQueryChange = { viewModel.setSearchQuery(it) },
                        onMenuClick = { scope.launch { drawerState.open() } },
                        isGridView = isGridView,
                        onToggleView = { viewModel.toggleViewMode() },
                        onClearSearch = { viewModel.clearSearch() }
                    )

                    // Filter chips row
                    if (searchQuery.isBlank() && currentSection == NotesSection.NOTES) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Checklists", "Notes").forEach { type ->
                                val isSelected = selectedFilterType == type && selectedLabel == null
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedFilterType = type
                                        viewModel.setLabelFilter(null)
                                    },
                                    label = { Text(type) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KeepYellow.copy(alpha = 0.35f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }

                            // Dynamic user label filter chips
                            allLabels.forEach { label ->
                                val isSelected = selectedLabel == label
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) viewModel.setLabelFilter(null) else viewModel.setLabelFilter(label)
                                    },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KeepYellow.copy(alpha = 0.35f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (currentSection != NotesSection.TRASH) {
                    KeepBottomBar(
                        onNewNoteClick = { viewModel.openNewNote(isChecklist = false) },
                        onNewChecklistClick = { viewModel.openNewNote(isChecklist = true) },
                        onNewColoredNoteClick = { showQuickColorPicker = true }
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Trash section banner with Empty Trash action
                if (currentSection == NotesSection.TRASH) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Notes in Trash are kept for safety.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { confirmEmptyTrash = true },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.testTag("empty_trash_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Empty Trash", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        NotesContent(
                            notes = filteredNotes,
                            pinnedNotes = pinnedNotes,
                            otherNotes = otherNotes,
                            isGridView = isGridView,
                            currentSection = currentSection,
                            searchQuery = searchQuery,
                            onNoteClick = { viewModel.openNoteForEditing(it) },
                            onTogglePin = { viewModel.togglePin(it) },
                            onToggleChecklistItem = { note, id -> viewModel.toggleChecklistItemOnCard(note, id) }
                        )
                    }
                } else {
                    NotesContent(
                        notes = filteredNotes,
                        pinnedNotes = pinnedNotes,
                        otherNotes = otherNotes,
                        isGridView = isGridView,
                        currentSection = currentSection,
                        searchQuery = searchQuery,
                        onNoteClick = { viewModel.openNoteForEditing(it) },
                        onTogglePin = { viewModel.togglePin(it) },
                        onToggleChecklistItem = { note, id -> viewModel.toggleChecklistItemOnCard(note, id) }
                    )
                }
            }
        }
    }

    if (showQuickColorPicker) {
        ColorPickerBottomSheet(
            selectedColorIndex = 0,
            onColorSelected = { colorIndex ->
                viewModel.openNewNote(isChecklist = false, colorIndex = colorIndex)
                showQuickColorPicker = false
            },
            onDismiss = { showQuickColorPicker = false }
        )
    }
}

@Composable
private fun NotesContent(
    notes: List<NoteEntity>,
    pinnedNotes: List<NoteEntity>,
    otherNotes: List<NoteEntity>,
    isGridView: Boolean,
    currentSection: NotesSection,
    searchQuery: String,
    onNoteClick: (NoteEntity) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onToggleChecklistItem: (NoteEntity, String) -> Unit
) {
    if (notes.isEmpty()) {
        EmptyStateView(currentSection = currentSection, searchQuery = searchQuery)
        return
    }

    val hasPinned = pinnedNotes.isNotEmpty()

    if (isGridView) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalItemSpacing = 10.dp
        ) {
            // Pinned Section Header
            if (hasPinned) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    SectionHeader(title = "PINNED")
                }
                items(pinnedNotes, key = { it.id }) { note ->
                    KeepNoteCard(
                        note = note,
                        onClick = { onNoteClick(note) },
                        onTogglePin = { onTogglePin(note) },
                        onToggleChecklistItem = { onToggleChecklistItem(note, it) }
                    )
                }
                if (otherNotes.isNotEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        SectionHeader(title = "OTHERS")
                    }
                }
            }

            // Other Notes
            items(otherNotes, key = { it.id }) { note ->
                KeepNoteCard(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onTogglePin = { onTogglePin(note) },
                    onToggleChecklistItem = { onToggleChecklistItem(note, it) }
                )
            }
        }
    } else {
        // Single column list view
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (hasPinned) {
                item {
                    SectionHeader(title = "PINNED")
                }
                items(pinnedNotes, key = { it.id }) { note ->
                    KeepNoteCard(
                        note = note,
                        onClick = { onNoteClick(note) },
                        onTogglePin = { onTogglePin(note) },
                        onToggleChecklistItem = { onToggleChecklistItem(note, it) }
                    )
                }
                if (otherNotes.isNotEmpty()) {
                    item {
                        SectionHeader(title = "OTHERS")
                    }
                }
            }

            items(otherNotes, key = { it.id }) { note ->
                KeepNoteCard(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onTogglePin = { onTogglePin(note) },
                    onToggleChecklistItem = { onToggleChecklistItem(note, it) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.2.sp
        ),
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
    )
}

@Composable
private fun EmptyStateView(
    currentSection: NotesSection,
    searchQuery: String
) {
    val (icon, title, subtitle) = when {
        searchQuery.isNotBlank() -> Triple(
            Icons.Outlined.SearchOff,
            "No matching notes",
            "Try searching for different keywords or labels"
        )
        currentSection == NotesSection.ARCHIVE -> Triple(
            Icons.Outlined.Archive,
            "Your archived notes appear here",
            "Archive notes to hide them from your main list"
        )
        currentSection == NotesSection.TRASH -> Triple(
            Icons.Outlined.Delete,
            "No notes in Trash",
            "Deleted notes will appear here before permanent removal"
        )
        currentSection == NotesSection.REMINDERS -> Triple(
            Icons.Outlined.Notifications,
            "No upcoming reminders",
            "Add a reminder to any note to get notified"
        )
        else -> Triple(
            Icons.Outlined.Lightbulb,
            "Notes you add appear here",
            "Tap 'Take a note...' or + below to start capturing thoughts"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(KeepYellow.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = KeepYellow,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
