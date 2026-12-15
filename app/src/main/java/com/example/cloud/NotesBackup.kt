package com.example.cloud

import android.content.Context
import androidx.room.withTransaction
import com.example.data.db.NotesDatabase
import com.example.data.model.NoteEntity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal object BackupCodec {
    fun note(n: NoteEntity) = JSONObject()
        .put("title", n.title).put("content", n.content)
        .put("isChecklist", n.isChecklist).put("checklistJson", n.checklistJson)
        .put("colorIndex", n.colorIndex).put("isPinned", n.isPinned)
        .put("isArchived", n.isArchived).put("isDeleted", n.isDeleted)
        .put("labels", n.labels).put("reminderTime", n.reminderTime)
        .put("createdAt", n.createdAt).put("updatedAt", n.updatedAt)

    fun encode(notes: List<NoteEntity>) = JSONArray().apply {
        notes.forEach { put(note(it)) }
    }.toString()

    fun decode(payload: String): List<NoteEntity> {
        require(payload.length <= 200_000 && payload.toByteArray().size <= 800_000)
        val array = JSONArray(payload)
        return List(array.length()) { idx ->
            val n = array.getJSONObject(idx)
            NoteEntity(
                title = n.getString("title"), content = n.getString("content"),
                isChecklist = n.getBoolean("isChecklist"), checklistJson = n.getString("checklistJson"),
                colorIndex = n.getInt("colorIndex").coerceIn(0, 11), isPinned = n.getBoolean("isPinned"),
                isArchived = n.getBoolean("isArchived"), isDeleted = n.getBoolean("isDeleted"),
                labels = n.getString("labels"), reminderTime = n.getLong("reminderTime"),
                createdAt = n.getLong("createdAt"), updatedAt = n.getLong("updatedAt")
            )
        }
    }
}

internal class NotesBackup(context: Context) {
    private val db = NotesDatabase.getDatabase(context)
    private val app = FirebaseApp.getApps(context).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
    val auth = app?.let { FirebaseAuth.getInstance(it) }

    private suspend fun destination(): com.google.firebase.firestore.DocumentReference {
        val user = checkNotNull(auth?.currentUser) { "Sign in first." }
        user.reload().await()
        check(user.isEmailVerified) { "Verify your email, then try again." }
        user.getIdToken(true).await()
        return FirebaseFirestore.getInstance(checkNotNull(app))
            .collection("users").document(user.uid).collection("notesBackups").document("current")
    }

    suspend fun upload(): Int = withContext(Dispatchers.IO) {
        val notes = db.notesDao().snapshot()
        check(notes.isNotEmpty()) { "There are no notes to back up." }
        val payload = BackupCodec.encode(notes)
        check(payload.length <= 200_000 && payload.toByteArray().size <= 800_000) {
            "This notebook is too large for one backup. No cloud data was changed."
        }
        destination().set(mapOf("schema" to 1, "payload" to payload, "updatedAt" to FieldValue.serverTimestamp())).await()
        notes.size
    }

    suspend fun restore(): Int = withContext(Dispatchers.IO) {
        val snapshot = destination().get(Source.SERVER).await()
        if (!snapshot.exists()) return@withContext 0
        check(snapshot.getLong("schema") == 1L) { "This backup format is not supported." }
        val notes = BackupCodec.decode(checkNotNull(snapshot.getString("payload")))
        db.withTransaction {
            val dao = db.notesDao()
            val existing = dao.snapshot().mapTo(HashSet()) { it.copy(id = 0) }
            var added = 0
            notes.forEach {
                if (existing.add(it)) {
                    dao.insertNote(it)
                    added++
                }
            }
            added
        }
    }

    suspend fun delete() { destination().delete().await() }
}
