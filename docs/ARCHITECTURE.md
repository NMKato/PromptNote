# PromptNote - Architecture Documentation

> Detaillierte technische Dokumentation der App-Architektur

---

## Inhaltsverzeichnis

1. [Überblick](#überblick)
2. [Layer Architecture](#layer-architecture)
3. [Data Flow](#data-flow)
4. [AI Integration](#ai-integration)
5. [Database Schema](#database-schema)
6. [Navigation](#navigation)
7. [State Management](#state-management)

---

## Überblick

PromptNote folgt den Prinzipien der **Clean Architecture** mit einer klaren Trennung in drei Layer:

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐  │
│  │   Screens   │  │  ViewModels │  │   Components    │  │
│  └─────────────┘  └─────────────┘  └─────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                      Domain Layer                        │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐  │
│  │   Models    │  │  Use Cases  │  │  Repositories   │  │
│  │             │  │             │  │  (Interfaces)   │  │
│  └─────────────┘  └─────────────┘  └─────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                       Data Layer                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐  │
│  │    Room     │  │  DataStore  │  │   OpenAI API    │  │
│  │  Database   │  │             │  │                 │  │
│  └─────────────┘  └─────────────┘  └─────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

---

## Layer Architecture

### Presentation Layer

Verantwortlich für die UI und User Interactions.

```kotlin
// Screen Example
@Composable
fun NoteDetailScreen(
    viewModel: NoteDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    NoteDetailContent(
        uiState = uiState,
        onTitleChange = viewModel::updateTitle,
        onBodyChange = viewModel::updateBody,
        // ...
    )
}

// ViewModel Example
class NoteDetailViewModel(
    private val noteRepository: NoteRepository,
    private val generateSuggestionsUseCase: GenerateSuggestionsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()
    
    fun updateTitle(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
        scheduleAutoSave()
    }
}
```

### Domain Layer

Enthält Business Logic und ist unabhängig von Framework-Details.

```kotlin
// Domain Model
data class Note(
    val id: Long = 0,
    val title: String? = null,
    val body: String,
    val mood: Mood,
    val isFavorite: Boolean = false,
    val isCompleted: Boolean = false,
    val reminderAt: LocalDateTime? = null,
    val tags: List<Tag> = emptyList(),
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

// Use Case
class GenerateSuggestionsUseCase(
    private val context: Context,
    private val suggestionDao: SuggestionDao
) {
    suspend fun execute(note: Note, currentMood: Mood): GenerateSuggestionsResult {
        // 1. Anonymize PII
        // 2. Build prompt
        // 3. Call OpenAI API
        // 4. Parse & save suggestions
        // 5. Restore PII
    }
}

// Repository Interface
interface NoteRepository {
    fun getAllNotes(): Flow<List<Note>>
    suspend fun getNoteByIdOnce(id: Long): Note?
    suspend fun createNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(id: Long)
}
```

### Data Layer

Implementiert Datenzugriff und externe APIs.

```kotlin
// Repository Implementation
class NoteRepositoryImpl(
    private val noteDao: NoteDao
) : NoteRepository {
    
    override fun getAllNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    override suspend fun createNote(note: Note): Long {
        return noteDao.insert(note.toEntity())
    }
}

// Room Entity
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String?,
    val body: String,
    val mood: String,
    val isFavorite: Boolean,
    val isCompleted: Boolean,
    // ...
)
```

---

## Data Flow

### Unidirectional Data Flow (UDF)

```
┌─────────────────────────────────────────────────────────┐
│                         User                             │
│                          │                               │
│                          ▼                               │
│  ┌─────────────────────────────────────────────────┐    │
│  │                    UI Event                      │    │
│  │            (Click, Type, Swipe)                  │    │
│  └─────────────────────────────────────────────────┘    │
│                          │                               │
│                          ▼                               │
│  ┌─────────────────────────────────────────────────┐    │
│  │                  ViewModel                       │    │
│  │           (Process & Update State)               │    │
│  └─────────────────────────────────────────────────┘    │
│                          │                               │
│                          ▼                               │
│  ┌─────────────────────────────────────────────────┐    │
│  │                   UI State                       │    │
│  │              (Immutable Data)                    │    │
│  └─────────────────────────────────────────────────┘    │
│                          │                               │
│                          ▼                               │
│  ┌─────────────────────────────────────────────────┐    │
│  │                Compose UI                        │    │
│  │            (Render based on State)               │    │
│  └─────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

### Auto-Save Flow

```kotlin
// Debounced Auto-Save (500ms)
private var autoSaveJob: Job? = null

private fun scheduleAutoSave() {
    autoSaveJob?.cancel()
    autoSaveJob = viewModelScope.launch {
        delay(500L)  // Debounce
        saveNote()
    }
}
```

---

## AI Integration

### Privacy-First Anonymisierung

```
┌──────────────────────────────────────────────────────────┐
│                    User's Note                            │
│  "Meeting mit Max Müller am 15.01. in Berlin.            │
│   Tel: 0171-1234567, Budget: 50.000€"                    │
└──────────────────────────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                  PII Detection                            │
│  - Namen: Max Müller → [PERSON_1]                        │
│  - Datum: 15.01. → [DATE_1]                              │
│  - Ort: Berlin → [LOCATION_1]                            │
│  - Telefon: 0171-1234567 → [PHONE_1]                     │
│  - Betrag: 50.000€ → [MONEY_1]                           │
└──────────────────────────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                  Anonymized Digest                        │
│  "Meeting mit [PERSON_1] am [DATE_1] in [LOCATION_1].    │
│   Tel: [PHONE_1], Budget: [MONEY_1]"                     │
└──────────────────────────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                    OpenAI API                             │
│  POST /v1/chat/completions                               │
│  Model: gpt-4-turbo-preview                              │
└──────────────────────────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                  AI Suggestions                           │
│  - "Agenda für Meeting mit [PERSON_1] erstellen"         │
│  - "[LOCATION_1] Reiseplanung prüfen"                    │
└──────────────────────────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                   PII Restoration                         │
│  - "Agenda für Meeting mit Max Müller erstellen"         │
│  - "Berlin Reiseplanung prüfen"                          │
└──────────────────────────────────────────────────────────┘
```

### Prompt Template (V2.1)

```kotlin
val systemPrompt = """
Du bist ein hilfreicher Assistent für Notiz-Analyse.
Analysiere die Notiz und gib GENAU 3 konkrete Vorschläge.

Format (JSON):
{
  "suggestions": [
    {
      "type": "PLANNING|RESEARCH|CREATIVE|QUESTION|CHECKLIST",
      "title": "Kurzer Titel (max 50 Zeichen)",
      "description": "Beschreibung (max 150 Zeichen)",
      "effort": "S|M|L",
      "prompt_text": "Vollständiger Prompt (max 1200 Zeichen)"
    }
  ]
}
"""
```

### Learning Weights

Das System lernt aus User-Feedback:

```kotlin
data class LearningWeight(
    val category: String,      // z.B. "PLANNING"
    val subcategory: String,   // z.B. "meeting_prep"
    val weight: Float,         // 0.0 - 2.0
    val acceptCount: Int,
    val rejectCount: Int
)

// Accept: weight += 0.1 (max 2.0)
// Reject: weight -= 0.2 (min 0.1)
```

---

## Database Schema

### Room Database

```kotlin
@Database(
    entities = [
        NoteEntity::class,
        TagEntity::class,
        NoteTagCrossRef::class,
        SuggestionEntity::class,
        PIIMapEntity::class,
        LearningWeightsEntity::class,
        SuggestionRequestEntity::class
    ],
    version = 3
)
abstract class PromptNoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao
    abstract fun suggestionDao(): SuggestionDao
    abstract fun piiMapDao(): PIIMapDao
    abstract fun learningWeightsDao(): LearningWeightsDao
    abstract fun suggestionRequestDao(): SuggestionRequestDao
}
```

### Migrations

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            ALTER TABLE notes ADD COLUMN isCompleted INTEGER NOT NULL DEFAULT 0
        """)
        database.execSQL("""
            ALTER TABLE notes ADD COLUMN completedAt INTEGER
        """)
    }
}
```

---

## Navigation

### Navigation Graph

```kotlin
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Notes : Screen("notes")
    data object Reminders : Screen("reminders")
    data object Settings : Screen("settings")
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object QuickCapture : Screen("quick_capture")
    data object Calendar : Screen("calendar")
    data object CompletedNotes : Screen("completed_notes")
    
    data object NoteDetail : Screen("note_detail/{noteId}") {
        fun createRoute(noteId: Long) = "note_detail/$noteId"
    }
}
```

### Navigation Flow

```
┌─────────┐     ┌────────────┐     ┌──────┐
│  Splash │ ──▶ │ Onboarding │ ──▶ │ Home │
└─────────┘     └────────────┘     └──────┘
                                      │
          ┌───────────────────────────┼───────────────────────────┐
          │                           │                           │
          ▼                           ▼                           ▼
    ┌───────────┐              ┌────────────┐              ┌──────────┐
    │   Notes   │              │  Calendar  │              │ Settings │
    └───────────┘              └────────────┘              └──────────┘
          │
          ▼
    ┌────────────┐
    │ NoteDetail │
    └────────────┘
```

---

## State Management

### UI State Pattern

```kotlin
data class NoteDetailUiState(
    // Data
    val note: Note? = null,
    val title: String = "",
    val body: String = "",
    
    // Loading States
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    
    // Dialog States
    val showDeleteDialog: Boolean = false,
    val showMoodDialog: Boolean = false,
    val showReminderDialog: Boolean = false,
    
    // AI State
    val aiState: AISuggestionsState = AISuggestionsState(),
    
    // Error
    val errorMessage: String? = null
) {
    // Computed Properties
    val hasChanges: Boolean
        get() = note?.let { title != it.title || body != it.body } ?: false
    
    val currentMood: Mood
        get() = note?.mood ?: Mood.NEUTRAL
}
```

### StateFlow Usage

```kotlin
class ViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    
    fun updateSomething() {
        _uiState.update { currentState ->
            currentState.copy(something = newValue)
        }
    }
}

// In Composable
@Composable
fun Screen(viewModel: ViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Use uiState...
}
```

---

## Performance Optimierungen

### Lazy Loading

```kotlin
LazyColumn {
    items(
        items = notes,
        key = { it.id }  // Stable keys für bessere Performance
    ) { note ->
        NoteCard(note = note)
    }
}
```

### Remember & Derivation

```kotlin
// Expensive computation only when dependencies change
val filteredNotes = remember(notes, filter) {
    notes.filter { it.mood == filter }
}

// Derived state for UI
val isPast by remember {
    derivedStateOf {
        selectedDateTime.isBefore(LocalDateTime.now())
    }
}
```

### Debouncing

```kotlin
// Search debouncing
private var searchJob: Job? = null

fun onSearchQueryChange(query: String) {
    searchJob?.cancel()
    searchJob = viewModelScope.launch {
        delay(300L)
        performSearch(query)
    }
}
```

---

<p align="center">
  <strong>Team CodeQuadrat</strong> | Syntax GmbH | Januar 2026
</p>
