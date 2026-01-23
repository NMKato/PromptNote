/**
 * HomeViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 23.01.26 - Completed Notes Count hinzugefügt
 *
 * Beschreibung: ViewModel für den Home-Screen.
 * Verwaltet aktuellen Mood, letzte Notizen und Begrüßung.
 */

package de.codequadrat.promptnote.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import de.codequadrat.promptnote.data.repository.NoteRepository
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

// MARK: - Home UI State
/**
 * UI State für den Home-Screen.
 *
 * @property currentMood Der aktuelle Mood des Users
 * @property recentNotes Die letzten 5 Notizen
 * @property noteCount Gesamtanzahl der Notizen
 * @property completedCount Anzahl der erledigten Notizen
 * @property favoriteCount Anzahl der Favoriten
 * @property greeting Begrüßungstext basierend auf Tageszeit
 * @property isLoading Ob Daten geladen werden
 * @property showMoodDialog Ob der Mood-Ändern Dialog angezeigt wird
 */
data class HomeUiState(
    val currentMood: Mood = Mood.NEUTRAL,
    val recentNotes: List<Note> = emptyList(),
    val noteCount: Int = 0,
    val completedCount: Int = 0,
    val favoriteCount: Int = 0,
    val greeting: String = "",
    val isLoading: Boolean = true,
    val showMoodDialog: Boolean = false
)

// MARK: - HomeViewModel
/**
 * ViewModel für den Home-Screen.
 *
 * @property noteRepository Repository für Notizen
 * @property userPreferencesDataStore DataStore für User-Einstellungen
 */
class HomeViewModel(
    private val noteRepository: NoteRepository,
    private val userPreferencesDataStore: UserPreferencesDataStore
) : ViewModel() {
    
    // MARK: - Private State
    
    private val _showMoodDialog = MutableStateFlow(false)
    
    // Flows fuer Counts
    private val completedCountFlow = noteRepository.getCompletedNotes()
        .map { it.size }
    
    private val favoriteCountFlow = noteRepository.getFavoriteNotes()
        .map { it.size }
    
    // MARK: - Public State
    
    val uiState: StateFlow<HomeUiState> = combine(
        userPreferencesDataStore.currentMood,
        noteRepository.getRecentNotes(5),
        noteRepository.getNoteCount(),
        completedCountFlow,
        favoriteCountFlow,
        _showMoodDialog
    ) { flows ->
        val currentMood = flows[0] as Mood
        @Suppress("UNCHECKED_CAST")
        val recentNotes = flows[1] as List<Note>
        val noteCount = flows[2] as Int
        val completedCount = flows[3] as Int
        val favoriteCount = flows[4] as Int
        val showMoodDialog = flows[5] as Boolean
        
        HomeUiState(
            currentMood = currentMood,
            recentNotes = recentNotes,
            noteCount = noteCount,
            completedCount = completedCount,
            favoriteCount = favoriteCount,
            greeting = getGreeting(),
            isLoading = false,
            showMoodDialog = showMoodDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(greeting = getGreeting())
    )
    
    // MARK: - Actions
    
    /**
     * Öffnet den Mood-Ändern Dialog.
     */
    fun openMoodDialog() {
        _showMoodDialog.update { true }
    }
    
    /**
     * Schließt den Mood-Ändern Dialog.
     */
    fun closeMoodDialog() {
        _showMoodDialog.update { false }
    }
    
    /**
     * Ändert den aktuellen Mood.
     */
    fun changeMood(mood: Mood) {
        viewModelScope.launch {
            userPreferencesDataStore.setCurrentMood(mood)
            closeMoodDialog()
        }
    }
    
    /**
     * Toggelt den Favoriten-Status einer Notiz.
     */
    fun toggleFavorite(noteId: Long) {
        viewModelScope.launch {
            noteRepository.toggleFavorite(noteId)
        }
    }
    
    // MARK: - Private Helper
    
    /**
     * Gibt eine Begrüßung basierend auf der Tageszeit zurück.
     */
    private fun getGreeting(): String {
        val hour = LocalTime.now().hour
        return when {
            hour < 6 -> "Gute Nacht"
            hour < 12 -> "Guten Morgen"
            hour < 14 -> "Guten Mittag"
            hour < 18 -> "Guten Nachmittag"
            hour < 22 -> "Guten Abend"
            else -> "Gute Nacht"
        }
    }
    
    // MARK: - Factory
    
    companion object {
        /**
         * Factory für ViewModel-Erstellung.
         */
        fun provideFactory(
            noteRepository: NoteRepository,
            userPreferencesDataStore: UserPreferencesDataStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(noteRepository, userPreferencesDataStore) as T
            }
        }
    }
}
