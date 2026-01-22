/**
 * SuggestionDao.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Data Access Object fuer Suggestions.
 * Enthaelt CRUD-Operationen und spezielle Queries fuer:
 * - Anti-Spam (keine Duplikate innerhalb 7 Tagen)
 * - Learning Loop (Feedback-Statistiken)
 * - Daily Review (Notizen ohne aktuelle Suggestions)
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// MARK: - SuggestionDao
@Dao
interface SuggestionDao {
    
    // =========================================================================
    // MARK: - Basic CRUD Operations
    // =========================================================================
    
    /**
     * Fuegt eine neue Suggestion ein.
     * @return ID der eingefuegten Suggestion
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(suggestion: SuggestionEntity): Long
    
    /**
     * Fuegt mehrere Suggestions ein.
     * @return Liste der IDs
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(suggestions: List<SuggestionEntity>): List<Long>
    
    /**
     * Aktualisiert eine Suggestion.
     */
    @Update
    suspend fun update(suggestion: SuggestionEntity)
    
    /**
     * Loescht eine Suggestion.
     */
    @Delete
    suspend fun delete(suggestion: SuggestionEntity)
    
    /**
     * Loescht Suggestion anhand der ID.
     */
    @Query("DELETE FROM suggestions WHERE id = :suggestionId")
    suspend fun deleteById(suggestionId: Long)
    
    /**
     * Loescht alle Suggestions einer Notiz.
     */
    @Query("DELETE FROM suggestions WHERE note_id = :noteId")
    suspend fun deleteAllForNote(noteId: Long)
    
    // =========================================================================
    // MARK: - Query by ID
    // =========================================================================
    
    /**
     * Holt eine Suggestion anhand der ID.
     */
    @Query("SELECT * FROM suggestions WHERE id = :suggestionId")
    suspend fun getById(suggestionId: Long): SuggestionEntity?
    
    /**
     * Holt eine Suggestion als Flow (fuer UI-Updates).
     */
    @Query("SELECT * FROM suggestions WHERE id = :suggestionId")
    fun getByIdFlow(suggestionId: Long): Flow<SuggestionEntity?>
    
    // =========================================================================
    // MARK: - Query by Note
    // =========================================================================
    
    /**
     * Holt alle Suggestions fuer eine Notiz.
     */
    @Query("SELECT * FROM suggestions WHERE note_id = :noteId ORDER BY created_at DESC")
    suspend fun getAllForNote(noteId: Long): List<SuggestionEntity>
    
    /**
     * Holt alle Suggestions fuer eine Notiz als Flow.
     */
    @Query("SELECT * FROM suggestions WHERE note_id = :noteId ORDER BY created_at DESC")
    fun getAllForNoteFlow(noteId: Long): Flow<List<SuggestionEntity>>
    
    /**
     * Holt nur neue (unbearbeitete) Suggestions fuer eine Notiz.
     */
    @Query("SELECT * FROM suggestions WHERE note_id = :noteId AND status = 'new' ORDER BY created_at DESC")
    suspend fun getNewForNote(noteId: Long): List<SuggestionEntity>
    
    /**
     * Holt neue Suggestions als Flow.
     */
    @Query("SELECT * FROM suggestions WHERE note_id = :noteId AND status = 'new' ORDER BY created_at DESC")
    fun getNewForNoteFlow(noteId: Long): Flow<List<SuggestionEntity>>
    
    /**
     * Zaehlt neue Suggestions fuer eine Notiz.
     */
    @Query("SELECT COUNT(*) FROM suggestions WHERE note_id = :noteId AND status = 'new'")
    suspend fun countNewForNote(noteId: Long): Int
    
    /**
     * Zaehlt neue Suggestions als Flow.
     */
    @Query("SELECT COUNT(*) FROM suggestions WHERE note_id = :noteId AND status = 'new'")
    fun countNewForNoteFlow(noteId: Long): Flow<Int>
    
    // =========================================================================
    // MARK: - Status Updates
    // =========================================================================
    
    /**
     * Setzt Status einer Suggestion.
     */
    @Query("UPDATE suggestions SET status = :status WHERE id = :suggestionId")
    suspend fun updateStatus(suggestionId: Long, status: String)
    
    /**
     * Setzt Status mit Ablehnungsgrund.
     */
    @Query("UPDATE suggestions SET status = :status, reject_reason_code = :reasonCode WHERE id = :suggestionId")
    suspend fun updateStatusWithReason(suggestionId: Long, status: String, reasonCode: String?)
    
    /**
     * Markiert alle neuen Suggestions einer Notiz als ignoriert.
     * Wird aufgerufen wenn User Notiz schliesst ohne zu reagieren.
     */
    @Query("UPDATE suggestions SET status = 'ignored' WHERE note_id = :noteId AND status = 'new'")
    suspend fun markAllAsIgnored(noteId: Long)
    
    /**
     * Archiviert alte Suggestions (aelter als X Tage).
     */
    @Query("UPDATE suggestions SET status = 'archived' WHERE status IN ('accepted', 'rejected', 'ignored') AND created_at < :beforeTimestamp")
    suspend fun archiveOldSuggestions(beforeTimestamp: Long)
    
    // =========================================================================
    // MARK: - Anti-Spam Queries
    // =========================================================================
    
    /**
     * Prueft ob ein Suggestion-Typ fuer eine Notiz innerhalb der letzten 7 Tage existiert.
     * Verhindert Duplikate.
     */
    @Query("SELECT COUNT(*) FROM suggestions WHERE note_id = :noteId AND type = :type AND created_at > :afterTimestamp")
    suspend fun countRecentByType(noteId: Long, type: String, afterTimestamp: Long): Int
    
    /**
     * Holt alle Suggestion-Typen die fuer eine Notiz in den letzten 7 Tagen verwendet wurden.
     */
    @Query("SELECT DISTINCT type FROM suggestions WHERE note_id = :noteId AND created_at > :afterTimestamp")
    suspend fun getRecentTypesForNote(noteId: Long, afterTimestamp: Long): List<String>
    
    /**
     * Zaehlt Suggestions die heute fuer eine Notiz erstellt wurden.
     * Max 3 pro Note pro Tag.
     */
    @Query("SELECT COUNT(*) FROM suggestions WHERE note_id = :noteId AND created_at > :todayStart")
    suspend fun countTodayForNote(noteId: Long, todayStart: Long): Int
    
    // =========================================================================
    // MARK: - Learning Loop Queries (Simplified)
    // =========================================================================
    
    /**
     * Zaehlt akzeptierte Suggestions fuer einen Typ und Mood.
     */
    @Query("SELECT COUNT(*) FROM suggestions WHERE type = :type AND note_mood = :mood AND status = 'accepted'")
    suspend fun countAccepted(type: String, mood: String): Int
    
    /**
     * Zaehlt abgelehnte Suggestions fuer einen Typ und Mood.
     */
    @Query("SELECT COUNT(*) FROM suggestions WHERE type = :type AND note_mood = :mood AND status = 'rejected'")
    suspend fun countRejected(type: String, mood: String): Int
    
    /**
     * Zaehlt ignorierte Suggestions fuer einen Typ und Mood.
     */
    @Query("SELECT COUNT(*) FROM suggestions WHERE type = :type AND note_mood = :mood AND status = 'ignored'")
    suspend fun countIgnored(type: String, mood: String): Int
    
    // =========================================================================
    // MARK: - Daily Review Queries
    // =========================================================================
    
    /**
     * Zaehlt Notizen die heute Suggestions erhalten haben.
     * Max 5 pro Tag.
     */
    @Query("SELECT COUNT(DISTINCT note_id) FROM suggestions WHERE created_at > :todayStart")
    suspend fun countNotesWithTodaySuggestions(todayStart: Long): Int
    
    /**
     * Holt Note-IDs die kuerzlich Suggestions erhalten haben.
     */
    @Query("SELECT DISTINCT note_id FROM suggestions WHERE created_at > :afterTimestamp")
    suspend fun getNoteIdsWithRecentSuggestions(afterTimestamp: Long): List<Long>
    
    // =========================================================================
    // MARK: - Cleanup Queries
    // =========================================================================
    
    /**
     * Loescht alle archivierten Suggestions aelter als X Tage.
     */
    @Query("DELETE FROM suggestions WHERE status = 'archived' AND created_at < :beforeTimestamp")
    suspend fun deleteArchivedOlderThan(beforeTimestamp: Long)
    
    /**
     * Loescht alle Suggestions (fuer Reset/Testing).
     */
    @Query("DELETE FROM suggestions")
    suspend fun deleteAll()
}
