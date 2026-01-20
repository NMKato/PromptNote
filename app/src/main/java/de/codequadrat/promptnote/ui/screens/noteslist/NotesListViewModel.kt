/**
 * NotesListViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: ViewModel fuer den Notes List Screen.
 * Verwaltet Notizliste mit Suche, Filter, Sortierung und Loeschen.
 * Unterstuetzt Undo-Funktion und Debounce fuer Performance.
 */

package de.codequadrat.promptnote.ui.screens.noteslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.codequadrat.promptnote.data.repository.NoteRepository
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

// MARK: - Filter State

/**
 * Filter-Konfiguration fuer die Notizliste.
 *
 * @property searchQuery Suchbegriff (durchsucht Titel + Body)
 * @property moodFilter Mood-Filter (null = alle Moods)
 * @property favoritesOnly Nur Favoriten anzeigen
 */
data class NotesFilterState(
    val searchQuery: String = "",
    val moodFilter: Mood? = null,
    val favoritesOnly: Boolean = false
) {
    /**
     * Prueft ob Filter aktiv sind.
     */
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() || moodFilter != null || favoritesOnly
    
    /**
     * Anzahl der aktiven Filter.
     */
    val activeFilterCount: Int
        get() = listOf(
            searchQuery.isNotBlank(),
            moodFilter != null,
            favoritesOnly
        ).count { it }
}

// MARK: - UI State

/**
 * UI State fuer den Notes List Screen.
 *
 * @property recentlyDeletedNote Zuletzt geloeschte Notiz fuer Undo
 * @property showUndoSnackbar Snackbar anzeigen fuer Undo-Aktion
 * @property isSearchActive Ob die Suchleiste fokussiert ist
 */
data class NotesListUiState(
    val recentlyDeletedNote: Note? = null,
    val showUndoSnackbar: Boolean = false,
    val isSearchActive: Boolean = false
)

// MARK: - ViewModel

/**
 * ViewModel fuer die Notizliste mit Suche und Filter.
 *
 * Features:
 * - Volltextsuche in Titel + Body
 * - Filter nach Mood und Favoriten
 * - Debounce 300ms fuer Performance
 * - Undo fuer geloeschte Notizen
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class NotesListViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    // MARK: - Filter State
    
    private val _filterState = MutableStateFlow(NotesFilterState())
    val filterState: StateFlow<NotesFilterState> = _filterState.asStateFlow()
    
    // MARK: - Debounced Search Query
    
    /**
     * Debounced Search Query fuer Performance.
     * Wartet 300ms nach letzter Eingabe bevor Suche startet.
     */
    private val debouncedSearchQuery = _filterState
        .debounce(DEBOUNCE_DELAY_MS)
    
    // MARK: - Filtered Notes
    
    /**
     * Gefilterte Notizen basierend auf Suche und Filter.
     * Verwendet Repository-Filter fuer optimale Performance.
     */
    val notes: StateFlow<List<Note>> = debouncedSearchQuery
        .flatMapLatest { filter ->
            noteRepository.searchNotesWithFilters(
                query = filter.searchQuery,
                mood = filter.moodFilter,
                isFavorite = if (filter.favoritesOnly) true else null
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // MARK: - UI State
    
    private val _uiState = MutableStateFlow(NotesListUiState())
    val uiState: StateFlow<NotesListUiState> = _uiState.asStateFlow()

    // MARK: - Search Actions
    
    /**
     * Aktualisiert den Suchbegriff.
     * Debounce wird automatisch angewendet.
     *
     * @param query Der neue Suchbegriff
     */
    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }
    
    /**
     * Loescht den Suchbegriff.
     */
    fun clearSearch() {
        _filterState.update { it.copy(searchQuery = "") }
    }
    
    /**
     * Setzt den Fokus-Status der Suchleiste.
     */
    fun setSearchActive(active: Boolean) {
        _uiState.update { it.copy(isSearchActive = active) }
    }
    
    // MARK: - Filter Actions
    
    /**
     * Setzt den Mood-Filter.
     *
     * @param mood Der Mood zum Filtern (null = alle)
     */
    fun setMoodFilter(mood: Mood?) {
        _filterState.update { it.copy(moodFilter = mood) }
    }
    
    /**
     * Toggelt den Mood-Filter.
     * Wenn bereits aktiv, wird er entfernt.
     */
    fun toggleMoodFilter(mood: Mood) {
        _filterState.update { current ->
            if (current.moodFilter == mood) {
                current.copy(moodFilter = null)
            } else {
                current.copy(moodFilter = mood)
            }
        }
    }
    
    /**
     * Toggelt den Favoriten-Filter.
     */
    fun toggleFavoritesFilter() {
        _filterState.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }
    
    /**
     * Setzt alle Filter zurueck.
     */
    fun clearAllFilters() {
        _filterState.value = NotesFilterState()
    }
    
    // MARK: - Note Actions

    /**
     * Wechselt den Favorit-Status einer Notiz.
     *
     * @param note Die zu aktualisierende Notiz
     */
    fun toggleFavorite(note: Note) {
        viewModelScope.launch {
            val updatedNote = note.copy(
                isFavorite = !note.isFavorite,
                updatedAt = LocalDateTime.now()
            )
            noteRepository.updateNote(updatedNote)
        }
    }

    /**
     * Loescht eine Notiz und speichert sie fuer Undo.
     *
     * @param note Die zu loeschende Notiz
     */
    fun deleteNote(note: Note) {
        viewModelScope.launch {
            // Notiz fuer Undo speichern
            _uiState.update { 
                it.copy(
                    recentlyDeletedNote = note,
                    showUndoSnackbar = true
                )
            }
            // Notiz loeschen
            noteRepository.deleteNote(note)
        }
    }

    /**
     * Stellt die zuletzt geloeschte Notiz wieder her.
     */
    fun undoDelete() {
        viewModelScope.launch {
            _uiState.value.recentlyDeletedNote?.let { note ->
                noteRepository.insertNote(note)
            }
            dismissSnackbar()
        }
    }

    /**
     * Schliesst die Undo-Snackbar.
     */
    fun dismissSnackbar() {
        _uiState.update { 
            it.copy(
                recentlyDeletedNote = null,
                showUndoSnackbar = false
            )
        }
    }

    // MARK: - Companion

    companion object {
        /**
         * Debounce-Verzoegerung in Millisekunden.
         * 300ms fuer optimale Balance zwischen Reaktivitaet und Performance.
         */
        const val DEBOUNCE_DELAY_MS = 300L
        
        /**
         * Factory fuer ViewModel-Erstellung mit Repository.
         */
        fun provideFactory(
            noteRepository: NoteRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotesListViewModel(noteRepository) as T
            }
        }
    }
}
