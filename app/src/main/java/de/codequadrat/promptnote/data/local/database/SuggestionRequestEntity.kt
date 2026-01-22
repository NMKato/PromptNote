/**
 * SuggestionRequestEntity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Room Entity fuer Suggestion-Request Tracking.
 * Trackt Status von manuellen und automatischen (Daily Review) Requests.
 * Ermoeglicht "Analyse laeuft..." UI-Status.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// MARK: - RequestTrigger Enum
/**
 * Ausloeser fuer Suggestion-Requests.
 */
enum class RequestTrigger(val apiValue: String) {
    MANUAL("manual"),       // User hat Button gedrueckt
    DAILY_REVIEW("daily");  // Automatischer Daily Review
    
    companion object {
        fun fromApiValue(value: String): RequestTrigger {
            return entries.find { it.apiValue == value } ?: MANUAL
        }
    }
}

// MARK: - RequestStatus Enum
/**
 * Status eines Suggestion-Requests.
 */
enum class RequestStatus(val apiValue: String) {
    QUEUED("queued"),       // In Warteschlange
    RUNNING("running"),     // Wird gerade verarbeitet
    DONE("done"),           // Erfolgreich abgeschlossen
    FAILED("failed");       // Fehlgeschlagen
    
    companion object {
        fun fromApiValue(value: String): RequestStatus {
            return entries.find { it.apiValue == value } ?: QUEUED
        }
    }
}

// MARK: - SuggestionRequestEntity
/**
 * Trackt Suggestion-Requests fuer UI-Feedback und Retry-Logik.
 *
 * Flow:
 * 1. User drueckt Button -> Request wird erstellt (QUEUED)
 * 2. Worker startet -> Status = RUNNING
 * 3. Erfolg -> Status = DONE, Suggestions werden erstellt
 * 4. Fehler -> Status = FAILED, error_message wird gesetzt
 */
@Entity(
    tableName = "suggestion_requests",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["note_id"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class SuggestionRequestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "note_id")
    val noteId: Long,
    
    @ColumnInfo(name = "trigger")
    val trigger: String,  // RequestTrigger.apiValue
    
    @ColumnInfo(name = "status")
    val status: String,  // RequestStatus.apiValue
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "started_at")
    val startedAt: Long? = null,
    
    @ColumnInfo(name = "finished_at")
    val finishedAt: Long? = null,
    
    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null,
    
    @ColumnInfo(name = "suggestions_count")
    val suggestionsCount: Int = 0
)

// MARK: - SuggestionRequestDao
@Dao
interface SuggestionRequestDao {
    
    // =========================================================================
    // MARK: - Insert Operations
    // =========================================================================
    
    /**
     * Erstellt einen neuen Request.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(request: SuggestionRequestEntity): Long
    
    // =========================================================================
    // MARK: - Query Operations
    // =========================================================================
    
    /**
     * Holt einen Request anhand der ID.
     */
    @Query("SELECT * FROM suggestion_requests WHERE id = :requestId")
    suspend fun getById(requestId: Long): SuggestionRequestEntity?
    
    /**
     * Holt den neuesten Request fuer eine Notiz.
     */
    @Query("SELECT * FROM suggestion_requests WHERE note_id = :noteId ORDER BY created_at DESC LIMIT 1")
    suspend fun getLatestForNote(noteId: Long): SuggestionRequestEntity?
    
    /**
     * Holt den neuesten Request als Flow (fuer UI-Updates).
     */
    @Query("SELECT * FROM suggestion_requests WHERE note_id = :noteId ORDER BY created_at DESC LIMIT 1")
    fun getLatestForNoteFlow(noteId: Long): Flow<SuggestionRequestEntity?>
    
    /**
     * Holt alle laufenden Requests.
     */
    @Query("SELECT * FROM suggestion_requests WHERE status = 'running'")
    suspend fun getRunning(): List<SuggestionRequestEntity>
    
    /**
     * Holt alle ausstehenden Requests (queued).
     */
    @Query("SELECT * FROM suggestion_requests WHERE status = 'queued' ORDER BY created_at ASC")
    suspend fun getQueued(): List<SuggestionRequestEntity>
    
    /**
     * Prueft ob ein Request fuer eine Notiz laeuft.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM suggestion_requests WHERE note_id = :noteId AND status IN ('queued', 'running'))")
    suspend fun hasActiveRequest(noteId: Long): Boolean
    
    /**
     * Prueft ob ein Request laeuft (als Flow fuer UI).
     */
    @Query("SELECT EXISTS(SELECT 1 FROM suggestion_requests WHERE note_id = :noteId AND status IN ('queued', 'running'))")
    fun hasActiveRequestFlow(noteId: Long): Flow<Boolean>
    
    // =========================================================================
    // MARK: - Status Updates
    // =========================================================================
    
    /**
     * Setzt Status auf RUNNING.
     */
    @Query("UPDATE suggestion_requests SET status = 'running', started_at = :timestamp WHERE id = :requestId")
    suspend fun markAsRunning(requestId: Long, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Setzt Status auf DONE.
     */
    @Query("UPDATE suggestion_requests SET status = 'done', finished_at = :timestamp, suggestions_count = :count WHERE id = :requestId")
    suspend fun markAsDone(requestId: Long, count: Int, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Setzt Status auf FAILED.
     */
    @Query("UPDATE suggestion_requests SET status = 'failed', finished_at = :timestamp, error_message = :errorMessage WHERE id = :requestId")
    suspend fun markAsFailed(requestId: Long, errorMessage: String, timestamp: Long = System.currentTimeMillis())
    
    // =========================================================================
    // MARK: - Cleanup Operations
    // =========================================================================
    
    /**
     * Loescht alte abgeschlossene Requests (aelter als 7 Tage).
     */
    @Query("DELETE FROM suggestion_requests WHERE status IN ('done', 'failed') AND created_at < :beforeTimestamp")
    suspend fun deleteOldRequests(beforeTimestamp: Long)
    
    /**
     * Setzt "haengende" Requests zurueck (running > 5 Minuten).
     */
    @Query("UPDATE suggestion_requests SET status = 'failed', error_message = 'Timeout' WHERE status = 'running' AND started_at < :beforeTimestamp")
    suspend fun resetStuckRequests(beforeTimestamp: Long)
    
    /**
     * Loescht alle Requests (fuer Testing).
     */
    @Query("DELETE FROM suggestion_requests")
    suspend fun deleteAll()
}
