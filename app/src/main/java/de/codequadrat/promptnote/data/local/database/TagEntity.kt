/**
 * TagEntity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Room Entity für Tags.
 * Ermöglicht flexible Kategorisierung von Notizen.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// MARK: - TagEntity
/**
 * Room Entity für einen Tag.
 *
 * @property id Eindeutige ID (auto-generiert)
 * @property name Name des Tags (eindeutig, case-insensitive)
 * @property createdAt Erstellungszeitpunkt (Unix Timestamp in Millisekunden)
 */
@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)]
)
data class TagEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,
    
    val createdAt: Long = System.currentTimeMillis()
)

// MARK: - Extension Functions
/**
 * Normalisiert den Tag-Namen (Kleinbuchstaben, getrimmt).
 */
fun TagEntity.normalized(): TagEntity {
    return this.copy(name = name.trim().lowercase())
}

/**
 * Formatiert den Tag-Namen für die Anzeige (mit #).
 */
fun TagEntity.displayName(): String {
    return "#${name}"
}
