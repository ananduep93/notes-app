package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class NotesDatabase : RoomDatabase() {

    abstract fun notesDao(): NotesDao

    companion object {
        @Volatile
        private var INSTANCE: NotesDatabase? = null

        fun getDatabase(context: Context): NotesDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NotesDatabase::class.java,
                    "notes_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialNotes(database.notesDao())
                    }
                }
            }

            private suspend fun populateInitialNotes(dao: NotesDao) {
                val now = System.currentTimeMillis()

                // Welcome note (Keep Yellow / Sand)
                val welcomeChecklist = listOf(
                    ChecklistItem(text = "Tap + or bottom bar to take a note", isChecked = true),
                    ChecklistItem(text = "Try switching between Grid & List view", isChecked = false),
                    ChecklistItem(text = "Pin important notes to the top", isChecked = true),
                    ChecklistItem(text = "Change note background colors", isChecked = false),
                    ChecklistItem(text = "Add labels to organize categories", isChecked = false)
                )
                dao.insertNote(
                    NoteEntity(
                        title = "Welcome to Notes! 💡",
                        content = "",
                        isChecklist = true,
                        checklistJson = NoteEntity.serializeChecklist(welcomeChecklist),
                        colorIndex = 3, // Sand yellow
                        isPinned = true,
                        labels = "Getting Started",
                        createdAt = now,
                        updatedAt = now
                    )
                )

                // Grocery Checklist (Mint green)
                val groceries = listOf(
                    ChecklistItem(text = "Almond milk", isChecked = false),
                    ChecklistItem(text = "Fresh avocados", isChecked = true),
                    ChecklistItem(text = "Sourdough bread", isChecked = false),
                    ChecklistItem(text = "Ground coffee beans", isChecked = true),
                    ChecklistItem(text = "Dark chocolate (70%)", isChecked = false)
                )
                dao.insertNote(
                    NoteEntity(
                        title = "Weekend Grocery List",
                        content = "",
                        isChecklist = true,
                        checklistJson = NoteEntity.serializeChecklist(groceries),
                        colorIndex = 4, // Mint
                        isPinned = false,
                        labels = "Personal, Shopping",
                        createdAt = now - 3600000,
                        updatedAt = now - 3600000
                    )
                )

                // Project Ideas (Peach / Orange)
                dao.insertNote(
                    NoteEntity(
                        title = "App Feature Ideas 🚀",
                        content = "• Offline-first synchronization with room\n• Staggered masonry layout like Google Keep\n• Rich label categorization\n• Trash recovery within 7 days",
                        isChecklist = false,
                        colorIndex = 2, // Peach
                        isPinned = false,
                        labels = "Work, Ideas",
                        createdAt = now - 7200000,
                        updatedAt = now - 7200000
                    )
                )

                // Book Recommendations (Fog blue)
                dao.insertNote(
                    NoteEntity(
                        title = "Reading List 📚",
                        content = "1. Atomic Habits by James Clear\n2. Designing Data-Intensive Applications\n3. The Design of Everyday Things by Don Norman",
                        isChecklist = false,
                        colorIndex = 6, // Fog
                        isPinned = false,
                        labels = "Books, Inspiration",
                        createdAt = now - 86400000,
                        updatedAt = now - 86400000
                    )
                )
            }
        }
    }
}
