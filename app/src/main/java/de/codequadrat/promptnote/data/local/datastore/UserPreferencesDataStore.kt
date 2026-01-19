/**
 * UserPreferencesDataStore.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: DataStore Wrapper für User-Einstellungen.
 * Bietet typsichere API für Lesen und Schreiben von Preferences.
 */

package de.codequadrat.promptnote.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// MARK: - DataStore Extension
/**
 * DataStore Instanz als Extension Property.
 * Wird lazy initialisiert beim ersten Zugriff.
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

// MARK: - UserPreferencesDataStore
/**
 * DataStore Wrapper für User-Einstellungen.
 *
 * Alle Read-Operationen geben Flows zurück.
 * Alle Write-Operationen sind suspend functions.
 *
 * @property context Application Context für DataStore-Zugriff
 */
class UserPreferencesDataStore(
    private val context: Context
) {
    
    // MARK: - DataStore Instance
    
    private val dataStore: DataStore<Preferences>
        get() = context.dataStore
    
    // MARK: - Read Operations (Flows)
    
    /**
     * Flow mit allen User-Einstellungen.
     * Emittiert bei jeder Änderung automatisch neue Werte.
     */
    val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            // Bei IOException (z.B. korrupte Daten) leere Preferences zurückgeben
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            mapToUserPreferences(preferences)
        }
    
    /**
     * Flow nur für den aktuellen Mood.
     */
    val currentMood: Flow<Mood> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val moodName = preferences[PreferencesKeys.CURRENT_MOOD]
            Mood.fromName(moodName ?: Mood.NEUTRAL.name)
        }
    
    /**
     * Flow für Onboarding-Status.
     */
    val hasCompletedOnboarding: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.HAS_COMPLETED_ONBOARDING] ?: false
        }
    
    /**
     * Flow für Dark Mode Status.
     */
    val isDarkMode: Flow<Boolean?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val useSystemTheme = preferences[PreferencesKeys.USE_SYSTEM_THEME] ?: true
            if (useSystemTheme) {
                null // System-Theme
            } else {
                preferences[PreferencesKeys.IS_DARK_MODE] ?: false
            }
        }
    
    // MARK: - Write Operations (Suspend)
    
    /**
     * Setzt den aktuellen Mood.
     */
    suspend fun setCurrentMood(mood: Mood) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.CURRENT_MOOD] = mood.name
        }
    }
    
    /**
     * Markiert das Onboarding als abgeschlossen.
     */
    suspend fun setOnboardingCompleted() {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.HAS_COMPLETED_ONBOARDING] = true
        }
    }
    
    /**
     * Setzt das Onboarding zurück (für Testing/Debug).
     */
    suspend fun resetOnboarding() {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.HAS_COMPLETED_ONBOARDING] = false
        }
    }
    
    /**
     * Setzt den Dark Mode.
     *
     * @param isDarkMode true = Dark Mode, false = Light Mode, null = System-Theme
     */
    suspend fun setDarkMode(isDarkMode: Boolean?) {
        dataStore.edit { preferences ->
            if (isDarkMode == null) {
                // System-Theme verwenden
                preferences[PreferencesKeys.USE_SYSTEM_THEME] = true
                preferences.remove(PreferencesKeys.IS_DARK_MODE)
            } else {
                // Manuelles Theme
                preferences[PreferencesKeys.USE_SYSTEM_THEME] = false
                preferences[PreferencesKeys.IS_DARK_MODE] = isDarkMode
            }
        }
    }
    
    /**
     * Setzt den Standard-Notiz-Titel.
     */
    suspend fun setDefaultNoteTitle(title: String?) {
        dataStore.edit { preferences ->
            if (title.isNullOrBlank()) {
                preferences.remove(PreferencesKeys.DEFAULT_NOTE_TITLE)
            } else {
                preferences[PreferencesKeys.DEFAULT_NOTE_TITLE] = title
            }
        }
    }
    
    /**
     * Setzt ob die Punkt-Anzahl angezeigt werden soll.
     */
    suspend fun setShowPointCount(show: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_POINT_COUNT] = show
        }
    }
    
    /**
     * Setzt ob Auto-Save aktiviert ist.
     */
    suspend fun setAutoSaveEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_SAVE_ENABLED] = enabled
        }
    }
    
    /**
     * Setzt ob Reminder-Sounds aktiviert sind.
     */
    suspend fun setReminderSoundEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.REMINDER_SOUND_ENABLED] = enabled
        }
    }
    
    /**
     * Setzt alle Einstellungen auf einmal (z.B. nach Onboarding).
     */
    suspend fun updateAllPreferences(userPreferences: UserPreferences) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.CURRENT_MOOD] = userPreferences.currentMood.name
            preferences[PreferencesKeys.HAS_COMPLETED_ONBOARDING] = userPreferences.hasCompletedOnboarding
            
            if (userPreferences.isDarkMode == null) {
                preferences[PreferencesKeys.USE_SYSTEM_THEME] = true
                preferences.remove(PreferencesKeys.IS_DARK_MODE)
            } else {
                preferences[PreferencesKeys.USE_SYSTEM_THEME] = false
                preferences[PreferencesKeys.IS_DARK_MODE] = userPreferences.isDarkMode
            }
            
            if (userPreferences.defaultNoteTitle.isNullOrBlank()) {
                preferences.remove(PreferencesKeys.DEFAULT_NOTE_TITLE)
            } else {
                preferences[PreferencesKeys.DEFAULT_NOTE_TITLE] = userPreferences.defaultNoteTitle
            }
            
            preferences[PreferencesKeys.SHOW_POINT_COUNT] = userPreferences.showPointCount
            preferences[PreferencesKeys.AUTO_SAVE_ENABLED] = userPreferences.autoSaveEnabled
            preferences[PreferencesKeys.REMINDER_SOUND_ENABLED] = userPreferences.reminderSoundEnabled
        }
    }
    
    /**
     * Löscht alle Einstellungen (für Testing/Reset).
     */
    suspend fun clearAllPreferences() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
    
    // MARK: - Private Helper
    
    /**
     * Mappt DataStore Preferences zu UserPreferences Domain Model.
     */
    private fun mapToUserPreferences(preferences: Preferences): UserPreferences {
        val moodName = preferences[PreferencesKeys.CURRENT_MOOD]
        val currentMood = Mood.fromName(moodName ?: Mood.NEUTRAL.name)
        
        val hasCompletedOnboarding = preferences[PreferencesKeys.HAS_COMPLETED_ONBOARDING] ?: false
        
        val useSystemTheme = preferences[PreferencesKeys.USE_SYSTEM_THEME] ?: true
        val isDarkMode = if (useSystemTheme) {
            null
        } else {
            preferences[PreferencesKeys.IS_DARK_MODE] ?: false
        }
        
        val defaultNoteTitle = preferences[PreferencesKeys.DEFAULT_NOTE_TITLE]
        val showPointCount = preferences[PreferencesKeys.SHOW_POINT_COUNT] ?: true
        val autoSaveEnabled = preferences[PreferencesKeys.AUTO_SAVE_ENABLED] ?: true
        val reminderSoundEnabled = preferences[PreferencesKeys.REMINDER_SOUND_ENABLED] ?: true
        
        return UserPreferences(
            currentMood = currentMood,
            hasCompletedOnboarding = hasCompletedOnboarding,
            isDarkMode = isDarkMode,
            defaultNoteTitle = defaultNoteTitle,
            showPointCount = showPointCount,
            autoSaveEnabled = autoSaveEnabled,
            reminderSoundEnabled = reminderSoundEnabled
        )
    }
    
    // MARK: - Companion Object
    companion object {
        @Volatile
        private var INSTANCE: UserPreferencesDataStore? = null
        
        /**
         * Gibt die DataStore-Instanz zurück (Singleton).
         *
         * @param context Application Context
         * @return Die DataStore-Instanz
         */
        fun getInstance(context: Context): UserPreferencesDataStore {
            return INSTANCE ?: synchronized(this) {
                val instance = UserPreferencesDataStore(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
