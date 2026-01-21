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
import de.codequadrat.promptnote.data.repository.TagRepository
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.domain.model.Tag
import de.codequadrat.promptnote.ui.navigation.Screen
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
 * @property showReminderDialog Ob der Reminder-Dialog angezeigt wird (T-017)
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

    // T-017: Reminder Dialog State
    val showReminderDialog: Boolean = false,
    
    // T-016: Tag Dialog State
    val showTagDialog: Boolean = false,
    val allTags: List<Tag> = emptyList(),

    val errorMessage: String? = null,
    val isNewNote: Boolean = false
) {

    // MARK: - Computed Properties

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

    private fun formatDateTime(dateTime: LocalDateTime): String {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        return dateTime.format(formatter)
    }
}

// MARK: - NoteDetailViewModel
/**
 * ViewModel für den Note Detail Screen.
 *
 * Verantwortlich für:
 * - Laden & Speichern von Notizen
 * - Auto-Save (Debounce)
 * - Mood / Favorit / Löschen
 * - Add-Point Flow
 * - ✅ Reminder (T-017)
 */
class NoteDetailViewModel(
    private val noteRepository: NoteRepository,
    private val tagRepository: TagRepository,
    private val userPreferencesDataStore: UserPreferencesDataStore,
    private val savedStateHandle: SavedStateHandle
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
     * Öffentlicher UI State (read-only)
     */
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    /**
     * Job für Debounce Auto-Save
     */
    private var autoSaveJob: Job? = null

    // MARK: - Init

    init {
        loadNote()
        loadAllTags()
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
                        // Titel und Body extrahieren
                        // Falls Titel gesetzt und Body mit Titel beginnt -> erste Zeile entfernen
                        val (displayTitle, displayBody) = extractTitleAndBody(note)
                        
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                note = note,
                                title = displayTitle,
                                body = displayBody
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
     * Prüft ob Auto-Save in den Einstellungen aktiviert ist.
     */
    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            // Prüfe ob Auto-Save aktiviert ist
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

    // MARK: - Add Point Actions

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
     * Fügt einen Punkt am Ende des Bodys hinzu und speichert.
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
                _uiState.update { it.copy(errorMessage = "Fehler beim Hinzufügen: ${e.message}") }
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
                _uiState.update { it.copy(errorMessage = "Fehler beim Ändern des Moods: ${e.message}") }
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
                _uiState.update { it.copy(errorMessage = "Fehler beim Ändern des Favoriten: ${e.message}") }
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
     * Öffnet den Reminder-Dialog.
     */
    fun openReminderDialog() {
        _uiState.update { it.copy(showReminderDialog = true) }
    }

    /**
     * Schließt den Reminder-Dialog.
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
     * Löscht den Reminder (setzt reminderAt = null).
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
                _uiState.update { it.copy(errorMessage = "Fehler beim Löschen des Reminders: ${e.message}") }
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

    // MARK: - Helper Functions
    
    /**
     * Extrahiert Titel und Body intelligent.
     *
     * Regeln:
     * 1. Wenn Titel gesetzt und Body mit Titel beginnt -> erste Zeile vom Body entfernen
     * 2. Wenn kein Titel gesetzt -> erste Zeile als Titel, Rest als Body
     * 3. Sonst -> Titel und Body wie gespeichert
     *
     * @param note Die zu verarbeitende Notiz
     * @return Pair<Titel, Body>
     */
    private fun extractTitleAndBody(note: Note): Pair<String, String> {
        val originalTitle = note.title
        val originalBody = note.body
        
        // Fall 1: Titel existiert und Body beginnt mit Titel (Duplikat)
        if (!originalTitle.isNullOrBlank() && originalBody.isNotBlank()) {
            val bodyLines = originalBody.lines()
            val firstLine = bodyLines.firstOrNull()?.trim() ?: ""
            
            // Pruefen ob erste Zeile des Body dem Titel entspricht
            if (firstLine == originalTitle.trim() || 
                firstLine.startsWith(originalTitle.trim()) ||
                originalTitle.trim().startsWith(firstLine)) {
                // Erste Zeile entfernen (ist Duplikat des Titels)
                val cleanBody = bodyLines.drop(1).joinToString("\n").trimStart()
                return Pair(originalTitle, cleanBody)
            }
        }
        
        // Fall 2: Kein Titel, aber Body hat Inhalt -> erste Zeile als Titel
        if (originalTitle.isNullOrBlank() && originalBody.isNotBlank()) {
            val bodyLines = originalBody.lines()
            val firstLine = bodyLines.firstOrNull()?.trim() ?: ""
            
            // Nur wenn erste Zeile kein Bullet-Point ist
            if (firstLine.isNotBlank() && !firstLine.startsWith("•")) {
                val extractedTitle = firstLine.take(100) // Max 100 Zeichen
                val restBody = bodyLines.drop(1).joinToString("\n").trimStart()
                return Pair(extractedTitle, restBody)
            }
        }
        
        // Fall 3: Standard - wie gespeichert
        return Pair(originalTitle ?: "", originalBody)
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
            noteRepository: NoteRepository,
            tagRepository: TagRepository,
            userPreferencesDataStore: UserPreferencesDataStore
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NoteDetailViewModel(
                    noteRepository = noteRepository,
                    tagRepository = tagRepository,
                    userPreferencesDataStore = userPreferencesDataStore,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}