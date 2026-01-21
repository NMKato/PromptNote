/**
 * QuickCaptureViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: ViewModel für Quick Capture Screen.
 * Ermöglicht schnelle Notiz-Erfassung in unter 3 Sekunden.
 */

package de.codequadrat.promptnote.ui.screens.quickcapture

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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// MARK: - QuickCapture UI State
/**
 * UI State fuer den Quick Capture Screen.
 *
 * @property noteTitle Der optionale Titel (manuell eingegeben)
 * @property noteText Der eingegebene Text
 * @property currentMood Der aktuelle Mood (aus DataStore)
 * @property isSaving Ob gerade gespeichert wird
 * @property isSaved Ob die Notiz erfolgreich gespeichert wurde
 * @property savedNoteId Die ID der gespeicherten Notiz
 * @property errorMessage Fehlermeldung falls vorhanden
 */
data class QuickCaptureUiState(
    val noteTitle: String = "",
    val noteText: String = "",
    val currentMood: Mood = Mood.NEUTRAL,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val savedNoteId: Long? = null,
    val errorMessage: String? = null
) {
    /**
     * Prueft ob der Speichern-Button aktiviert sein soll.
     */
    val canSave: Boolean
        get() = noteText.isNotBlank() && !isSaving
    
    /**
     * Gibt den finalen Titel zurueck.
     * Manueller Titel hat Prioritaet, sonst automatisch generiert.
     */
    val finalTitle: String?
        get() {
            // Manueller Titel hat Prioritaet
            if (noteTitle.isNotBlank()) return noteTitle.trim()
            
            // Sonst automatisch generieren
            return generatedTitle
        }
    
    /**
     * Generiert einen Titel aus dem ersten Satz (wenn kein manueller Titel).
     */
    private val generatedTitle: String?
        get() {
            if (noteText.isBlank()) return null
            
            // Erster Satz oder erste Zeile als Titel
            val firstLine = noteText.lines().firstOrNull()?.trim() ?: return null
            
            // Wenn zu kurz oder zu lang, keinen Titel generieren
            if (firstLine.length < 3 || firstLine.length > 50) return null
            
            // Wenn es wie ein Bullet-Point aussieht, keinen Titel
            if (firstLine.startsWith("•") || firstLine.startsWith("-") || firstLine.startsWith("*")) {
                return null
            }
            
            return firstLine
        }
    
    /**
     * Prueft ob ein Titel manuell eingegeben wurde.
     */
    val hasManualTitle: Boolean
        get() = noteTitle.isNotBlank()
}

// MARK: - QuickCaptureViewModel
/**
 * ViewModel für den Quick Capture Screen.
 *
 * @property noteRepository Repository für Notizen
 * @property userPreferencesDataStore DataStore für User-Einstellungen
 */
class QuickCaptureViewModel(
    private val noteRepository: NoteRepository,
    private val userPreferencesDataStore: UserPreferencesDataStore
) : ViewModel() {
    
    // MARK: - State
    
    private val _uiState = MutableStateFlow(QuickCaptureUiState())
    val uiState: StateFlow<QuickCaptureUiState> = _uiState.asStateFlow()
    
    // MARK: - Init
    
    init {
        loadCurrentMood()
    }
    
    /**
     * Lädt den aktuellen Mood aus DataStore.
     */
    private fun loadCurrentMood() {
        viewModelScope.launch {
            try {
                val mood = userPreferencesDataStore.currentMood.first()
                _uiState.update { it.copy(currentMood = mood) }
            } catch (e: Exception) {
                // Fallback zu Neutral
                _uiState.update { it.copy(currentMood = Mood.NEUTRAL) }
            }
        }
    }
    
    // MARK: - Actions
    
    /**
     * Aktualisiert den Notiz-Titel.
     */
    fun updateNoteTitle(title: String) {
        _uiState.update { it.copy(noteTitle = title, errorMessage = null) }
    }
    
    /**
     * Aktualisiert den Notiz-Text.
     */
    fun updateNoteText(text: String) {
        _uiState.update { it.copy(noteText = text, errorMessage = null) }
    }
    
    /**
     * Ändert den Mood für diese Notiz.
     */
    fun changeMood(mood: Mood) {
        _uiState.update { it.copy(currentMood = mood) }
    }
    
    /**
     * Speichert die Notiz.
     */
    fun saveNote() {
        val currentState = _uiState.value
        
        if (currentState.noteText.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Bitte gib einen Text ein") }
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            
            try {
                // Titel und Body intelligent trennen
                val finalTitle = currentState.finalTitle
                val bodyText = if (!currentState.hasManualTitle && finalTitle != null) {
                    // Wenn Titel automatisch generiert wurde, erste Zeile vom Body entfernen
                    currentState.noteText.lines().drop(1).joinToString("\n").trim()
                } else {
                    // Bei manuellem Titel oder keinem Titel: Body bleibt vollstaendig
                    currentState.noteText.trim()
                }
                
                // Notiz erstellen
                val note = Note(
                    title = finalTitle,
                    body = bodyText.ifBlank { finalTitle ?: "" },
                    mood = currentState.currentMood
                )
                
                // Speichern
                val noteId = noteRepository.createNote(note)
                
                // Aktuellen Mood auch in DataStore speichern (fuer naechste Notiz)
                userPreferencesDataStore.setCurrentMood(currentState.currentMood)
                
                _uiState.update { 
                    it.copy(
                        isSaving = false, 
                        isSaved = true,
                        savedNoteId = noteId
                    ) 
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
    
    /**
     * Setzt den State zurück (für erneute Eingabe).
     */
    fun reset() {
        _uiState.update { 
            QuickCaptureUiState(currentMood = it.currentMood) 
        }
    }
    
    /**
     * Löscht die Fehlermeldung.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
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
                return QuickCaptureViewModel(noteRepository, userPreferencesDataStore) as T
            }
        }
    }
}
