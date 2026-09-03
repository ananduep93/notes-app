package com.example.data.repository

import com.example.data.db.NotesDao
import com.example.data.model.NoteEntity
import kotlinx.coroutines.flow.Flow

class NotesRepository(private val notesDao: NotesDao) {

    val activeNotes: Flow<List<NoteEntity>> = notesDao.getActiveNotes()
    val archivedNotes: Flow<List<NoteEntity>> = notesDao.getArchivedNotes()
    val deletedNotes: Flow<List<NoteEntity>> = notesDao.getDeletedNotes()
    val reminderNotes: Flow<List<NoteEntity>> = notesDao.getReminderNotes()

    fun getNoteById(id: Long): Flow<NoteEntity?> = notesDao.getNoteById(id)

    suspend fun getNoteByIdDirect(id: Long): NoteEntity? = notesDao.getNoteByIdDirect(id)

    fun searchNotes(query: String): Flow<List<NoteEntity>> = notesDao.searchNotes(query)

    suspend fun insertNote(note: NoteEntity): Long = notesDao.insertNote(note)

    suspend fun updateNote(note: NoteEntity) = notesDao.updateNote(note)

    suspend fun togglePin(note: NoteEntity) {
        notesDao.updatePinStatus(note.id, !note.isPinned)
    }

    suspend fun setArchived(note: NoteEntity, archived: Boolean) {
        notesDao.updateArchiveStatus(note.id, archived)
    }

    suspend fun moveToTrash(note: NoteEntity) {
        notesDao.updateDeleteStatus(note.id, true)
    }

    suspend fun restoreFromTrash(note: NoteEntity) {
        notesDao.updateDeleteStatus(note.id, false)
    }

    suspend fun deletePermanently(id: Long) = notesDao.deletePermanently(id)

    suspend fun emptyTrash() = notesDao.emptyTrash()

    suspend fun updateColor(id: Long, colorIndex: Int) {
        notesDao.updateColor(id, colorIndex)
    }
}
