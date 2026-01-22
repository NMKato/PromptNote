/**
 * NoteDetailViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 21.01.26 - AI Suggestions Support
 *
 * Beschreibung: ViewModel fuer den Note Detail Screen.
 * Verwaltet Notiz-Bearbeitung mit Auto-Save (Debounce 500ms).
 * Unterstuetzt Add Point (Append-Flow) fuer Incremental Thinking.
 * NEU: AI Smart Suggestions mit Privacy-First Anonymisierung.
 */

package de.codequadrat.promptnote.ui.screens.notedetail

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.codequadrat.promptnote.data.local.database.PromptNoteDatabase
import de.codequadrat.promptnote.data.repository.NoteRepository
import de.codequadrat.promptnote.data.repository.TagRepository
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import de.codequadrat.promptnote.domain.model.AnonymizedDigest
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.domain.model.PIIMapping
import de.codequadrat.promptnote.domain.model.RejectReasonCode
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.domain.model.Tag
import de.codequadrat.promptnote.domain.usecase.AnonymizeNoteResult
import de.codequadrat.promptnote.domain.usecase.AnonymizeNoteUseCase
import de.codequadrat.promptnote.domain.usecase.GenerateSuggestionsResult
import de.codequadrat.promptnote.domain.usecase.GenerateSuggestionsUseCase
import de.codequadrat.promptnote.domain.usecase.UpdateLearningWeightsUseCase
import de.codequadrat.promptnote.ui.components.AI_TRIGGER_MIN_CHARS
import de.codequadrat.promptnote.ui.navigation.Screen
import de.codequadrat.promptnote.ui.screens.noteslist.NotesListViewModel.Companion.DEBOUNCE_DELAY_MS
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

// MARK: - NoteDetail UI State
/**
 * UI State fuer den Note Detail Screen.
 *
 * @property note Die aktuelle Notiz
 * @property title Der bearbeitete Titel
 * @property body Der bearbeitete Body
 * @property isLoading Ob die Notiz geladen wird
 * @property isSaving Ob gerade gespeichert wird
 * @property isDeleted Ob die Notiz geloescht wurde
 * @property showDeleteDialog Ob der Loesch-Dialog angezeigt wird
 * @property showMoodDialog Ob der Mood-Dialog angezeigt wird
 * @property showAddPointSheet Ob das Add-Point Sheet angezeigt wird
 * @property showReminderDialog Ob der Reminder-Dialog angezeigt wird (T-017)
 * @property errorMessage Fehlermeldung falls vorhanden
 * @property isNewNote Ob es eine neue Notiz ist
 * @property aiState AI Suggestions State (NEU)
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

    // T-017: Reminder Dialog State
    val showReminderDialog: Boolean = false,
    
    // T-016: Tag Dialog State
    val showTagDialog: Boolean = false,
    val allTags: List<Tag> = emptyList(),

    val errorMessage: String? = null,
    val isNewNote: Boolean = false,
    
    // MARK: - AI Suggestions State (NEU)
    val aiState: AISuggestionsState = AISuggestionsState()
) {

    // MARK: - Computed Properties

    /**
     * Prueft ob Aenderungen vorhanden sind.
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
     * Tags der aktuellen Notiz.
     */
    val tags: List<Tag>
        get() = note?.tags ?: emptyList()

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
    
    /**
     * Gesamte Textlaenge (Title + Body).
     */
    val totalTextLength: Int
        get() = title.length + body.length
    
    /**
     * Ob der AI Trigger Button angezeigt werden soll.
     */
    val showAITrigger: Boolean
        get() = totalTextLength >= AI_TRIGGER_MIN_CHARS && !aiState.isLoading

    private fun formatDateTime(dateTime: LocalDateTime): String {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        return dateTime.format(formatter)
    }
}

// MARK: - AI Suggestions State
/**
 * State fuer AI Suggestions Feature.
 */
data class AISuggestionsState(
    val isLoading: Boolean = false,
    val suggestions: List<Suggestion> = emptyList(),
    val errorMessage: String? = null,
    val showPreviewDialog: Boolean = false,
    val showRejectDialog: Boolean = false,
    val currentDigest: AnonymizedDigest? = null,
    val currentMappings: List<PIIMapping> = emptyList(),
    val suggestionToReject: Suggestion? = null
) {
    /**
     * Anzahl neuer (unbearbeiteter) Suggestions.
     */
    val newSuggestionsCount: Int
        get() = suggestions.count { it.isNew }
    
    /**
     * Ob Suggestions vorhanden sind.
     */
    val hasSuggestions: Boolean
        get() = suggestions.isNotEmpty()
}

// MARK: - NoteDetailViewModel
/**
 * ViewModel fuer den Note Detail Screen.
 *
 * Verantwortlich fuer:
 * - Laden & Speichern von Notizen
 * - Auto-Save (Debounce)
 * - Mood / Favorit / Loeschen
 * - Add-Point Flow
 * - Reminder (T-017)
 * - AI Smart Suggestions (NEU)
 */
class NoteDetailViewModel(
    private val noteRepository: NoteRepository,
    private val tagRepository: TagRepository,
    private val userPreferencesDataStore: UserPreferencesDataStore,
    private val savedStateHandle: SavedStateHandle,
    private val context: Context
) : ViewModel() {

    // MARK: - Properties

    /**
     * Note-ID aus der Navigation
     * 0 = neue Notiz
     */
    private val noteId: Long =
        savedStateHandle.get<Long>(Screen.NoteDetail.ARG_NOTE_ID) ?: 0L

    /**
     * Interner UI State (Mutable)
     */
    private val _uiState = MutableStateFlow(NoteDetailUiState())

    /**
     * Oeffentlicher UI State (read-only)
     */
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    /**
     * Job fuer Debounce Auto-Save
     */
    private var autoSaveJob: Job? = null
    
    // MARK: - AI Dependencies (Lazy Init)
    
    private val database by lazy { PromptNoteDatabase.getInstance(context) }
    
    private val generateSuggestionsUseCase by lazy {
        GenerateSuggestionsUseCase(
            context = context,
            suggestionDao = database.suggestionDao(),
            piiMapDao = database.piiMapDao(),
            learningWeightsDao = database.learningWeightsDao(),
            suggestionRequestDao = database.suggestionRequestDao()
        )
    }
    
    private val updateLearningWeightsUseCase by lazy {
        UpdateLearningWeightsUseCase(
            suggestionDao = database.suggestionDao(),
            learningWeightsDao = database.learningWeightsDao()
        )
    }
    
    private val anonymizeNoteUseCase by lazy {
        AnonymizeNoteUseCase(context, database.piiMapDao())
    }

    // MARK: - Init

    init {
        loadNote()
        loadAllTags()
        initializeLearningWeights()
    }
    
    // MARK: - Initialize Learning Weights
    
    /**
     * Initialisiert Learning Weights beim ersten Start.
     */
    private fun initializeLearningWeights() {
        viewModelScope.launch {
            try {
                updateLearningWeightsUseCase.initializeWeightsIfNeeded()
            } catch (e: Exception) {
                // Ignorieren - nicht kritisch
            }
        }
    }
    
    // MARK: - Load All Tags
    
    /**
     * Laedt alle verfuegbaren Tags fuer Vorschlaege.
     */
    private fun loadAllTags() {
        viewModelScope.launch {
            tagRepository.getAllTags().collect { tags ->
                _uiState.update { it.copy(allTags = tags) }
            }
        }
    }

    // MARK: - Load Note

    /**
     * Laedt die Notiz oder erstellt eine neue.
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
                        // Titel und Body extrahieren
                        val (displayTitle, displayBody) = extractTitleAndBody(note)
                        
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                note = note,
                                title = displayTitle,
                                body = displayBody
                            )
                        }
                        
                        // Bestehende Suggestions laden
                        loadExistingSuggestions(note.id)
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
    
    // MARK: - Load Existing Suggestions
    
    /**
     * Laedt bestehende Suggestions fuer eine Notiz.
     */
    private fun loadExistingSuggestions(noteId: Long) {
        viewModelScope.launch {
            try {
                val entities = database.suggestionDao().getAllForNote(noteId)
                val suggestions = entities.map { it.toDomainModel() }
                
                _uiState.update { state ->
                    state.copy(
                        aiState = state.aiState.copy(suggestions = suggestions)
                    )
                }
            } catch (e: Exception) {
                // Ignorieren - nicht kritisch
            }
        }
    }

    // MARK: - Edit Actions

    /**
     * Aktualisiert den Titel und plant Auto-Save.
     */
    fun updateTitle(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
        scheduleAutoSave()
    }

    /**
     * Aktualisiert den Body und plant Auto-Save.
     */
    fun updateBody(newBody: String) {
        _uiState.update { it.copy(body = newBody) }
        scheduleAutoSave()
    }

    /**
     * Plant Auto-Save mit Debounce (500ms).
     * Prueft ob Auto-Save in den Einstellungen aktiviert ist.
     */
    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            // Pruefe ob Auto-Save aktiviert ist
            val preferences = userPreferencesDataStore.userPreferences.first()
            if (!preferences.autoSaveEnabled) {
                // Auto-Save deaktiviert - nicht automatisch speichern
                return@launch
            }
            
            delay(DEBOUNCE_DELAY_MS)
            saveNote()
        }
    }

    /**
     * Speichert die Notiz sofort.
     * Leere Notizen werden nicht gespeichert.
     */
    fun saveNote() {
        val state = _uiState.value
        val note = state.note ?: return

        // Nicht speichern wenn leer
        if (state.title.isBlank() && state.body.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            try {
                val updatedNote = note.copy(
                    title = state.title.ifBlank { null },
                    body = state.body,
                    updatedAt = LocalDateTime.now()
                )

                if (state.isNewNote && note.id == 0L) {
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

    // =========================================================================
    // MARK: - AI Suggestions Actions (NEU)
    // =========================================================================
    
    /**
     * Startet die AI-Analyse (zeigt erst Preview Dialog).
     */
    fun requestAISuggestions() {
        val state = _uiState.value
        val note = state.note ?: return
        
        // Pruefe minimale Textlaenge
        if (state.totalTextLength < AI_TRIGGER_MIN_CHARS) {
            _uiState.update { 
                it.copy(errorMessage = "Mindestens $AI_TRIGGER_MIN_CHARS Zeichen erforderlich") 
            }
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(aiState = it.aiState.copy(isLoading = true)) }
            
            try {
                // Erstelle temporaere Notiz mit aktuellem Inhalt
                val tempNote = note.copy(
                    title = state.title.ifBlank { null },
                    body = state.body
                )
                
                // Anonymisiere fuer Preview
                val anonymizeResult = anonymizeNoteUseCase.execute(tempNote, saveMappings = false)
                
                when (anonymizeResult) {
                    is AnonymizeNoteResult.Success -> {
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(
                                    isLoading = false,
                                    showPreviewDialog = true,
                                    currentDigest = anonymizeResult.digest,
                                    currentMappings = anonymizeResult.mappings
                                )
                            ) 
                        }
                    }
                    is AnonymizeNoteResult.InsufficientContent -> {
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(isLoading = false),
                                errorMessage = "Notiz hat zu wenig Inhalt fuer Analyse"
                            ) 
                        }
                    }
                    is AnonymizeNoteResult.Error -> {
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(isLoading = false),
                                errorMessage = anonymizeResult.message
                            ) 
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        aiState = it.aiState.copy(isLoading = false),
                        errorMessage = "Fehler bei der Vorbereitung: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * Schliesst den Preview Dialog.
     */
    fun dismissPreviewDialog() {
        _uiState.update { 
            it.copy(
                aiState = it.aiState.copy(
                    showPreviewDialog = false,
                    currentDigest = null,
                    currentMappings = emptyList()
                )
            ) 
        }
    }
    
    /**
     * Bestaetigt und startet die AI-Generierung.
     */
    fun confirmAndGenerateSuggestions() {
        val state = _uiState.value
        var note = state.note ?: return
        
        viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    aiState = it.aiState.copy(
                        isLoading = true,
                        showPreviewDialog = false
                    )
                ) 
            }
            
            try {
                // Stelle sicher dass Notiz gespeichert ist
                if (note.id == 0L && state.isNewNote) {
                    val newId = noteRepository.createNote(
                        note.copy(
                            title = state.title.ifBlank { null },
                            body = state.body,
                            updatedAt = LocalDateTime.now()
                        )
                    )
                    note = noteRepository.getNoteByIdOnce(newId) ?: return@launch
                    _uiState.update { it.copy(isNewNote = false, note = note) }
                }
                
                // Generiere Suggestions
                val result = generateSuggestionsUseCase.execute(
                    note = note.copy(
                        title = state.title.ifBlank { null },
                        body = state.body
                    ),
                    currentMood = state.currentMood,
                    openTaskCount = state.pointCount
                )
                
                when (result) {
                    is GenerateSuggestionsResult.Success -> {
                        // Lade alle Suggestions neu (inkl. neue)
                        loadExistingSuggestions(note.id)
                        
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(
                                    isLoading = false,
                                    errorMessage = null
                                )
                            ) 
                        }
                    }
                    is GenerateSuggestionsResult.Error -> {
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(
                                    isLoading = false,
                                    errorMessage = result.message
                                )
                            ) 
                        }
                    }
                    is GenerateSuggestionsResult.InsufficientContent -> {
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(
                                    isLoading = false,
                                    errorMessage = "Notiz hat zu wenig Inhalt"
                                )
                            ) 
                        }
                    }
                    is GenerateSuggestionsResult.ApiNotAvailable -> {
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(
                                    isLoading = false,
                                    errorMessage = "API nicht verfuegbar. Bitte API Key pruefen."
                                )
                            ) 
                        }
                    }
                    is GenerateSuggestionsResult.RateLimited -> {
                        _uiState.update { 
                            it.copy(
                                aiState = it.aiState.copy(
                                    isLoading = false,
                                    errorMessage = "Tageslimit erreicht. Versuche es morgen erneut."
                                )
                            ) 
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        aiState = it.aiState.copy(
                            isLoading = false,
                            errorMessage = "Fehler: ${e.message}"
                        )
                    ) 
                }
            }
        }
    }
    
    /**
     * Akzeptiert eine Suggestion.
     */
    fun acceptSuggestion(suggestion: Suggestion) {
        viewModelScope.launch {
            try {
                updateLearningWeightsUseCase.acceptSuggestion(suggestion.id)
                
                // Update lokale Liste
                _uiState.update { state ->
                    state.copy(
                        aiState = state.aiState.copy(
                            suggestions = state.aiState.suggestions.map { 
                                if (it.id == suggestion.id) it.accept() else it 
                            }
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler: ${e.message}") }
            }
        }
    }
    
    /**
     * Zeigt den Reject-Dialog fuer eine Suggestion.
     */
    fun showRejectDialog(suggestion: Suggestion) {
        _uiState.update { 
            it.copy(
                aiState = it.aiState.copy(
                    showRejectDialog = true,
                    suggestionToReject = suggestion
                )
            ) 
        }
    }
    
    /**
     * Schliesst den Reject-Dialog.
     */
    fun dismissRejectDialog() {
        _uiState.update { 
            it.copy(
                aiState = it.aiState.copy(
                    showRejectDialog = false,
                    suggestionToReject = null
                )
            ) 
        }
    }
    
    /**
     * Lehnt eine Suggestion mit optionalem Grund ab.
     */
    fun rejectSuggestion(reasonCode: RejectReasonCode?) {
        val suggestion = _uiState.value.aiState.suggestionToReject ?: return
        
        viewModelScope.launch {
            try {
                updateLearningWeightsUseCase.rejectSuggestion(suggestion.id, reasonCode)
                
                // Update lokale Liste
                _uiState.update { state ->
                    state.copy(
                        aiState = state.aiState.copy(
                            suggestions = state.aiState.suggestions.map { 
                                if (it.id == suggestion.id) it.reject(reasonCode) else it 
                            },
                            showRejectDialog = false,
                            suggestionToReject = null
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        aiState = it.aiState.copy(
                            showRejectDialog = false,
                            suggestionToReject = null
                        ),
                        errorMessage = "Fehler: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * Kopiert den Prompt-Text einer Suggestion.
     * Gibt den Text zurueck (Clipboard wird in UI gehandelt).
     */
    fun getPromptTextForCopy(suggestion: Suggestion): String {
        return suggestion.promptText
    }
    
    /**
     * Loescht AI Error Message.
     */
    fun clearAIError() {
        _uiState.update { 
            it.copy(aiState = it.aiState.copy(errorMessage = null)) 
        }
    }
    
    /**
     * Löscht alle AI Suggestions für die aktuelle Notiz.
     * Entfernt sie aus der UI und aus der Datenbank.
     */
    fun clearAllSuggestions() {
        val note = _uiState.value.note ?: return
        
        viewModelScope.launch {
            try {
                // Aus Datenbank löschen wenn Note gespeichert ist
                if (note.id != 0L) {
                    database.suggestionDao().deleteAllForNote(note.id)
                }
                
                // UI State zurücksetzen
                _uiState.update { state ->
                    state.copy(
                        aiState = state.aiState.copy(
                            suggestions = emptyList(),
                            currentDigest = null,
                            currentMappings = emptyList()
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(errorMessage = "Fehler beim Löschen: ${e.message}") 
                }
            }
        }
    }
    
    /**
     * Löscht eine einzelne AI Suggestion.
     */
    fun deleteSuggestion(suggestion: Suggestion) {
        viewModelScope.launch {
            try {
                // Aus Datenbank löschen
                database.suggestionDao().deleteById(suggestion.id)
                
                // Aus UI State entfernen
                _uiState.update { state ->
                    state.copy(
                        aiState = state.aiState.copy(
                            suggestions = state.aiState.suggestions.filter { it.id != suggestion.id }
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(errorMessage = "Fehler beim Löschen: ${e.message}") 
                }
            }
        }
    }

    // MARK: - Add Point Actions

    /**
     * Oeffnet das Add-Point Sheet.
     */
    fun openAddPointSheet() {
        _uiState.update { it.copy(showAddPointSheet = true) }
    }

    /**
     * Schliesst das Add-Point Sheet.
     */
    fun closeAddPointSheet() {
        _uiState.update { it.copy(showAddPointSheet = false) }
    }

    /**
     * Fuegt einen Punkt am Ende des Bodys hinzu und speichert.
     */
    fun addPoint(pointText: String) {
        val state = _uiState.value
        val note = state.note ?: return
        if (pointText.isBlank()) return

        viewModelScope.launch {
            try {
                val bulletPoint = "• $pointText"

                val newBody = when {
                    state.body.isBlank() -> bulletPoint
                    state.body.endsWith("\n") -> state.body + bulletPoint
                    else -> state.body + "\n" + bulletPoint
                }

                // UI sofort aktualisieren
                _uiState.update { it.copy(body = newBody, showAddPointSheet = false) }

                // Note aktualisieren
                val updated = note.copy(body = newBody, updatedAt = LocalDateTime.now())

                // Wenn Note noch nicht gespeichert ist -> zuerst create
                if (updated.id == 0L && state.isNewNote) {
                    val newId = noteRepository.createNote(
                        updated.copy(
                            title = state.title.ifBlank { null }
                        )
                    )
                    val saved = noteRepository.getNoteByIdOnce(newId)
                    _uiState.update { it.copy(isNewNote = false, note = saved) }
                } else {
                    noteRepository.updateNote(updated)
                    _uiState.update { it.copy(note = updated) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Hinzufuegen: ${e.message}") }
            }
        }
    }

    // MARK: - Mood Actions

    /**
     * Oeffnet den Mood-Dialog.
     */
    fun openMoodDialog() {
        _uiState.update { it.copy(showMoodDialog = true) }
    }

    /**
     * Schliesst den Mood-Dialog.
     */
    fun closeMoodDialog() {
        _uiState.update { it.copy(showMoodDialog = false) }
    }

    /**
     * Aendert den Mood der Notiz.
     */
    fun changeMood(mood: Mood) {
        val currentNote = _uiState.value.note ?: return

        viewModelScope.launch {
            try {
                if (currentNote.id != 0L) {
                    noteRepository.setMood(currentNote.id, mood)
                }

                val updated = currentNote.copy(mood = mood, updatedAt = LocalDateTime.now())

                _uiState.update {
                    it.copy(
                        note = updated,
                        showMoodDialog = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Aendern des Moods: ${e.message}") }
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
                if (currentNote.id != 0L) {
                    noteRepository.toggleFavorite(currentNote.id)
                }

                val updated = currentNote.copy(
                    isFavorite = !currentNote.isFavorite,
                    updatedAt = LocalDateTime.now()
                )

                _uiState.update { it.copy(note = updated) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Aendern des Favoriten: ${e.message}") }
            }
        }
    }

    // MARK: - Toggle Completed
    fun toggleCompleted() {
        val state = _uiState.value
        var note = state.note ?: return

        viewModelScope.launch {
            try {
                //wenn Note noch keine ID hat: erst speichern/erstellen
                if (note.id == 0L && state.isNewNote) {
                    val newId = noteRepository.createNote(
                        note.copy(
                            title = state.title.ifBlank { null },
                            body = state.body,
                            updatedAt = LocalDateTime.now()
                        )
                    )
                    note = noteRepository.getNoteByIdOnce(newId) ?: return@launch
                    _uiState.update { it.copy(isNewNote = false, note = note) }
                }
                val newValue = !(note.isCompleted)
                noteRepository.setCompleted(note.id, newValue)

                val updated = note.copy(
                    isCompleted = newValue,
                    completedAt = if(newValue) LocalDateTime.now() else null,
                    updatedAt = LocalDateTime.now()
                )

                _uiState.update { it.copy(note = updated) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Erledigt setzen: ${e.message}") }
            }
        }
    }

    // MARK: - Delete Actions

    /**
     * Oeffnet den Loesch-Dialog.
     */
    fun openDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    /**
     * Schliesst den Loesch-Dialog.
     */
    fun closeDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    /**
     * Loescht die Notiz.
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
                _uiState.update { it.copy(errorMessage = "Fehler beim Loeschen: ${e.message}") }
            }
        }
    }
    
    // MARK: - Tag Actions (T-016)
    
    /**
     * Oeffnet den Tag-Dialog.
     */
    fun openTagDialog() {
        _uiState.update { it.copy(showTagDialog = true) }
    }
    
    /**
     * Schliesst den Tag-Dialog.
     */
    fun closeTagDialog() {
        _uiState.update { it.copy(showTagDialog = false) }
    }
    
    /**
     * Fuegt einen Tag zur Notiz hinzu.
     * Erstellt den Tag falls er nicht existiert.
     *
     * @param tagName Name des Tags
     */
    fun addTagToNote(tagName: String) {
        val state = _uiState.value
        var note = state.note ?: return
        
        if (tagName.isBlank()) return
        
        viewModelScope.launch {
            try {
                // Sicherstellen dass Notiz gespeichert ist
                if (note.id == 0L && state.isNewNote) {
                    val newId = noteRepository.createNote(
                        note.copy(
                            title = state.title.ifBlank { null },
                            body = state.body,
                            updatedAt = LocalDateTime.now()
                        )
                    )
                    note = noteRepository.getNoteByIdOnce(newId) ?: return@launch
                    _uiState.update { it.copy(isNewNote = false, note = note) }
                }
                
                // Tag erstellen oder holen
                val tagId = tagRepository.getOrCreateTag(tagName.trim())
                
                // Tag zur Notiz hinzufuegen
                noteRepository.addTagToNote(note.id, tagId)
                
                // Aktualisierte Notiz laden
                val updatedNote = noteRepository.getNoteByIdOnce(note.id)
                _uiState.update { it.copy(note = updatedNote) }
                
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Hinzufuegen des Tags: ${e.message}") }
            }
        }
    }
    
    /**
     * Entfernt einen Tag von der Notiz.
     *
     * @param tag Der zu entfernende Tag
     */
    fun removeTagFromNote(tag: Tag) {
        val note = _uiState.value.note ?: return
        
        if (note.id == 0L) return
        
        viewModelScope.launch {
            try {
                noteRepository.removeTagFromNote(note.id, tag.id)
                
                // Aktualisierte Notiz laden
                val updatedNote = noteRepository.getNoteByIdOnce(note.id)
                _uiState.update { it.copy(note = updatedNote) }
                
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Entfernen des Tags: ${e.message}") }
            }
        }
    }

    // MARK: - Reminder (T-017)

    /**
     * Oeffnet den Reminder-Dialog.
     */
    fun openReminderDialog() {
        _uiState.update { it.copy(showReminderDialog = true) }
    }

    /**
     * Schliesst den Reminder-Dialog.
     */
    fun closeReminderDialog() {
        _uiState.update { it.copy(showReminderDialog = false) }
    }

    /**
     * Speichert einen Reminder.
     * Falls die Notiz noch keine ID hat, wird sie vorher erstellt.
     */
    fun saveReminder(reminderAt: LocalDateTime) {
        if (reminderAt.isBefore(LocalDateTime.now())) {
            _uiState.update { it.copy(errorMessage = "Reminder darf nicht in der Vergangenheit liegen.") }
            return
        }

        val state = _uiState.value
        val note = state.note ?: return

        viewModelScope.launch {
            try {
                // Sicherstellen, dass eine ID existiert
                val ensuredId: Long =
                    if (note.id == 0L) {
                        val createdId = noteRepository.createNote(
                            note.copy(
                                title = state.title.ifBlank { null },
                                body = state.body,
                                updatedAt = LocalDateTime.now()
                            )
                        )
                        val saved = noteRepository.getNoteByIdOnce(createdId)
                        _uiState.update { it.copy(isNewNote = false, note = saved) }
                        createdId
                    } else note.id

                // Reminder in DB setzen
                noteRepository.setReminder(ensuredId, reminderAt)

                // UI updaten
                val newNote = (_uiState.value.note ?: note).copy(
                    reminderAt = reminderAt,
                    updatedAt = LocalDateTime.now()
                )

                _uiState.update { it.copy(note = newNote, showReminderDialog = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Setzen des Reminders: ${e.message}") }
            }
        }
    }

    /**
     * Loescht den Reminder (setzt reminderAt = null).
     */
    fun deleteReminder() {
        val note = _uiState.value.note ?: return

        if (note.id == 0L) {
            _uiState.update { it.copy(showReminderDialog = false) }
            return
        }

        viewModelScope.launch {
            try {
                noteRepository.setReminder(note.id, null)

                val updated = note.copy(
                    reminderAt = null,
                    updatedAt = LocalDateTime.now()
                )

                _uiState.update { it.copy(note = updated, showReminderDialog = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Fehler beim Loeschen des Reminders: ${e.message}") }
            }
        }
    }

    // MARK: - Navigation

    /**
     * Speichert vor dem Zuruecknavigieren.
     * Markiert offene Suggestions als ignoriert.
     */
    fun onBackNavigation() {
        autoSaveJob?.cancel()
        saveNote()
        
        // Markiere offene Suggestions als ignoriert
        val note = _uiState.value.note
        if (note != null && note.id != 0L) {
            viewModelScope.launch {
                try {
                    updateLearningWeightsUseCase.ignoreAllForNote(note.id)
                } catch (e: Exception) {
                    // Ignorieren
                }
            }
        }
    }

    // MARK: - Error Handling

    /**
     * Loescht die Fehlermeldung.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // MARK: - Helper Functions
    
    /**
     * Extrahiert Titel und Body intelligent.
     */
    private fun extractTitleAndBody(note: Note): Pair<String, String> {
        val originalTitle = note.title
        val originalBody = note.body
        
        // Fall 1: Titel existiert und Body beginnt mit Titel (Duplikat)
        if (!originalTitle.isNullOrBlank() && originalBody.isNotBlank()) {
            val bodyLines = originalBody.lines()
            val firstLine = bodyLines.firstOrNull()?.trim() ?: ""
            
            if (firstLine == originalTitle.trim() || 
                firstLine.startsWith(originalTitle.trim()) ||
                originalTitle.trim().startsWith(firstLine)) {
                val cleanBody = bodyLines.drop(1).joinToString("\n").trimStart()
                return Pair(originalTitle, cleanBody)
            }
        }
        
        // Fall 2: Kein Titel, aber Body hat Inhalt -> erste Zeile als Titel
        if (originalTitle.isNullOrBlank() && originalBody.isNotBlank()) {
            val bodyLines = originalBody.lines()
            val firstLine = bodyLines.firstOrNull()?.trim() ?: ""
            
            if (firstLine.isNotBlank() && !firstLine.startsWith("•")) {
                val extractedTitle = firstLine.take(100)
                val restBody = bodyLines.drop(1).joinToString("\n").trimStart()
                return Pair(extractedTitle, restBody)
            }
        }
        
        // Fall 3: Standard
        return Pair(originalTitle ?: "", originalBody)
    }

    // MARK: - Companion

    companion object {
        /**
         * Debounce-Verzoegerung fuer Auto-Save in Millisekunden.
         */
        const val DEBOUNCE_DELAY_MS = 500L

        /**
         * Factory fuer ViewModel-Erstellung.
         */
        fun provideFactory(
            noteRepository: NoteRepository,
            tagRepository: TagRepository,
            userPreferencesDataStore: UserPreferencesDataStore,
            context: Context
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NoteDetailViewModel(
                    noteRepository = noteRepository,
                    tagRepository = tagRepository,
                    userPreferencesDataStore = userPreferencesDataStore,
                    savedStateHandle = createSavedStateHandle(),
                    context = context
                )
            }
        }
    }
}
