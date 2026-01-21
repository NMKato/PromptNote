/**
 * SettingsViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: ViewModel fuer die Einstellungen.
 * Verwaltet Theme-Auswahl und andere App-Einstellungen.
 */

package de.codequadrat.promptnote.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// MARK: - Theme Option Enum

/**
 * Theme-Optionen fuer die Auswahl.
 */
enum class ThemeOption {
    SYSTEM,
    LIGHT,
    DARK
}

// MARK: - UI State

/**
 * UI State fuer den Settings Screen.
 */
data class SettingsUiState(
    val selectedTheme: ThemeOption = ThemeOption.SYSTEM,
    val autoSaveEnabled: Boolean = true,
    val reminderSoundEnabled: Boolean = true,
    val isLoading: Boolean = true
)

// MARK: - SettingsViewModel

/**
 * ViewModel fuer die Einstellungen.
 *
 * @param userPreferencesDataStore DataStore fuer User-Einstellungen
 */
class SettingsViewModel(
    private val userPreferencesDataStore: UserPreferencesDataStore
) : ViewModel() {
    
    // MARK: - State
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    // MARK: - Init
    
    init {
        loadSettings()
    }
    
    // MARK: - Private Methods
    
    /**
     * Laedt die aktuellen Einstellungen aus dem DataStore.
     */
    private fun loadSettings() {
        viewModelScope.launch {
            userPreferencesDataStore.userPreferences.collect { preferences ->
                val themeOption = when (preferences.isDarkMode) {
                    null -> ThemeOption.SYSTEM
                    true -> ThemeOption.DARK
                    false -> ThemeOption.LIGHT
                }
                
                _uiState.update { currentState ->
                    currentState.copy(
                        selectedTheme = themeOption,
                        autoSaveEnabled = preferences.autoSaveEnabled,
                        reminderSoundEnabled = preferences.reminderSoundEnabled,
                        isLoading = false
                    )
                }
            }
        }
    }
    
    // MARK: - Public Methods
    
    /**
     * Aendert das Theme.
     *
     * @param theme Das neue Theme (SYSTEM, LIGHT, DARK)
     */
    fun setTheme(theme: ThemeOption) {
        viewModelScope.launch {
            val isDarkMode: Boolean? = when (theme) {
                ThemeOption.SYSTEM -> null
                ThemeOption.LIGHT -> false
                ThemeOption.DARK -> true
            }
            
            userPreferencesDataStore.setDarkMode(isDarkMode)
            
            _uiState.update { it.copy(selectedTheme = theme) }
        }
    }
    
    /**
     * Aktiviert/Deaktiviert Auto-Save.
     *
     * @param enabled Ob Auto-Save aktiviert sein soll
     */
    fun setAutoSaveEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesDataStore.setAutoSaveEnabled(enabled)
            _uiState.update { it.copy(autoSaveEnabled = enabled) }
        }
    }
    
    /**
     * Aktiviert/Deaktiviert Reminder-Sounds.
     *
     * @param enabled Ob Reminder-Sounds aktiviert sein sollen
     */
    fun setReminderSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesDataStore.setReminderSoundEnabled(enabled)
            _uiState.update { it.copy(reminderSoundEnabled = enabled) }
        }
    }
    
    // MARK: - Factory
    
    companion object {
        /**
         * Factory fuer SettingsViewModel.
         */
        fun provideFactory(
            userPreferencesDataStore: UserPreferencesDataStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(userPreferencesDataStore) as T
            }
        }
    }
}
