package de.codequadrat.promptnote.ui.screens.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.codequadrat.promptnote.data.repository.NoteRepository
import de.codequadrat.promptnote.domain.model.Note
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// MARK: - ReminderViewModel
/**
 * ViewModel für den Reminder Screen.
 *
 * Verantwortlich für:
 * - Laden aller Notizen mit aktivem Reminder
 * - Reaktive Updates via Flow
 */
class ReminderViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    // MARK: - State

    /**
     * Liste aller Notizen mit aktivem Reminder.
     * Kommt direkt aus dem Repository (Flow) und wird als StateFlow gehalten.
     */
    val notesWithActiveReminders: StateFlow<List<Note>> =
        noteRepository.getNotesWithActiveReminders()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    // MARK: - Companion

    companion object {
        /**
         * Factory zum Erzeugen des ViewModels.
         */
        fun provideFactory(
            noteRepository: NoteRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReminderViewModel(noteRepository = noteRepository)
            }
        }
    }
}