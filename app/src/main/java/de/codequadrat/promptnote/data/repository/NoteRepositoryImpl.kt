/**
 * NoteRepositoryImpl.kt
 * PromptNote
 *
 * Beschreibung: Implementierung des NoteRepository.
 * - Verbindet Domain Models mit Room Entities
 * - ✅ Plant / Cancelt Reminder über ReminderScheduler, wenn reminderAt gesetzt/gelöscht wird
 */

package de.codequadrat.promptnote.data.repository

import android.content.Context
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
import de.codequadrat.promptnote.ui.screens.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

// MARK: - NoteRepositoryImpl
class NoteRepositoryImpl(
    private val context: Context,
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

        // ✅ Wenn beim Erstellen schon reminderAt gesetzt ist: direkt planen
        note.reminderAt?.let { reminderAt ->
            ReminderScheduler.schedule(
                context = context,
                noteId = noteId,
                reminderAt = reminderAt,
                title = note.title,
                body = note.body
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

        // ✅ Wenn Reminder vorhanden: neu planen (update)
        // (wichtig, falls Zeit geändert wurde)
        if (note.reminderAt != null) {
            ReminderScheduler.schedule(
                context = context,
                noteId = note.id,
                reminderAt = note.reminderAt,
                title = note.title,
                body = note.body
            )
        }
    }

    override suspend fun deleteNote(noteId: Long) {
        // ✅ Reminder canceln, bevor die Notiz weg ist
        ReminderScheduler.cancel(context, noteId)

        // CrossRefs werden durch CASCADE automatisch gelöscht
        noteDao.deleteNoteById(noteId)
    }

    override suspend fun deleteNote(note: Note) {
        deleteNote(note.id)
    }

    override suspend fun insertNote(note: Note): Long {
        // identisch zu createNote – je nach Interface
        return createNote(note)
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

    /**
     * ✅ Setzt Reminder in DB und plant/cancelt AlarmManager Reminder.
     */
    override suspend fun setReminder(noteId: Long, reminderAt: LocalDateTime?) {
        noteDao.setReminder(noteId, reminderAt?.toEpochMilli())

        if (reminderAt == null) {
            // ✅ Löschen -> Alarm canceln
            ReminderScheduler.cancel(context, noteId)
            return
        }

        // ✅ Planen -> aktuelle Note laden, damit Title/Body in Notification stehen
        val note = noteDao.getNoteById(noteId)
        ReminderScheduler.schedule(
            context = context,
            noteId = noteId,
            reminderAt = reminderAt,
            title = note?.title,
            body = note?.body ?: ""
        )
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
        noteDao.getNoteById(noteId)?.let { note ->
            noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun removeTagFromNote(noteId: Long, tagId: Long) {
        tagDao.deleteNoteTagCrossRef(noteId, tagId)
        noteDao.getNoteById(noteId)?.let { note ->
            noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun setNoteTags(noteId: Long, tagIds: List<Long>) {
        tagDao.deleteTagsForNote(noteId)

        tagIds.forEach { tagId ->
            tagDao.insertNoteTagCrossRef(
                NoteTagCrossRef(noteId = noteId, tagId = tagId)
            )
        }

        noteDao.getNoteById(noteId)?.let { note ->
            noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    override fun getCompletedNotes(): Flow<List<Note>> =
        noteDao.getCompletedNotesWithTags().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun setCompleted(noteId: Long, completed: Boolean) {
        val completedAt = if (completed) System.currentTimeMillis() else null
        noteDao.setCompleted(noteId, completed, completedAt)
    }

    override suspend fun deleteAllCompleted() = noteDao.deleteAllCompleted()

    override suspend fun deleteByIds(ids: List<Long>) {
        if (ids.isEmpty()) return
        noteDao.deleteNotesByIds(ids)
    }

// MARK: - Mapper Extensions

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
            reminderAt = note.reminderAt?.toLocalDateTime(),

            isCompleted = note.isCompleted,
            completedAt = note.completedAt?.toLocalDateTime()

        )
    }

    private fun TagEntity.toDomain(): Tag {
        return Tag(
            id = id,
            name = name,
            createdAt = createdAt.toLocalDateTime()
        )
    }

    private fun Note.toEntity(): NoteEntity {
        return NoteEntity(
            id = id,
            title = title,
            body = body,
            mood = mood,
            isFavorite = isFavorite,
            createdAt = createdAt.toEpochMilli(),
            updatedAt = updatedAt.toEpochMilli(),
            reminderAt = reminderAt?.toEpochMilli(),

            isCompleted = isCompleted,
            completedAt = completedAt?.toEpochMilli()
        )
    }
}