package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.cloud.CloudDialog
import com.example.update.UpdateDialog
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.screens.NotesListScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.NotesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotesApp()
                }
            }
        }
    }
}

@Composable
fun NotesApp(viewModel: NotesViewModel = viewModel()) {
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val displayedNotes by viewModel.displayedNotes.collectAsStateWithLifecycle()
    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val selectedLabel by viewModel.selectedLabelFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isGridView by viewModel.isGridView.collectAsStateWithLifecycle()
    val allLabels by viewModel.allLabels.collectAsStateWithLifecycle()

    var cloudOpen by rememberSaveable { mutableStateOf(false) }
    var updateRequest by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (!BuildConfig.DEBUG && updateRequest == null) updateRequest = "automatic"
    }
    if (cloudOpen) CloudDialog { cloudOpen = false }
    updateRequest?.let { mode ->
        androidx.compose.runtime.key(mode) {
            UpdateDialog(automatic = mode == "automatic", onClose = { updateRequest = null })
        }
    }

    AnimatedContent(
        targetState = editorState,
        contentKey = { state -> if (state == null) "list" else "editor:${state.noteId}" },
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "notes_screen_transition"
    ) { currentEditor ->
        if (currentEditor != null) {
            NoteEditorScreen(
                editorState = currentEditor,
                allLabels = allLabels,
                onTitleChange = { viewModel.updateEditorTitle(it) },
                onContentChange = { viewModel.updateEditorContent(it) },
                onToggleChecklistMode = { viewModel.toggleEditorChecklistMode() },
                onAddChecklistItem = { viewModel.addChecklistItem() },
                onUpdateChecklistItem = { id, text -> viewModel.updateChecklistItem(id, text) },
                onToggleChecklistItem = { id -> viewModel.toggleChecklistItem(id) },
                onDeleteChecklistItem = { id -> viewModel.deleteChecklistItem(id) },
                onColorSelect = { viewModel.setEditorColor(it) },
                onTogglePin = { viewModel.toggleEditorPin() },
                onToggleArchive = { viewModel.toggleEditorArchive() },
                onToggleLabel = { viewModel.toggleEditorLabel(it) },
                onAddNewLabel = { viewModel.addCustomLabel(it) },
                onSetReminder = { viewModel.setEditorReminder(it) },
                onTrashNote = { viewModel.trashCurrentNote() },
                onBack = { viewModel.saveAndCloseEditor() }
            )
        } else {
            NotesListScreen(
                viewModel = viewModel,
                displayedNotes = displayedNotes,
                currentSection = currentSection,
                selectedLabel = selectedLabel,
                searchQuery = searchQuery,
                isGridView = isGridView,
                allLabels = allLabels,
                onCloud = { cloudOpen = true },
                onUpdates = { updateRequest = "manual" }
            )
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
