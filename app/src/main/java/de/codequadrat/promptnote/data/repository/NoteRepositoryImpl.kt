/**
 * NoteRepositoryImpl.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Implementierung des NoteRepository.
 * Verbindet Domain Models mit Room Entities.
 */

package de.codequadrat.promptnote.data.repository

import de.codequadrat.promptnote.data.local.database.NoteDao
import de.codequadrat.promptnote.data.local.database.NoteEntity
import de.codequadrat.promptnote.data.local.database.NoteTagCrossRef
import de.codequadrat.promptnote.data.local.database.NoteWithTags
import de.codequadrat.promptnote.data.local.database.TagDao
import de.codequadrat.promptnote.data.local.database.TagEntity
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.domain.model.Tag
import de.codequadrat.promptnote.domain.model.toEpochMilli
import de.codequadrat.promptnote.domain.model.toLocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

// MARK: - NoteRepositoryImpl
/**
 * Implementierung des NoteRepository.
 *
 * @property noteDao DAO für Notiz-Operationen
 * @property tagDao DAO für Tag-Operationen (für CrossRef)
 */
class NoteRepositoryImpl(
    private val noteDao: NoteDao,
    private val tagDao: TagDao
) : NoteRepository {
    
    // MARK: - Read Operations
    
    override fun getAllNotes(): Flow<List<Note>> {
        return noteDao.getAllNotesWithTags().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getNoteById(noteId: Long): Flow<Note?> {
        return noteDao.getNoteWithTagsByIdFlow(noteId).map { entity ->
            entity?.toDomain()
        }
    }
    
    override suspend fun getNoteByIdOnce(noteId: Long): Note? {
        return noteDao.getNoteWithTagsById(noteId)?.toDomain()
    }
    
    override fun searchNotes(query: String): Flow<List<Note>> {
        return noteDao.searchNotes(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun searchNotesWithFilters(
        query: String,
        mood: Mood?,
        isFavorite: Boolean?
    ): Flow<List<Note>> {
        return noteDao.searchNotesWithFilters(query, mood, isFavorite).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getNotesWithActiveReminders(): Flow<List<Note>> {
        return noteDao.getNotesWithActiveReminders().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getFavoriteNotes(): Flow<List<Note>> {
        return noteDao.getFavoriteNotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getNotesByMood(mood: Mood): Flow<List<Note>> {
        return noteDao.getNotesByMood(mood).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getRecentNotes(limit: Int): Flow<List<Note>> {
        return noteDao.getRecentNotes(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getNotesByTag(tagId: Long): Flow<List<Note>> {
        return tagDao.getNotesForTag(tagId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getNoteCount(): Flow<Int> {
        return noteDao.getNoteCount()
    }
    
    // MARK: - Write Operations
    
    override suspend fun createNote(note: Note): Long {
        val entity = note.toEntity()
        val noteId = noteDao.insertNote(entity)
        
        // Tags verknüpfen falls vorhanden
        note.tags.forEach { tag ->
            tagDao.insertNoteTagCrossRef(
                NoteTagCrossRef(noteId = noteId, tagId = tag.id)
            )
        }
        
        return noteId
    }
    
    override suspend fun updateNote(note: Note) {
        val entity = note.toEntity().copy(
            updatedAt = System.currentTimeMillis()
        )
        noteDao.updateNote(entity)
        
        // Tags aktualisieren: Erst alle entfernen, dann neue hinzufügen
        tagDao.deleteTagsForNote(note.id)
        note.tags.forEach { tag ->
            tagDao.insertNoteTagCrossRef(
                NoteTagCrossRef(noteId = note.id, tagId = tag.id)
            )
        }
    }
    
    override suspend fun deleteNote(noteId: Long) {
        // CrossRefs werden durch CASCADE automatisch gelöscht
        noteDao.deleteNoteById(noteId)
    }
    
    override suspend fun deleteNote(note: Note) {
        deleteNote(note.id)
    }
    
    override suspend fun insertNote(note: Note): Long {
        val entity = note.toEntity()
        val noteId = noteDao.insertNote(entity)
        
        // Tags verknuepfen falls vorhanden
        note.tags.forEach { tag ->
            tagDao.insertNoteTagCrossRef(
                NoteTagCrossRef(noteId = noteId, tagId = tag.id)
            )
        }
        
        return noteId
    }
    
    override suspend fun setFavorite(noteId: Long, isFavorite: Boolean) {
        noteDao.setFavorite(noteId, isFavorite)
    }
    
    override suspend fun toggleFavorite(noteId: Long) {
        val note = noteDao.getNoteById(noteId)
        note?.let {
            noteDao.setFavorite(noteId, !it.isFavorite)
        }
    }
    
    override suspend fun setReminder(noteId: Long, reminderAt: LocalDateTime?) {
        noteDao.setReminder(noteId, reminderAt?.toEpochMilli())
    }
    
    override suspend fun setMood(noteId: Long, mood: Mood) {
        noteDao.setMood(noteId, mood)
    }
    
    override suspend fun appendPoint(noteId: Long, point: String) {
        val note = noteDao.getNoteById(noteId) ?: return
        
        val newBody = if (note.body.isBlank()) {
            "• $point"
        } else {
            "${note.body}\n• $point"
        }
        
        val updatedNote = note.copy(
            body = newBody,
            updatedAt = System.currentTimeMillis()
        )
        
        noteDao.updateNote(updatedNote)
    }
    
    // MARK: - Tag Operations
    
    override suspend fun addTagToNote(noteId: Long, tagId: Long) {
        tagDao.insertNoteTagCrossRef(
            NoteTagCrossRef(noteId = noteId, tagId = tagId)
        )
        // Notiz updatedAt aktualisieren
        noteDao.getNoteById(noteId)?.let { note ->
            noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }
    
    override suspend fun removeTagFromNote(noteId: Long, tagId: Long) {
        tagDao.deleteNoteTagCrossRef(noteId, tagId)
        // Notiz updatedAt aktualisieren
        noteDao.getNoteById(noteId)?.let { note ->
            noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }
    
    override suspend fun setNoteTags(noteId: Long, tagIds: List<Long>) {
        // Erst alle bestehenden Tags entfernen
        tagDao.deleteTagsForNote(noteId)
        
        // Dann neue Tags hinzufügen
        tagIds.forEach { tagId ->
            tagDao.insertNoteTagCrossRef(
                NoteTagCrossRef(noteId = noteId, tagId = tagId)
            )
        }
        
        // Notiz updatedAt aktualisieren
        noteDao.getNoteById(noteId)?.let { note ->
            noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }
}

// MARK: - Mapper Extensions

/**
 * Konvertiert NoteWithTags (Entity) zu Note (Domain).
 */
private fun NoteWithTags.toDomain(): Note {
    return Note(
        id = note.id,
        title = note.title,
        body = note.body,
        mood = note.mood,
        tags = tags.map { it.toDomain() },
        isFavorite = note.isFavorite,
        createdAt = note.createdAt.toLocalDateTime(),
        updatedAt = note.updatedAt.toLocalDateTime(),
        reminderAt = note.reminderAt?.toLocalDateTime()
    )
}

/**
 * Konvertiert TagEntity zu Tag (Domain).
 */
private fun TagEntity.toDomain(): Tag {
    return Tag(
        id = id,
        name = name,
        createdAt = createdAt.toLocalDateTime()
    )
}

/**
 * Konvertiert Note (Domain) zu NoteEntity.
 */
private fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        body = body,
        mood = mood,
        isFavorite = isFavorite,
        createdAt = createdAt.toEpochMilli(),
        updatedAt = updatedAt.toEpochMilli(),
        reminderAt = reminderAt?.toEpochMilli()
    )
}
