/**
 * NoteEntity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Room Entity für Notizen.
 * Speichert alle Notiz-Daten in der lokalen SQLite-Datenbank.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import de.codequadrat.promptnote.domain.model.Mood

// MARK: - NoteEntity
/**
 * Room Entity für eine Notiz.
 *
 * @property id Eindeutige ID (auto-generiert)
 * @property title Optionaler Titel der Notiz
 * @property body Inhalt der Notiz
 * @property mood Stimmung der Notiz (FOCUSED, CREATIVE, STRESSED, NEUTRAL)
 * @property isFavorite Ob die Notiz als Favorit markiert ist
 * @property createdAt Erstellungszeitpunkt (Unix Timestamp in Millisekunden)
 * @property updatedAt Letzter Änderungszeitpunkt (Unix Timestamp in Millisekunden)
 * @property reminderAt Optionaler Reminder-Zeitpunkt (Unix Timestamp in Millisekunden)
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val title: String? = null,
    
    val body: String,
    
    val mood: Mood = Mood.NEUTRAL,
    
    val isFavorite: Boolean = false,
    
    val createdAt: Long = System.currentTimeMillis(),
    
    val updatedAt: Long = System.currentTimeMillis(),
    
    val reminderAt: Long? = null,

    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

// MARK: - Extension Functions
/**
 * Prüft ob die Notiz einen aktiven Reminder hat.
 */
fun NoteEntity.hasActiveReminder(): Boolean {
    return reminderAt != null && reminderAt > System.currentTimeMillis()
}

/**
 * Prüft ob der Reminder bereits verstrichen ist.
 */
fun NoteEntity.isReminderPast(): Boolean {
    return reminderAt != null && reminderAt <= System.currentTimeMillis()
}

/**
 * Erstellt eine Kopie mit aktualisiertem updatedAt Timestamp.
 */
fun NoteEntity.withUpdatedTimestamp(): NoteEntity {
    return this.copy(updatedAt = System.currentTimeMillis())
}

/**
 * Fügt einen Punkt (Bullet) am Ende des Body hinzu.
 */
fun NoteEntity.appendPoint(point: String): NoteEntity {
    val newBody = if (body.isBlank()) {
        "• $point"
    } else {
        "$body\n• $point"
    }
    return this.copy(
        body = newBody,
        updatedAt = System.currentTimeMillis()
    )
}
