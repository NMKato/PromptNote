/**
 * NoteDao.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Data Access Object für Notizen.
 * Enthält alle Datenbank-Operationen für die notes-Tabelle.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import de.codequadrat.promptnote.domain.model.Mood
import kotlinx.coroutines.flow.Flow

// MARK: - NoteDao
/**
 * Data Access Object für Notizen.
 *
 * Alle Queries sind reaktiv (Flow) wo sinnvoll,
 * damit die UI automatisch aktualisiert wird.
 */
@Dao
interface NoteDao {
    
    // MARK: - Read Operations
    
    /**
     * Holt alle Notizen, sortiert nach updatedAt (neueste zuerst).
     */
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>
    
    /**
     * Holt alle Notizen mit ihren Tags.
     */
    @Transaction
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotesWithTags(): Flow<List<NoteWithTags>>
    
    /**
     * Holt eine einzelne Notiz anhand der ID.
     */
    @Query("SELECT * FROM notes WHERE id = :noteId")
    suspend fun getNoteById(noteId: Long): NoteEntity?
    
    /**
     * Holt eine einzelne Notiz mit Tags anhand der ID.
     */
    @Transaction
    @Query("SELECT * FROM notes WHERE id = :noteId")
    suspend fun getNoteWithTagsById(noteId: Long): NoteWithTags?
    
    /**
     * Holt eine einzelne Notiz als Flow (für Echtzeit-Updates).
     */
    @Transaction
    @Query("SELECT * FROM notes WHERE id = :noteId")
    fun getNoteWithTagsByIdFlow(noteId: Long): Flow<NoteWithTags?>
    
    /**
     * Sucht Notizen nach Suchbegriff in Titel und Body.
     */
    @Transaction
    @Query("""
        SELECT * FROM notes 
        WHERE (title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%')
        ORDER BY updatedAt DESC
    """)
    fun searchNotes(query: String): Flow<List<NoteWithTags>>
    
    /**
     * Sucht Notizen mit kombinierten Filtern.
     *
     * @param query Suchbegriff (optional, leer = alle)
     * @param mood Mood-Filter (optional, null = alle)
     * @param isFavorite Favoriten-Filter (optional, null = alle)
     */
    @Transaction
    @Query("""
        SELECT * FROM notes 
        WHERE (:query = '' OR title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%')
        AND (:mood IS NULL OR mood = :mood)
        AND (:isFavorite IS NULL OR isFavorite = :isFavorite)
        ORDER BY updatedAt DESC
    """)
    fun searchNotesWithFilters(
        query: String = "",
        mood: Mood? = null,
        isFavorite: Boolean? = null
    ): Flow<List<NoteWithTags>>
    
    /**
     * Holt alle Notizen mit aktivem Reminder.
     */
    @Transaction
    @Query("""
        SELECT * FROM notes 
        WHERE reminderAt IS NOT NULL 
        AND reminderAt > :currentTime
        ORDER BY reminderAt ASC
    """)
    fun getNotesWithActiveReminders(currentTime: Long = System.currentTimeMillis()): Flow<List<NoteWithTags>>
    
    /**
     * Holt alle Notizen mit aktivem Reminder (einmalig, fuer BootReceiver).
     */
    @Transaction
    @Query("""
        SELECT * FROM notes 
        WHERE reminderAt IS NOT NULL 
        AND reminderAt > :currentTime
        ORDER BY reminderAt ASC
    """)
    suspend fun getNotesWithActiveRemindersOnce(currentTime: Long): List<NoteWithTags>
    
    /**
     * Holt alle Notizen mit Reminder (aktiv und vergangen).
     */
    @Transaction
    @Query("""
        SELECT * FROM notes 
        WHERE reminderAt IS NOT NULL 
        ORDER BY reminderAt ASC
    """)
    fun getAllNotesWithReminders(): Flow<List<NoteWithTags>>
    
    /**
     * Holt alle Favoriten.
     */
    @Transaction
    @Query("SELECT * FROM notes WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteNotes(): Flow<List<NoteWithTags>>
    
    /**
     * Holt Notizen nach Mood.
     */
    @Transaction
    @Query("SELECT * FROM notes WHERE mood = :mood ORDER BY updatedAt DESC")
    fun getNotesByMood(mood: Mood): Flow<List<NoteWithTags>>
    
    /**
     * Holt die letzten n Notizen (für Home Screen).
     */
    @Transaction
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC LIMIT :limit")
    fun getRecentNotes(limit: Int = 5): Flow<List<NoteWithTags>>
    
    /**
     * Zählt alle Notizen.
     */
    @Query("SELECT COUNT(*) FROM notes")
    fun getNoteCount(): Flow<Int>
    
    // MARK: - Write Operations
    
    /**
     * Fügt eine neue Notiz ein.
     * @return Die ID der eingefügten Notiz
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long
    
    /**
     * Aktualisiert eine bestehende Notiz.
     */
    @Update
    suspend fun updateNote(note: NoteEntity)
    
    /**
     * Löscht eine Notiz.
     */
    @Delete
    suspend fun deleteNote(note: NoteEntity)
    
    /**
     * Löscht eine Notiz anhand der ID.
     */
    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteNoteById(noteId: Long)
    
    /**
     * Setzt den Favoriten-Status einer Notiz.
     */
    @Query("UPDATE notes SET isFavorite = :isFavorite, updatedAt = :timestamp WHERE id = :noteId")
    suspend fun setFavorite(noteId: Long, isFavorite: Boolean, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Setzt oder entfernt einen Reminder.
     */
    @Query("UPDATE notes SET reminderAt = :reminderAt, updatedAt = :timestamp WHERE id = :noteId")
    suspend fun setReminder(noteId: Long, reminderAt: Long?, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Aktualisiert den Mood einer Notiz.
     */
    @Query("UPDATE notes SET mood = :mood, updatedAt = :timestamp WHERE id = :noteId")
    suspend fun setMood(noteId: Long, mood: Mood, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Löscht alle Notizen (für Testing/Reset).
     */
    @Query("DELETE FROM notes")
    suspend fun deleteAllNotes()

    // Erledigte Notes (mit Tags)
    @Transaction
    @Query("""
        SELECT * FROM notes
        WHERE isCompleted = 1
        ORDER BY COALESCE(completedAt, updatedAt) DESC
    """)
    fun getCompletedNotesWithTags(): Flow<List<NoteWithTags>>

    // Offene Notes(mit Tags)
    @Transaction
    @Query("""
        SELECT * FROM notes
        WHERE isCompleted = 0
        ORDER BY updatedAt DESC
    """)
    fun getOpenNotesWithTags(): Flow<List<NoteWithTags>>

    // Toggle Complete
    @Query("""
        UPDATE notes
        SET isCompleted = :completed,
        completedAt = :completedAt,
        updatedAt = :timestamp
        WHERE id = :noteId
    """)
    suspend fun setCompleted(
        noteId: Long,
        completed: Boolean,
        completedAt: Long?,
        timestamp: Long = System.currentTimeMillis()
    )

    // Alle erledigten löschen
    @Query("DELETE FROM notes WHERE isCompleted = 1")
    suspend fun deleteAllCompleted()

    // Selektierte IDs löschen
    @Query("DELETE FROM notes WHERE id IN (:noteIds)")
    suspend fun deleteNotesByIds(noteIds: List<Long>)
}
