/**
 * PreferencesKeys.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: DataStore Preferences Keys.
 * Zentrale Definition aller Keys für typsicheren Zugriff.
 */

package de.codequadrat.promptnote.data.local.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

// MARK: - PreferencesKeys
/**
 * Zentrale Definition aller DataStore Keys.
 *
 * Namenskonvention: SNAKE_CASE für Keys
 */
object PreferencesKeys {
    
    // MARK: - Mood Keys
    
    /**
     * Der aktuell ausgewählte Mood (als String gespeichert).
     */
    val CURRENT_MOOD = stringPreferencesKey("current_mood")
    
    // MARK: - Onboarding Keys
    
    /**
     * Ob das Onboarding abgeschlossen wurde.
     */
    val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    
    // MARK: - Theme Keys
    
    /**
     * Ob Dark Mode aktiviert ist.
     * Nicht vorhanden = System-Theme
     */
    val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    
    /**
     * Ob der User das System-Theme verwendet.
     */
    val USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
    
    // MARK: - Note Settings Keys
    
    /**
     * Standard-Titel für neue Notizen.
     */
    val DEFAULT_NOTE_TITLE = stringPreferencesKey("default_note_title")
    
    /**
     * Ob die Anzahl der Punkte angezeigt werden soll.
     */
    val SHOW_POINT_COUNT = booleanPreferencesKey("show_point_count")
    
    /**
     * Ob Auto-Save aktiviert ist.
     */
    val AUTO_SAVE_ENABLED = booleanPreferencesKey("auto_save_enabled")
    
    // MARK: - Notification Keys
    
    /**
     * Ob Reminder-Sounds aktiviert sind.
     */
    val REMINDER_SOUND_ENABLED = booleanPreferencesKey("reminder_sound_enabled")
}
