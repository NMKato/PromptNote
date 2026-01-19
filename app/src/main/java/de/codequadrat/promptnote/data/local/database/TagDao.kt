/**
 * TagDao.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Data Access Object für Tags.
 * Enthält alle Datenbank-Operationen für Tags und Note-Tag-Verknüpfungen.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// MARK: - TagDao
/**
 * Data Access Object für Tags und Note-Tag-Verknüpfungen.
 */
@Dao
interface TagDao {
    
    // MARK: - Tag Read Operations
    
    /**
     * Holt alle Tags, sortiert alphabetisch.
     */
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<TagEntity>>
    
    /**
     * Holt einen Tag anhand der ID.
     */
    @Query("SELECT * FROM tags WHERE id = :tagId")
    suspend fun getTagById(tagId: Long): TagEntity?
    
    /**
     * Holt einen Tag anhand des Namens.
     */
    @Query("SELECT * FROM tags WHERE LOWER(name) = LOWER(:name)")
    suspend fun getTagByName(name: String): TagEntity?
    
    /**
     * Sucht Tags nach Namen (für Autocomplete).
     */
    @Query("SELECT * FROM tags WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchTags(query: String): Flow<List<TagEntity>>
    
    /**
     * Holt alle Tags einer bestimmten Notiz.
     */
    @Query("""
        SELECT t.* FROM tags t
        INNER JOIN note_tag_cross_ref ntc ON t.id = ntc.tagId
        WHERE ntc.noteId = :noteId
        ORDER BY t.name ASC
    """)
    fun getTagsForNote(noteId: Long): Flow<List<TagEntity>>
    
    /**
     * Holt alle Notizen für einen bestimmten Tag.
     */
    @Transaction
    @Query("""
        SELECT n.* FROM notes n
        INNER JOIN note_tag_cross_ref ntc ON n.id = ntc.noteId
        WHERE ntc.tagId = :tagId
        ORDER BY n.updatedAt DESC
    """)
    fun getNotesForTag(tagId: Long): Flow<List<NoteWithTags>>
    
    /**
     * Holt einen Tag mit allen zugehörigen Notizen.
     */
    @Transaction
    @Query("SELECT * FROM tags WHERE id = :tagId")
    suspend fun getTagWithNotes(tagId: Long): TagWithNotes?
    
    /**
     * Zählt alle Tags.
     */
    @Query("SELECT COUNT(*) FROM tags")
    fun getTagCount(): Flow<Int>
    
    /**
     * Zählt wie viele Notizen einen bestimmten Tag haben.
     */
    @Query("SELECT COUNT(*) FROM note_tag_cross_ref WHERE tagId = :tagId")
    suspend fun getNoteCountForTag(tagId: Long): Int
    
    /**
     * Holt die meist genutzten Tags (für Vorschläge).
     */
    @Query("""
        SELECT t.* FROM tags t
        LEFT JOIN note_tag_cross_ref ntc ON t.id = ntc.tagId
        GROUP BY t.id
        ORDER BY COUNT(ntc.noteId) DESC
        LIMIT :limit
    """)
    fun getMostUsedTags(limit: Int = 10): Flow<List<TagEntity>>
    
    // MARK: - Tag Write Operations
    
    /**
     * Fügt einen neuen Tag ein.
     * @return Die ID des eingefügten Tags
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long
    
    /**
     * Aktualisiert einen Tag.
     */
    @Update
    suspend fun updateTag(tag: TagEntity)
    
    /**
     * Fügt einen Tag ein oder holt die ID wenn er bereits existiert.
     */
    @Transaction
    suspend fun insertOrGetTag(name: String): Long {
        val existingTag = getTagByName(name)
        return existingTag?.id ?: insertTag(TagEntity(name = name.trim().lowercase()))
    }
    
    /**
     * Löscht einen Tag.
     */
    @Delete
    suspend fun deleteTag(tag: TagEntity)
    
    /**
     * Löscht einen Tag anhand der ID.
     */
    @Query("DELETE FROM tags WHERE id = :tagId")
    suspend fun deleteTagById(tagId: Long)
    
    /**
     * Löscht alle Tags (für Testing/Reset).
     */
    @Query("DELETE FROM tags")
    suspend fun deleteAllTags()
    
    // MARK: - Cross Reference Operations
    
    /**
     * Fügt eine Note-Tag-Verknüpfung ein.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoteTagCrossRef(crossRef: NoteTagCrossRef)
    
    /**
     * Entfernt eine Note-Tag-Verknüpfung anhand der IDs.
     */
    @Query("DELETE FROM note_tag_cross_ref WHERE noteId = :noteId AND tagId = :tagId")
    suspend fun deleteNoteTagCrossRef(noteId: Long, tagId: Long)
    
    /**
     * Entfernt alle Tags von einer Notiz.
     */
    @Query("DELETE FROM note_tag_cross_ref WHERE noteId = :noteId")
    suspend fun deleteTagsForNote(noteId: Long)
    
    /**
     * Fügt einen Tag zu einer Notiz hinzu.
     */
    @Transaction
    suspend fun addTagToNote(noteId: Long, tagName: String) {
        val tagId = insertOrGetTag(tagName)
        insertNoteTagCrossRef(NoteTagCrossRef(noteId = noteId, tagId = tagId))
    }
    
    /**
     * Entfernt einen Tag von einer Notiz.
     */
    @Query("DELETE FROM note_tag_cross_ref WHERE noteId = :noteId AND tagId = :tagId")
    suspend fun removeTagFromNote(noteId: Long, tagId: Long)
    
    /**
     * Setzt alle Tags einer Notiz (ersetzt bestehende).
     */
    @Transaction
    suspend fun setTagsForNote(noteId: Long, tagNames: List<String>) {
        deleteTagsForNote(noteId)
        tagNames.forEach { tagName ->
            addTagToNote(noteId, tagName)
        }
    }
    
    /**
     * Löscht alle Verknüpfungen (für Testing/Reset).
     */
    @Query("DELETE FROM note_tag_cross_ref")
    suspend fun deleteAllCrossRefs()
    
    /**
     * Löscht unbenutzte Tags (ohne Notizen).
     */
    @Query("""
        DELETE FROM tags 
        WHERE id NOT IN (
            SELECT DISTINCT tagId FROM note_tag_cross_ref
        )
    """)
    suspend fun deleteUnusedTags()
}
