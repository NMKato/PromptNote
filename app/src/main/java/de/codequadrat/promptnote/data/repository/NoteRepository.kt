/**
 * NoteRepository.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Repository Interface für Notizen.
 * Definiert alle Operationen die das ViewModel benötigt.
 */

package de.codequadrat.promptnote.data.repository

import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

// MARK: - NoteRepository Interface
/**
 * Repository Interface für Notiz-Operationen.
 *
 * Alle Read-Operationen geben Flows zurück für reaktive Updates.
 * Alle Write-Operationen sind suspend functions.
 */
interface NoteRepository {
    
    // MARK: - Read Operations (Flows)
    
    /**
     * Holt alle Notizen mit Tags, sortiert nach updatedAt (neueste zuerst).
     */
    fun getAllNotes(): Flow<List<Note>>
    
    /**
     * Holt eine einzelne Notiz als Flow (fuer Echtzeit-Updates).
     */
    fun getNoteById(noteId: Long): Flow<Note?>
    
    /**
     * Holt eine einzelne Notiz einmalig (suspend function).
     * Verwendet fuer Operationen die keinen Flow benoetigen.
     */
    suspend fun getNoteByIdOnce(noteId: Long): Note?
    
    /**
     * Sucht Notizen nach Suchbegriff.
     */
    fun searchNotes(query: String): Flow<List<Note>>
    
    /**
     * Sucht Notizen mit kombinierten Filtern.
     *
     * @param query Suchbegriff (leer = alle)
     * @param mood Mood-Filter (null = alle)
     * @param isFavorite Favoriten-Filter (null = alle)
     */
    fun searchNotesWithFilters(
        query: String = "",
        mood: Mood? = null,
        isFavorite: Boolean? = null
    ): Flow<List<Note>>
    
    /**
     * Holt alle Notizen mit aktivem Reminder.
     */
    fun getNotesWithActiveReminders(): Flow<List<Note>>
    
    /**
     * Holt alle Favoriten-Notizen.
     */
    fun getFavoriteNotes(): Flow<List<Note>>
    
    /**
     * Holt Notizen nach Mood.
     */
    fun getNotesByMood(mood: Mood): Flow<List<Note>>
    
    /**
     * Holt die letzten n Notizen (für Home Screen).
     */
    fun getRecentNotes(limit: Int = 5): Flow<List<Note>>
    
    /**
     * Holt Notizen für einen bestimmten Tag.
     */
    fun getNotesByTag(tagId: Long): Flow<List<Note>>
    
    /**
     * Zählt alle Notizen.
     */
    fun getNoteCount(): Flow<Int>
    
    // MARK: - Write Operations (Suspend)
    
    /**
     * Erstellt eine neue Notiz.
     * @return Die ID der erstellten Notiz
     */
    suspend fun createNote(note: Note): Long
    
    /**
     * Aktualisiert eine bestehende Notiz.
     */
    suspend fun updateNote(note: Note)
    
    /**
     * Löscht eine Notiz anhand der ID.
     */
    suspend fun deleteNote(noteId: Long)
    
    /**
     * Löscht eine Notiz (Überladung für Swipe-Delete).
     */
    suspend fun deleteNote(note: Note)
    
    /**
     * Fügt eine Notiz ein (für Undo-Funktion).
     * @return Die ID der eingefügten Notiz
     */
    suspend fun insertNote(note: Note): Long
    
    /**
     * Setzt den Favoriten-Status einer Notiz.
     */
    suspend fun setFavorite(noteId: Long, isFavorite: Boolean)
    
    /**
     * Toggelt den Favoriten-Status einer Notiz.
     */
    suspend fun toggleFavorite(noteId: Long)
    
    /**
     * Setzt oder entfernt einen Reminder.
     */
    suspend fun setReminder(noteId: Long, reminderAt: LocalDateTime?)
    
    /**
     * Aktualisiert den Mood einer Notiz.
     */
    suspend fun setMood(noteId: Long, mood: Mood)
    
    /**
     * Fügt einen Punkt (Bullet) an eine Notiz an.
     * Dies ist die Append-Flow Funktion.
     */
    suspend fun appendPoint(noteId: Long, point: String)
    
    // MARK: - Tag Operations
    
    /**
     * Fügt einen Tag zu einer Notiz hinzu.
     */
    suspend fun addTagToNote(noteId: Long, tagId: Long)
    
    /**
     * Entfernt einen Tag von einer Notiz.
     */
    suspend fun removeTagFromNote(noteId: Long, tagId: Long)
    
    /**
     * Setzt die Tags einer Notiz (ersetzt alle bestehenden).
     */
    suspend fun setNoteTags(noteId: Long, tagIds: List<Long>)

    fun getCompletedNotes(): Flow<List<Note>>

    suspend fun setCompleted(noteId: Long, completed: Boolean)

    suspend fun deleteAllCompleted()

    suspend fun deleteByIds(ids: List<Long>)
}
