/**
 * Tag.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Domain Model für Tags.
 * Wird in der UI-Schicht verwendet, entkoppelt von Room Entities.
 */

package de.codequadrat.promptnote.domain.model

import java.time.LocalDateTime

// MARK: - Tag Domain Model
/**
 * Domain Model für einen Tag.
 *
 * @property id Eindeutige ID
 * @property name Name des Tags
 * @property createdAt Erstellungszeitpunkt
 */
data class Tag(
    val id: Long = 0,
    val name: String,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    
    // MARK: - Computed Properties
    
    /**
     * Formatiert den Tag-Namen für die Anzeige (mit #).
     */
    val displayName: String
        get() = "#$name"
    
    /**
     * Normalisierter Name (Kleinbuchstaben, getrimmt).
     */
    val normalizedName: String
        get() = name.trim().lowercase()
    
    // MARK: - Companion Object
    companion object {
        /**
         * Erstellt einen neuen Tag mit normalisiertem Namen.
         */
        fun create(name: String): Tag {
            return Tag(name = name.trim().lowercase())
        }
        
        /**
         * Extrahiert Tags aus einem Text (sucht nach #hashtags).
         */
        fun extractFromText(text: String): List<String> {
            val regex = Regex("#(\\w+)")
            return regex.findAll(text)
                .map { it.groupValues[1].lowercase() }
                .distinct()
                .toList()
        }
    }
}

// MARK: - Extension Functions

/**
 * Prüft ob eine Liste von Tags einen bestimmten Tag-Namen enthält.
 */
fun List<Tag>.containsTagName(name: String): Boolean {
    val normalizedName = name.trim().lowercase()
    return any { it.normalizedName == normalizedName }
}

/**
 * Findet einen Tag anhand des Namens.
 */
fun List<Tag>.findByName(name: String): Tag? {
    val normalizedName = name.trim().lowercase()
    return find { it.normalizedName == normalizedName }
}
