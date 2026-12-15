package com.example

import com.example.cloud.BackupCodec
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteEntity
import com.example.update.ReleaseUpdate
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupAndUpdateTest {
    @Test fun backupRoundTripPreservesFieldsWithoutReplacingLocalId() {
        val note = NoteEntity(
            id = 28, title = "പഠനം 📘", content = "line 1\nline 2",
            isChecklist = true, checklistJson = NoteEntity.serializeChecklist(
                listOf(ChecklistItem(id = "item", text = "Revision", isChecked = true))
            ),
            colorIndex = 5, isPinned = true, isArchived = true,
            labels = "Study, College", reminderTime = 123, createdAt = 22, updatedAt = 44
        )
        assertEquals(listOf(note.copy(id = 0)), BackupCodec.decode(BackupCodec.encode(listOf(note))))
    }
    private fun metadata(tag: String, url: String) = JSONObject().put("tag_name", tag)
        .put("assets", JSONArray().put(JSONObject().put("name", "Notes-Android.apk")
            .put("size", 120).put("browser_download_url", url)))

    @Test fun updaterRequiresExactSelfRepoAndNewerStableVersion() {
        assertEquals(10203, ReleaseUpdate.versionCode("v1.2.3"))
        assertNull(ReleaseUpdate.versionCode("v1.2.3-rc1"))
        assertNull(ReleaseUpdate.versionCode("v999999.2.3"))
        val tag = "v1.2.3"
        val canonical = "https://github.com/ananduep93/notes-app/releases/download/$tag/Notes-Android.apk"
        assertNotNull(ReleaseUpdate.releaseFrom(metadata(tag, canonical)).release)
        assertNull(ReleaseUpdate.releaseFrom(metadata(tag, canonical.replace("github.com", "github.com.example.com"))).release)
        assertNull(ReleaseUpdate.releaseFrom(metadata(tag, canonical).put("prerelease", true)).release)
        assertNull(ReleaseUpdate.releaseFrom(metadata("v1.1.0", canonical)).release)
    }
}
