/**
 * Converters.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Type Converters für Room.
 * Konvertiert komplexe Typen wie Enum in speicherbare Formate.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.TypeConverter
import de.codequadrat.promptnote.domain.model.Mood

// MARK: - Converters
/**
 * Type Converters für die Room-Datenbank.
 *
 * Konvertiert:
 * - Mood Enum ↔ String
 */
class Converters {
    
    // MARK: - Mood Converters
    
    /**
     * Konvertiert Mood Enum zu String für die Datenbank.
     */
    @TypeConverter
    fun fromMood(mood: Mood): String {
        return mood.name
    }
    
    /**
     * Konvertiert String aus der Datenbank zu Mood Enum.
     */
    @TypeConverter
    fun toMood(value: String): Mood {
        return try {
            Mood.valueOf(value)
        } catch (e: IllegalArgumentException) {
            Mood.NEUTRAL
        }
    }
}
