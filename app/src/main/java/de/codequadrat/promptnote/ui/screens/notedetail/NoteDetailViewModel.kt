/**
 * NoteDetailViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: ViewModel für den Note Detail Screen.
 * Verwaltet Notiz-Bearbeitung mit Auto-Save (Debounce 500ms).
 * Unterstützt Add Point (Append-Flow) für Incremental Thinking.
 */

package de.codequadrat.promptnote.ui.screens.notedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.codequadrat.promptnote.data.repository.NoteRepository
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.navigation.Screen
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

// MARK: - NoteDetail UI State
/**
 * UI State für den Note Detail Screen.
 *
 * @property note Die aktuelle Notiz
 * @property title Der bearbeitete Titel
 * @property body Der bearbeitete Body
 * @property isLoading Ob die Notiz geladen wird
 * @property isSaving Ob gerade gespeichert wird
 * @property isDeleted Ob die Notiz gelöscht wurde
 * @property showDeleteDialog Ob der Lösch-Dialog angezeigt wird
 * @property showMoodDialog Ob der Mood-Dialog angezeigt wird
 * @property showAddPointSheet Ob das Add-Point Sheet angezeigt wird
 * @property errorMessage Fehlermeldung falls vorhanden
 * @property isNewNote Ob es eine neue Notiz ist
 */
data class NoteDetailUiState(
    val note: Note? = null,
    val title: String = "",
    val body: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isDeleted: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val showMoodDialog: Boolean = false,
    val showAddPointSheet: Boolean = false,
    val errorMessage: String? = null,
    val isNewNote: Boolean = false
) {
    /**
     * Prüft ob Änderungen vorhanden sind.
     */
    val hasChanges: Boolean
        get() = note?.let {
            title != (it.title ?: "") || body != it.body
        } ?: (title.isNotBlank() || body.isNotBlank())
    
    /**
     * Aktueller Mood der Notiz.
     */
    val currentMood: Mood
        get() = note?.mood ?: Mood.NEUTRAL
    
    /**
     * Ob die Notiz ein Favorit ist.
     */
    val isFavorite: Boolean
        get() = note?.isFavorite ?: false
    
    /**
     * Ob die Notiz einen Reminder hat.
     */
    val hasReminder: Boolean
        get() = note?.reminderAt != null
    
    /**
     * Anzahl der Punkte (Bullet Points) in der Notiz.
     */
    val pointCount: Int
        get() = body.lines().count { it.trim().startsWith("•") }
    
    /**
     * Formatiertes Erstellungsdatum.
     */
    val createdAtFormatted: String
        get() = note?.createdAt?.let { formatDateTime(it) } ?: ""
    
    /**
     * Formatiertes Aktualisierungsdatum.
     */
    val updatedAtFormatted: String
        get() = note?.updatedAt?.let { formatDateTime(it) } ?: ""
    
    private fun formatDateTime(dateTime: LocalDateTime): String {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        return dateTime.format(formatter)
    }
}

// MARK: - NoteDetailViewModel
/**
 * ViewModel für den Note Detail Screen.
 *
 * @property noteRepository Repository für Notizen
 * @property savedStateHandle SavedStateHandle für Navigation-Argumente
 */
class NoteDetailViewModel(
    private val noteRepository: NoteRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    // MARK: - Properties
    
    private val noteId: Long = savedStateHandle.get<Long>(Screen.NoteDetail.ARG_NOTE_ID) ?: 0L
    
    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()
    
    private var autoSaveJob: Job? = null
    
    // MARK: - Init
    
    init {
        loadNote()
    }
    
    // MARK: - Load Note
    
    /**
     * Lädt die Notiz oder erstellt eine neue.
     */
    private fun loadNote() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                if (noteId == 0L) {
                    // Neue Notiz
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            isNewNote = true,
                            note = Note(
                                title = null,
                                body = "",
                                mood = Mood.NEUTRAL
                            )
                        )
                    }
                } else {
                    // Bestehende Notiz laden
                    val note = noteRepository.getNoteByIdOnce(noteId)
                    if (note != null) {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                note = note,
                                title = note.title ?: "",
                                body = note.body
                            )
                        }
                    } else {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                errorMessage = "Notiz nicht gefunden"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = "Fehler beim Laden: ${e.message}"
                    )
                }
            }
        }
    }
    
    // MARK: - Edit Actions
    
    /**
     * Aktualisiert den Titel und startet Auto-Save.
     */
    fun updateTitle(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
        scheduleAutoSave()
    }
    
    /**
     * Aktualisiert den Body und startet Auto-Save.
     */
    fun updateBody(newBody: String) {
        _uiState.update { it.copy(body = newBody) }
        scheduleAutoSave()
    }
    
    /**
     * Plant Auto-Save mit Debounce (500ms).
     */
    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(DEBOUNCE_DELAY_MS)
            saveNote()
        }
    }
    
    /**
     * Speichert die Notiz sofort.
     */
    fun saveNote() {
        val currentState = _uiState.value
        val currentNote = currentState.note ?: return
        
        // Nicht speichern wenn leer
        if (currentState.title.isBlank() && currentState.body.isBlank()) {
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            
            try {
                val updatedNote = currentNote.copy(
                    title = currentState.title.ifBlank { null },
                    body = currentState.body,
                    updatedAt = LocalDateTime.now()
                )
                
                if (currentState.isNewNote && currentNote.id == 0L) {
                    // Neue Notiz erstellen
                    val newId = noteRepository.createNote(updatedNote)
                    val savedNote = noteRepository.getNoteByIdOnce(newId)
                    _uiState.update { 
                        it.copy(
                            isSaving = false,
                            isNewNote = false,
                            note = savedNote
                        )
                    }
                } else {
                    // Bestehende Notiz aktualisieren
                    noteRepository.updateNote(updatedNote)
                    _uiState.update { 
                        it.copy(
                            isSaving = false,
                            note = updatedNote
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSaving = false,
                        errorMessage = "Fehler beim Speichern: ${e.message}"
                    )
                }
            }
        }
    }
    
    // MARK: - Add Point Actions (Append-Flow)
    
    /**
     * Öffnet das Add-Point Sheet.
     */
    fun openAddPointSheet() {
        _uiState.update { it.copy(showAddPointSheet = true) }
    }
    
    /**
     * Schließt das Add-Point Sheet.
     */
    fun closeAddPointSheet() {
        _uiState.update { it.copy(showAddPointSheet = false) }
    }
    
    /**
     * Fügt einen neuen Punkt am Ende des Body hinzu.
     * Bullet-Präfix (•) wird automatisch hinzugefügt.
     * updatedAt wird aktualisiert.
     *
     * @param pointText Der Text des neuen Punktes (ohne Bullet)
     */
    fun addPoint(pointText: String) {
        val currentState = _uiState.value
        val currentNote = currentState.note ?: return
        
        if (pointText.isBlank()) return
        
        viewModelScope.launch {
            try {
                // Neuen Punkt mit Bullet formatieren
                val bulletPoint = "• $pointText"
                
                // Am Ende des Body anhängen
                val currentBody = currentState.body
                val newBody = if (currentBody.isBlank()) {
                    bulletPoint
                } else if (currentBody.endsWith("\n")) {
                    "$currentBody$bulletPoint"
                } else {
                    "$currentBody\n$bulletPoint"
                }
                
                // State aktualisieren
                _uiState.update { 
                    it.copy(
                        body = newBody,
                        showAddPointSheet = false
                    )
                }
                
                // Direkt speichern (ohne Debounce)
                val updatedNote = currentNote.copy(
                    body = newBody,
                    updatedAt = LocalDateTime.now()
                )
                
                if (currentNote.id != 0L) {
                    noteRepository.updateNote(updatedNote)
                    _uiState.update { it.copy(note = updatedNote) }
                } else if (currentState.isNewNote) {
                    // Neue Notiz erstellen wenn noch nicht gespeichert
                    val newId = noteRepository.createNote(updatedNote)
                    val savedNote = noteRepository.getNoteByIdOnce(newId)
                    _uiState.update { 
                        it.copy(
                            isNewNote = false,
                            note = savedNote
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        showAddPointSheet = false,
                        errorMessage = "Fehler beim Hinzufügen: ${e.message}"
                    )
                }
            }
        }
    }
    
    // MARK: - Mood Actions
    
    /**
     * Öffnet den Mood-Dialog.
     */
    fun openMoodDialog() {
        _uiState.update { it.copy(showMoodDialog = true) }
    }
    
    /**
     * Schließt den Mood-Dialog.
     */
    fun closeMoodDialog() {
        _uiState.update { it.copy(showMoodDialog = false) }
    }
    
    /**
     * Ändert den Mood der Notiz.
     */
    fun changeMood(mood: Mood) {
        val currentNote = _uiState.value.note ?: return
        
        viewModelScope.launch {
            try {
                val updatedNote = currentNote.copy(mood = mood)
                
                if (currentNote.id != 0L) {
                    noteRepository.setMood(currentNote.id, mood)
                }
                
                _uiState.update { 
                    it.copy(
                        note = updatedNote,
                        showMoodDialog = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        errorMessage = "Fehler beim Ändern des Moods: ${e.message}"
                    )
                }
            }
        }
    }
    
    // MARK: - Favorite Actions
    
    /**
     * Toggelt den Favoriten-Status.
     */
    fun toggleFavorite() {
        val currentNote = _uiState.value.note ?: return
        
        viewModelScope.launch {
            try {
                val updatedNote = currentNote.copy(isFavorite = !currentNote.isFavorite)
                
                if (currentNote.id != 0L) {
                    noteRepository.toggleFavorite(currentNote.id)
                }
                
                _uiState.update { it.copy(note = updatedNote) }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        errorMessage = "Fehler beim Ändern des Favoriten: ${e.message}"
                    )
                }
            }
        }
    }
    
    // MARK: - Delete Actions
    
    /**
     * Öffnet den Lösch-Dialog.
     */
    fun openDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }
    
    /**
     * Schließt den Lösch-Dialog.
     */
    fun closeDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }
    
    /**
     * Löscht die Notiz.
     */
    fun deleteNote() {
        val currentNote = _uiState.value.note ?: return
        
        viewModelScope.launch {
            try {
                if (currentNote.id != 0L) {
                    noteRepository.deleteNote(currentNote.id)
                }
                
                _uiState.update { 
                    it.copy(
                        showDeleteDialog = false,
                        isDeleted = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        showDeleteDialog = false,
                        errorMessage = "Fehler beim Löschen: ${e.message}"
                    )
                }
            }
        }
    }
    
    // MARK: - Navigation
    
    /**
     * Speichert vor dem Zurücknavigieren.
     */
    fun onBackNavigation() {
        autoSaveJob?.cancel()
        saveNote()
    }
    
    // MARK: - Error Handling
    
    /**
     * Löscht die Fehlermeldung.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
    
    // MARK: - Companion
    
    companion object {
        /**
         * Debounce-Verzögerung für Auto-Save in Millisekunden.
         */
        const val DEBOUNCE_DELAY_MS = 500L
        
        /**
         * Factory für ViewModel-Erstellung.
         */
        fun provideFactory(
            noteRepository: NoteRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NoteDetailViewModel(
                    noteRepository = noteRepository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
