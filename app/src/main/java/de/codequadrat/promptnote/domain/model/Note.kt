/**
 * Note.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Domain Model für Notizen.
 * Wird in der UI-Schicht verwendet, entkoppelt von Room Entities.
 */

package de.codequadrat.promptnote.domain.model

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

// MARK: - Note Domain Model
/**
 * Domain Model für eine Notiz.
 *
 * Unterschied zu NoteEntity:
 * - Verwendet LocalDateTime statt Long für Zeitstempel
 * - Enthält direkt die Tag-Liste (nicht über CrossRef)
 * - Keine Room-Annotationen
 *
 * @property id Eindeutige ID
 * @property title Optionaler Titel
 * @property body Inhalt der Notiz
 * @property mood Stimmung der Notiz
 * @property tags Liste der zugehörigen Tags
 * @property isFavorite Ob die Notiz als Favorit markiert ist
 * @property createdAt Erstellungszeitpunkt
 * @property updatedAt Letzter Änderungszeitpunkt
 * @property reminderAt Optionaler Reminder-Zeitpunkt
 */
data class Note(
    val id: Long = 0,
    val title: String? = null,
    val body: String,
    val mood: Mood = Mood.NEUTRAL,
    val tags: List<Tag> = emptyList(),
    val isFavorite: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val reminderAt: LocalDateTime? = null,

    val isCompleted: Boolean = false,
    val completedAt: LocalDateTime? = null
) {
    
    // MARK: - Computed Properties
    
    /**
     * Prüft ob die Notiz einen Titel hat.
     */
    val hasTitle: Boolean
        get() = !title.isNullOrBlank()
    
    /**
     * Prüft ob die Notiz Tags hat.
     */
    val hasTags: Boolean
        get() = tags.isNotEmpty()
    
    /**
     * Prüft ob die Notiz einen aktiven Reminder hat.
     */
    val hasActiveReminder: Boolean
        get() = reminderAt != null && reminderAt.isAfter(LocalDateTime.now())
    
    /**
     * Prüft ob der Reminder bereits verstrichen ist.
     */
    val isReminderPast: Boolean
        get() = reminderAt != null && reminderAt.isBefore(LocalDateTime.now())
    
    /**
     * Gibt den Anzeige-Titel zurück (Titel oder erste Zeile des Body).
     */
    val displayTitle: String
        get() = title?.takeIf { it.isNotBlank() }
            ?: body.lines().firstOrNull()?.take(50)
            ?: "Neue Notiz"
    
    /**
     * Gibt eine Vorschau des Body zurück (max. 100 Zeichen).
     */
    val bodyPreview: String
        get() = body.take(100).let { 
            if (body.length > 100) "$it..." else it 
        }
    
    /**
     * Zählt die Punkte (Bullets) im Body.
     */
    val pointCount: Int
        get() = body.lines().count { it.trimStart().startsWith("•") }
    
    // MARK: - Functions
    
    /**
     * Fügt einen Punkt (Bullet) am Ende des Body hinzu.
     */
    fun appendPoint(point: String): Note {
        val newBody = if (body.isBlank()) {
            "• $point"
        } else {
            "$body\n• $point"
        }
        return copy(
            body = newBody,
            updatedAt = LocalDateTime.now()
        )
    }
    
    /**
     * Aktualisiert den updatedAt Timestamp.
     */
    fun withUpdatedTimestamp(): Note {
        return copy(updatedAt = LocalDateTime.now())
    }
    
    /**
     * Setzt oder entfernt den Favoriten-Status.
     */
    fun toggleFavorite(): Note {
        return copy(
            isFavorite = !isFavorite,
            updatedAt = LocalDateTime.now()
        )
    }
    
    /**
     * Setzt einen neuen Mood.
     */
    fun withMood(newMood: Mood): Note {
        return copy(
            mood = newMood,
            updatedAt = LocalDateTime.now()
        )
    }
    
    /**
     * Fügt einen Tag hinzu.
     */
    fun addTag(tag: Tag): Note {
        if (tags.any { it.id == tag.id }) return this
        return copy(
            tags = tags + tag,
            updatedAt = LocalDateTime.now()
        )
    }
    
    /**
     * Entfernt einen Tag.
     */
    fun removeTag(tagId: Long): Note {
        return copy(
            tags = tags.filter { it.id != tagId },
            updatedAt = LocalDateTime.now()
        )
    }
    
    // MARK: - Companion Object
    companion object {
        /**
         * Erstellt eine leere Notiz mit Default-Werten.
         */
        fun empty(mood: Mood = Mood.NEUTRAL): Note {
            return Note(
                body = "",
                mood = mood
            )
        }
        
        /**
         * Erstellt eine Quick-Capture Notiz (nur Body).
         */
        fun quickCapture(body: String, mood: Mood = Mood.NEUTRAL): Note {
            return Note(
                body = body,
                mood = mood
            )
        }
    }
}

// MARK: - Extension Functions

/**
 * Konvertiert einen Long-Timestamp zu LocalDateTime.
 */
fun Long.toLocalDateTime(): LocalDateTime {
    return LocalDateTime.ofInstant(
        Instant.ofEpochMilli(this),
        ZoneId.systemDefault()
    )
}

/**
 * Konvertiert LocalDateTime zu Long-Timestamp.
 */
fun LocalDateTime.toEpochMilli(): Long {
    return this.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
