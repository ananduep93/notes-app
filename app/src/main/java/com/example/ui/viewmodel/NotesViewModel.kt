package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.NotesDatabase
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteEntity
import com.example.data.repository.NotesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NotesSection {
    NOTES,
    REMINDERS,
    ARCHIVE,
    TRASH
}

data class NoteEditorState(
    val noteId: Long = 0L,
    val title: String = "",
    val content: String = "",
    val isChecklist: Boolean = false,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val colorIndex: Int = 0,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val labels: Set<String> = emptySet(),
    val reminderTime: Long = 0L,
    val isModified: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NotesRepository

    init {
        val database = NotesDatabase.getDatabase(application)
        repository = NotesRepository(database.notesDao())
    }

    // UI View Settings
    private val _isGridView = MutableStateFlow(true)
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    private val _currentSection = MutableStateFlow(NotesSection.NOTES)
    val currentSection: StateFlow<NotesSection> = _currentSection.asStateFlow()

    private val _selectedLabelFilter = MutableStateFlow<String?>(null)
    val selectedLabelFilter: StateFlow<String?> = _selectedLabelFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _customLabels = MutableStateFlow(setOf("Work", "Personal", "Ideas", "Shopping", "Inspiration"))
    val customLabels: StateFlow<Set<String>> = _customLabels.asStateFlow()

    // Notes Streams based on section
    @OptIn(ExperimentalCoroutinesApi::class)
    val displayedNotes: StateFlow<List<NoteEntity>> = combine(
        _currentSection,
        _searchQuery,
        _selectedLabelFilter
    ) { section, query, labelFilter ->
        Triple(section, query, labelFilter)
    }.flatMapLatest { (section, query, labelFilter) ->
        val baseFlow = when {
            query.isNotBlank() -> repository.searchNotes(query.trim())
            section == NotesSection.ARCHIVE -> repository.archivedNotes
            section == NotesSection.TRASH -> repository.deletedNotes
            section == NotesSection.REMINDERS -> repository.reminderNotes
            else -> repository.activeNotes
        }

        combine(baseFlow) { notesArray ->
            val list = notesArray[0]
            if (labelFilter != null && query.isBlank()) {
                list.filter { it.getLabelsList().any { l -> l.equals(labelFilter, ignoreCase = true) } }
            } else {
                list
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Editor state
    private val _editorState = MutableStateFlow<NoteEditorState?>(null)
    val editorState: StateFlow<NoteEditorState?> = _editorState.asStateFlow()

    // All distinct labels used across notes + custom
    val allLabels: StateFlow<List<String>> = combine(
        repository.activeNotes,
        _customLabels
    ) { notes, custom ->
        val set = sortedSetOf(String.CASE_INSENSITIVE_ORDER)
        set.addAll(custom)
        notes.forEach { note ->
            set.addAll(note.getLabelsList())
        }
        set.toList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = listOf("Personal", "Work", "Ideas", "Shopping", "Inspiration")
    )

    fun toggleViewMode() {
        _isGridView.value = !_isGridView.value
    }

    fun setSection(section: NotesSection) {
        _currentSection.value = section
        _selectedLabelFilter.value = null
    }

    fun setLabelFilter(label: String?) {
        _selectedLabelFilter.value = label
        _currentSection.value = NotesSection.NOTES
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun addCustomLabel(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            _customLabels.value = _customLabels.value + trimmed
        }
    }

    // --- Quick Note Operations ---
    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            repository.togglePin(note)
        }
    }

    fun archiveNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.setArchived(note, true)
        }
    }

    fun unarchiveNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.setArchived(note, false)
        }
    }

    fun trashNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.moveToTrash(note)
        }
    }

    fun restoreNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.restoreFromTrash(note)
        }
    }

    fun deletePermanently(id: Long) {
        viewModelScope.launch {
            repository.deletePermanently(id)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }

    fun setNoteColor(id: Long, colorIndex: Int) {
        viewModelScope.launch {
            repository.updateColor(id, colorIndex)
        }
    }

    // Toggle checklist item from note card preview
    fun toggleChecklistItemOnCard(note: NoteEntity, itemId: String) {
        val items = note.getChecklistItems()
        val updated = items.map { item ->
            if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
        }
        viewModelScope.launch {
            repository.updateNote(
                note.copy(
                    checklistJson = NoteEntity.serializeChecklist(updated),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Editor Actions ---
    fun openNoteForEditing(note: NoteEntity) {
        _editorState.value = NoteEditorState(
            noteId = note.id,
            title = note.title,
            content = note.content,
            isChecklist = note.isChecklist,
            checklistItems = note.getChecklistItems(),
            colorIndex = note.colorIndex,
            isPinned = note.isPinned,
            isArchived = note.isArchived,
            labels = note.getLabelsList().toSet(),
            reminderTime = note.reminderTime,
            isModified = false,
            updatedAt = note.updatedAt
        )
    }

    fun openNewNote(isChecklist: Boolean = false, colorIndex: Int = 0) {
        val initialItems = if (isChecklist) {
            listOf(ChecklistItem(text = "", isChecked = false))
        } else {
            emptyList()
        }
        val defaultLabels = if (_selectedLabelFilter.value != null) {
            setOf(_selectedLabelFilter.value!!)
        } else {
            emptySet()
        }
        _editorState.value = NoteEditorState(
            noteId = 0L,
            title = "",
            content = "",
            isChecklist = isChecklist,
            checklistItems = initialItems,
            colorIndex = colorIndex,
            isPinned = false,
            isArchived = false,
            labels = defaultLabels,
            reminderTime = 0L,
            isModified = false,
            updatedAt = System.currentTimeMillis()
        )
    }

    fun updateEditorTitle(title: String) {
        _editorState.value = _editorState.value?.copy(title = title, isModified = true)
    }

    fun updateEditorContent(content: String) {
        _editorState.value = _editorState.value?.copy(content = content, isModified = true)
    }

    fun toggleEditorChecklistMode() {
        val current = _editorState.value ?: return
        if (current.isChecklist) {
            // Convert to regular text
            val textLines = current.checklistItems.map { it.text }.filter { it.isNotBlank() }
            val joined = textLines.joinToString("\n")
            _editorState.value = current.copy(
                isChecklist = false,
                content = if (current.content.isBlank()) joined else "${current.content}\n$joined",
                isModified = true
            )
        } else {
            // Convert plain text to checklist
            val lines = current.content.split("\n").filter { it.isNotBlank() }
            val items = if (lines.isEmpty()) {
                listOf(ChecklistItem())
            } else {
                lines.map { ChecklistItem(text = it.trimStart('•', '-', '*', ' ')) }
            }
            _editorState.value = current.copy(
                isChecklist = true,
                checklistItems = items,
                content = "",
                isModified = true
            )
        }
    }

    fun addChecklistItem() {
        val current = _editorState.value ?: return
        _editorState.value = current.copy(
            checklistItems = current.checklistItems + ChecklistItem(text = "", isChecked = false),
            isModified = true
        )
    }

    fun updateChecklistItem(id: String, text: String) {
        val current = _editorState.value ?: return
        val updated = current.checklistItems.map {
            if (it.id == id) it.copy(text = text) else it
        }
        _editorState.value = current.copy(checklistItems = updated, isModified = true)
    }

    fun toggleChecklistItem(id: String) {
        val current = _editorState.value ?: return
        val updated = current.checklistItems.map {
            if (it.id == id) it.copy(isChecked = !it.isChecked) else it
        }
        _editorState.value = current.copy(checklistItems = updated, isModified = true)
    }

    fun deleteChecklistItem(id: String) {
        val current = _editorState.value ?: return
        _editorState.value = current.copy(
            checklistItems = current.checklistItems.filter { it.id != id },
            isModified = true
        )
    }

    fun setEditorColor(colorIndex: Int) {
        _editorState.value = _editorState.value?.copy(colorIndex = colorIndex, isModified = true)
    }

    fun toggleEditorPin() {
        _editorState.value = _editorState.value?.let { it.copy(isPinned = !it.isPinned, isModified = true) }
    }

    fun toggleEditorArchive() {
        _editorState.value = _editorState.value?.let { it.copy(isArchived = !it.isArchived, isModified = true) }
    }

    fun toggleEditorLabel(label: String) {
        val current = _editorState.value ?: return
        val currentLabels = current.labels.toMutableSet()
        if (currentLabels.contains(label)) {
            currentLabels.remove(label)
        } else {
            currentLabels.add(label)
        }
        _editorState.value = current.copy(labels = currentLabels, isModified = true)
    }

    fun setEditorReminder(timeMillis: Long) {
        _editorState.value = _editorState.value?.copy(reminderTime = timeMillis, isModified = true)
    }

    fun saveAndCloseEditor() {
        val current = _editorState.value ?: return
        val hasChecklistContent = current.isChecklist && current.checklistItems.any { it.text.isNotBlank() }
        val hasTextContent = !current.isChecklist && current.content.isNotBlank()
        val hasTitle = current.title.isNotBlank()

        // Only save if note has title or content or checklist
        if (hasTitle || hasTextContent || hasChecklistContent) {
            val validItems = current.checklistItems.filter { it.text.isNotBlank() }
            val labelsStr = current.labels.joinToString(", ")
            val now = System.currentTimeMillis()

            val entity = NoteEntity(
                id = current.noteId,
                title = current.title.trim(),
                content = current.content.trim(),
                isChecklist = current.isChecklist,
                checklistJson = NoteEntity.serializeChecklist(validItems),
                colorIndex = current.colorIndex,
                isPinned = current.isPinned,
                isArchived = current.isArchived,
                isDeleted = false,
                labels = labelsStr,
                reminderTime = current.reminderTime,
                createdAt = if (current.noteId == 0L) now else current.updatedAt,
                updatedAt = now
            )

            viewModelScope.launch {
                if (current.noteId == 0L) {
                    repository.insertNote(entity)
                } else {
                    repository.updateNote(entity)
                }
            }
        } else if (current.noteId != 0L) {
            // Note was cleared, move to trash or delete
            viewModelScope.launch {
                repository.deletePermanently(current.noteId)
            }
        }

        _editorState.value = null
    }

    fun discardOrDeleteCurrentNote() {
        val current = _editorState.value ?: return
        if (current.noteId != 0L) {
            viewModelScope.launch {
                repository.deletePermanently(current.noteId)
            }
        }
        _editorState.value = null
    }

    fun trashCurrentNote() {
        val current = _editorState.value ?: return
        if (current.noteId != 0L) {
            viewModelScope.launch {
                repository.moveToTrash(
                    NoteEntity(
                        id = current.noteId,
                        title = current.title,
                        content = current.content,
                        isChecklist = current.isChecklist,
                        checklistJson = NoteEntity.serializeChecklist(current.checklistItems),
                        colorIndex = current.colorIndex,
                        isPinned = false,
                        isArchived = current.isArchived,
                        isDeleted = true,
                        labels = current.labels.joinToString(", ")
                    )
                )
            }
        }
        _editorState.value = null
    }
}
