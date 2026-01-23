# Contributing Guide

Danke für dein Interesse an PromptNote! Hier erfährst du, wie du zum Projekt beitragen kannst.

---

## 📋 Code-Stil

### Allgemeine Regeln

1. **Sprache**: Kotlin für Code, Deutsch für UI-Texte und Kommentare
2. **Umlaute**: Immer deutsche Umlaute verwenden (ä, ö, ü), keine Umschreibungen
3. **Formatierung**: Android Studio Standard-Formatierung (Ctrl+Alt+L)

### Kotlin Style Guide

```kotlin
// ✅ Gut
class NoteDetailViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {
    
    // MARK: - Properties
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    
    // MARK: - Public Functions
    fun updateTitle(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
    }
}

// ❌ Schlecht
class noteDetailViewModel(private val noteRepository: NoteRepository): ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    fun updateTitle(newTitle: String) { _uiState.update { it.copy(title = newTitle) } }
}
```

### Compose Style Guide

```kotlin
// ✅ Gut - Klare Struktur mit MARK Kommentaren
@Composable
fun NoteCard(
    note: Note,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    // MARK: - State
    val glassTheme = MaterialTheme.glassColors
    
    // MARK: - UI
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onNoteClick(note.id) }
    ) {
        // Content...
    }
}
```

### Datei-Header

Jede neue Datei sollte diesen Header haben:

```kotlin
/**
 * DateiName.kt
 * PromptNote
 *
 * Created by [Dein Name] on [Datum]
 *
 * Beschreibung: Kurze Beschreibung was diese Datei macht.
 */
```

---

## 🏗️ Architektur

### Layer-Struktur

```
├── data/           # Datenzugriff (Room, DataStore, API)
├── domain/         # Business Logic (Models, UseCases)
└── ui/             # Presentation (Screens, ViewModels, Components)
```

### Neue Feature hinzufügen

1. **Domain Model** erstellen in `domain/model/`
2. **Repository Interface** definieren in `domain/repository/`
3. **Repository Implementation** in `data/repository/`
4. **ViewModel** erstellen in `ui/screens/[feature]/`
5. **Screen Composable** erstellen in `ui/screens/[feature]/`
6. **Navigation** in `ui/navigation/` erweitern

---

## 🔀 Git Workflow

### Branch-Naming

```
feature/[ticket-id]-kurze-beschreibung
bugfix/[ticket-id]-kurze-beschreibung
hotfix/[ticket-id]-kurze-beschreibung

# Beispiele:
feature/T-025-export-pdf
bugfix/T-030-reminder-crash
```

### Commit Messages

```
[Typ] Kurze Beschreibung

Längere Beschreibung falls nötig.

# Typen:
# feat:     Neues Feature
# fix:      Bugfix
# docs:     Dokumentation
# style:    Formatierung (kein Code-Change)
# refactor: Code-Refactoring
# test:     Tests
# chore:    Build, Dependencies, etc.

# Beispiele:
feat: Add PDF export for notes
fix: Reminder notification not showing on Android 14
docs: Update README with new screenshots
```

### Pull Request

1. Branch von `main` erstellen
2. Changes committen
3. PR erstellen mit:
   - Beschreibung der Änderungen
   - Screenshots (bei UI-Changes)
   - Linked Ticket/Issue
4. Code Review abwarten
5. Nach Approval: Squash & Merge

---

## 🧪 Testing

### Unit Tests

```kotlin
@Test
fun `note with empty body should not be saved`() {
    // Given
    val note = Note(title = "", body = "")
    
    // When
    val result = viewModel.saveNote(note)
    
    // Then
    assertFalse(result)
}
```

### UI Tests

```kotlin
@Test
fun homeScreen_displaysRecentNotes() {
    composeTestRule.setContent {
        HomeScreen(viewModel = mockViewModel)
    }
    
    composeTestRule
        .onNodeWithText("Letzte Notizen")
        .assertIsDisplayed()
}
```

---

## 📝 Dokumentation

### Code-Kommentare

```kotlin
/**
 * Generiert AI-Vorschläge für eine Notiz.
 *
 * Der Prozess:
 * 1. PII Detection und Anonymisierung
 * 2. Prompt-Erstellung basierend auf Mood
 * 3. API-Aufruf an OpenAI
 * 4. Parsing und PII-Wiederherstellung
 *
 * @param note Die zu analysierende Notiz
 * @param mood Aktueller Mood für Kontext
 * @return Result mit Suggestions oder Error
 */
suspend fun generateSuggestions(note: Note, mood: Mood): Result
```

### README Updates

Bei neuen Features:
1. Feature in README.md unter "Features" hinzufügen
2. Screenshot erstellen und in `docs/images/` ablegen
3. CHANGELOG.md aktualisieren

---

## 🐛 Bug Reports

### Issue Template

```markdown
## Beschreibung
Kurze Beschreibung des Bugs.

## Schritte zur Reproduktion
1. Gehe zu '...'
2. Klicke auf '...'
3. Scrolle zu '...'
4. Fehler erscheint

## Erwartetes Verhalten
Was sollte passieren?

## Tatsächliches Verhalten
Was passiert stattdessen?

## Screenshots
Falls relevant, Screenshots hinzufügen.

## Gerät
- Gerät: [z.B. Pixel 7]
- Android Version: [z.B. 14]
- App Version: [z.B. 1.0.0]
```

---

## 📞 Kontakt

Bei Fragen wende dich an das Team CodeQuadrat.

---

**Happy Coding! 🚀**
