/**
 * NotesListViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: ViewModel fuer den Notes List Screen.
 * Verwaltet Notizliste mit Sortierung, Loeschen und Favorit-Toggle.
 * Unterstuetzt Undo-Funktion fuer geloeschte Notizen.
 */

package de.codequadrat.promptnote.ui.screens.noteslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.codequadrat.promptnote.data.repository.NoteRepository
import de.codequadrat.promptnote.domain.model.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

// MARK: - UI State

/**
 * UI State fuer den Notes List Screen
 *
 * @property recentlyDeletedNote Zuletzt geloeschte Notiz fuer Undo
 * @property showUndoSnackbar Snackbar anzeigen fuer Undo-Aktion
 */
data class NotesListUiState(
    val recentlyDeletedNote: Note? = null,
    val showUndoSnackbar: Boolean = false
)

// MARK: - ViewModel

/**
 * ViewModel fuer die Notizliste
 *
 * Funktionen:
 * - Alle Notizen sortiert nach updatedAt (neueste zuerst)
 * - Favorit-Toggle per Swipe
 * - Loeschen mit Undo-Moeglichkeit
 */
class NotesListViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    // MARK: - State

    /**
     * Alle Notizen sortiert nach Aktualisierungsdatum (neueste zuerst)
     * Verwendet stateIn fuer optimierte Performance
     */
    val notes: StateFlow<List<Note>> = noteRepository
        .getAllNotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * UI State fuer Snackbar und Undo
     */
    private val _uiState = MutableStateFlow(NotesListUiState())
    val uiState: StateFlow<NotesListUiState> = _uiState.asStateFlow()

    // MARK: - Actions

    /**
     * Wechselt den Favorit-Status einer Notiz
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
     * Loescht eine Notiz und speichert sie fuer Undo
     *
     * @param note Die zu loeschende Notiz
     */
    fun deleteNote(note: Note) {
        viewModelScope.launch {
            // Notiz fuer Undo speichern
            _uiState.value = NotesListUiState(
                recentlyDeletedNote = note,
                showUndoSnackbar = true
            )
            // Notiz loeschen
            noteRepository.deleteNote(note)
        }
    }

    /**
     * Stellt die zuletzt geloeschte Notiz wieder her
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
     * Schliesst die Undo-Snackbar
     */
    fun dismissSnackbar() {
        _uiState.value = NotesListUiState(
            recentlyDeletedNote = null,
            showUndoSnackbar = false
        )
    }

    // MARK: - Factory

    /**
     * Factory fuer ViewModel-Erstellung mit Repository
     */
    companion object {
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
