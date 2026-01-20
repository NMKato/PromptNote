/**
 * OnboardingViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: ViewModel für den Onboarding-Screen.
 * Verwaltet Mood-Auswahl und speichert in DataStore.
 */

package de.codequadrat.promptnote.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import de.codequadrat.promptnote.domain.model.Mood
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// MARK: - Onboarding UI State
/**
 * UI State für den Onboarding-Screen.
 *
 * @property selectedMood Der aktuell ausgewählte Mood (null = keiner)
 * @property isLoading Ob gerade gespeichert wird
 * @property isCompleted Ob das Onboarding abgeschlossen wurde
 */
data class OnboardingUiState(
    val selectedMood: Mood? = null,
    val isLoading: Boolean = false,
    val isCompleted: Boolean = false
)

// MARK: - OnboardingViewModel
/**
 * ViewModel für den Onboarding-Screen.
 *
 * @property userPreferencesDataStore DataStore für User-Einstellungen
 */
class OnboardingViewModel(
    private val userPreferencesDataStore: UserPreferencesDataStore
) : ViewModel() {
    
    // MARK: - State
    
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    
    // MARK: - Actions
    
    /**
     * Wählt einen Mood aus.
     */
    fun selectMood(mood: Mood) {
        _uiState.update { it.copy(selectedMood = mood) }
    }
    
    /**
     * Speichert den ausgewählten Mood und schließt das Onboarding ab.
     */
    fun completeOnboarding() {
        val selectedMood = _uiState.value.selectedMood ?: Mood.NEUTRAL
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Mood speichern
                userPreferencesDataStore.setCurrentMood(selectedMood)
                // Onboarding als abgeschlossen markieren
                userPreferencesDataStore.setOnboardingCompleted()
                
                _uiState.update { it.copy(isLoading = false, isCompleted = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
    
    /**
     * Überspringt das Onboarding mit Neutral als Default.
     */
    fun skipOnboarding() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Neutral als Default setzen
                userPreferencesDataStore.setCurrentMood(Mood.NEUTRAL)
                // Onboarding als abgeschlossen markieren
                userPreferencesDataStore.setOnboardingCompleted()
                
                _uiState.update { it.copy(isLoading = false, isCompleted = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
    
    // MARK: - Factory
    
    companion object {
        /**
         * Factory für ViewModel-Erstellung mit DataStore.
         */
        fun provideFactory(
            userPreferencesDataStore: UserPreferencesDataStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OnboardingViewModel(userPreferencesDataStore) as T
            }
        }
    }
}
