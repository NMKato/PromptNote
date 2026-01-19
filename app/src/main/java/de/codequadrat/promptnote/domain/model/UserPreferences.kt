/**
 * UserPreferences.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Domain Model für User-Einstellungen.
 * Wird mit DataStore persistent gespeichert.
 */

package de.codequadrat.promptnote.domain.model

// MARK: - UserPreferences
/**
 * Domain Model für User-Einstellungen.
 *
 * @property currentMood Der aktuell ausgewählte Mood (für Quick-Capture)
 * @property hasCompletedOnboarding Ob das Onboarding abgeschlossen wurde
 * @property isDarkMode Ob Dark Mode aktiviert ist (null = System-Einstellung)
 * @property defaultNoteTitle Standard-Titel für neue Notizen (optional)
 * @property showPointCount Ob die Anzahl der Punkte angezeigt werden soll
 * @property autoSaveEnabled Ob Auto-Save aktiviert ist
 * @property reminderSoundEnabled Ob Reminder-Sounds aktiviert sind
 */
data class UserPreferences(
    val currentMood: Mood = Mood.NEUTRAL,
    val hasCompletedOnboarding: Boolean = false,
    val isDarkMode: Boolean? = null,
    val defaultNoteTitle: String? = null,
    val showPointCount: Boolean = true,
    val autoSaveEnabled: Boolean = true,
    val reminderSoundEnabled: Boolean = true
) {
    
    // MARK: - Computed Properties
    
    /**
     * Prüft ob der User das System-Theme verwendet.
     */
    val usesSystemTheme: Boolean
        get() = isDarkMode == null
    
    /**
     * Gibt den effektiven Dark Mode Status zurück.
     * Falls null, wird false zurückgegeben (Light als Fallback).
     */
    val effectiveDarkMode: Boolean
        get() = isDarkMode ?: false
    
    // MARK: - Companion Object
    companion object {
        /**
         * Standard-Einstellungen für neue User.
         */
        val DEFAULT = UserPreferences()
        
        /**
         * Einstellungen nach abgeschlossenem Onboarding.
         */
        fun afterOnboarding(selectedMood: Mood): UserPreferences {
            return UserPreferences(
                currentMood = selectedMood,
                hasCompletedOnboarding = true
            )
        }
    }
}
