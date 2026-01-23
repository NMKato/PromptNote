<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" alt="PromptNote Logo" width="120" height="120">
</p>

<h1 align="center">PromptNote</h1>

<p align="center">
  <strong>AI-Powered Note Taking App with Privacy-First Design</strong>
</p>

<p align="center">
  <a href="#features">Features</a> •
  <a href="#screenshots">Screenshots</a> •
  <a href="#architecture">Architecture</a> •
  <a href="#installation">Installation</a> •
  <a href="#team">Team</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=flat-square&logo=android" alt="Platform">
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?style=flat-square&logo=kotlin" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-blue?style=flat-square&logo=jetpackcompose" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Min%20SDK-26-orange?style=flat-square" alt="Min SDK">
  <img src="https://img.shields.io/badge/Version-1.0.0-brightgreen?style=flat-square" alt="Version">
</p>

---

## 🎬 Präsentation: AI meets Privacy

<p align="center">
  <em>15 Slides - Der komplette Überblick über PromptNote</em>
</p>

<p align="center">
  <a href="docs/PromptNote_AI_meets_Privacy.pdf">
    <img src="https://img.shields.io/badge/📄_PDF_Download-Vollständige_Präsentation-blue?style=for-the-badge" alt="PDF Download">
  </a>
</p>

---

<p align="center">
  <img src="docs/images/1.png" alt="Slide 1 - Titelseite" width="100%">
</p>

<p align="center">
  <img src="docs/images/2.png" alt="Slide 2 - Das Versprechen" width="100%">
</p>

<p align="center">
  <img src="docs/images/3.png" alt="Slide 3 - Mood-Awareness" width="100%">
</p>

<p align="center">
  <img src="docs/images/4.png" alt="Slide 4 - Design System" width="100%">
</p>

<p align="center">
  <img src="docs/images/5.png" alt="Slide 5 - Suggestion Types" width="100%">
</p>

<p align="center">
  <img src="docs/images/6.png" alt="Slide 6 - Die Herausforderung" width="100%">
</p>

<p align="center">
  <img src="docs/images/7.png" alt="Slide 7 - PII-Schutzschild" width="100%">
</p>

<p align="center">
  <img src="docs/images/8.png" alt="Slide 8 - Secure Round-Trip" width="100%">
</p>

<p align="center">
  <img src="docs/images/9.png" alt="Slide 9 - Clean Architecture" width="100%">
</p>

<p align="center">
  <img src="docs/images/10.png" alt="Slide 10 - Daten-Persistenz" width="100%">
</p>

<p align="center">
  <img src="docs/images/11.png" alt="Slide 11 - Learning Loop" width="100%">
</p>

<p align="center">
  <img src="docs/images/12.png" alt="Slide 12 - Produktivitätssystem" width="100%">
</p>

<p align="center">
  <img src="docs/images/13.png" alt="Slide 13 - Lessons Learned" width="100%">
</p>

<p align="center">
  <img src="docs/images/14.png" alt="Slide 14 - Zusammenfassung" width="100%">
</p>

<p align="center">
  <img src="docs/images/15.png" alt="Slide 15 - Vielen Dank" width="100%">
</p>

---

## 📱 Über das Projekt

**PromptNote** ist eine moderne, AI-fähige Notiz-App für Android, entwickelt als Wochenprojekt bei der **Syntax GmbH**. Die App kombiniert schnelle Notizerfassung mit intelligenten AI-Vorschlägen und einem einzigartigen Mood-System.

### 🎯 Kernprinzipien

| Prinzip | Beschreibung |
|---------|--------------|
| **Local-First** | Alle Notizen funktionieren offline - keine Internetverbindung erforderlich |
| **Privacy-First** | AI-Anonymisierung schützt persönliche Daten vor dem Versand |
| **Fast Capture** | Von Idee zur gespeicherten Notiz in unter 3 Sekunden |
| **Mood-Aware** | Stimmung als Meta-Signal für bessere Organisation |
| **Incremental Thinking** | Append-Flow ermöglicht strukturiertes Denken |

---

## 🤖 AI-Integration: Privacy-First Architektur

### Der PII-Schutzschild

PromptNote verwendet einen **dreistufigen Schutzprozess**, um persönliche Daten zu schützen:

```
┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
│   DETECTION     │ ──▶  │   REPLACEMENT   │ ──▶  │   RESTORATION   │
│                 │      │                 │      │                 │
│ • ML Kit        │      │ • [PERSON_1]    │      │ • Platzhalter   │
│ • Regex         │      │ • [EMAIL_1]     │      │   zurück-       │
│ • Offline-      │      │ • [PHONE_1]     │      │   ersetzen      │
│   fähig         │      │ • [ADDRESS_1]   │      │                 │
└─────────────────┘      └─────────────────┘      └─────────────────┘
      LOKAL                   API REQUEST              LOKAL
```

### Was wird erkannt?

| PII-Typ | Beispiel | Platzhalter |
|---------|----------|-------------|
| Namen | "Max Müller" | `[PERSON_1]` |
| E-Mail | "max@firma.de" | `[EMAIL_1]` |
| Telefon | "+49 170 1234567" | `[PHONE_1]` |
| Adresse | "Hauptstr. 12, Berlin" | `[ADDRESS_1]` |
| IBAN | "DE89 3704..." | `[ID_1]` |
| Geld | "500 €" | `[MONEY_1]` |

### Der Learning Loop

Das System lernt aus dem User-Feedback:

| Aktion | Weight-Änderung | Beschreibung |
|--------|-----------------|--------------|
| ✅ **Accept** | +1.0 | Vorschlag war hilfreich |
| ❌ **Reject** | -1.0 | Vorschlag war nicht passend |
| 😐 **Ignore** | -0.2 | Keine Reaktion |

---

## ✨ Features

### Core Features

- 📝 **Notizen erstellen, bearbeiten, löschen** - mit intelligentem Auto-Save
- 🎭 **5 Mood-Kategorien** - Fokussiert, Kreativ, Gestresst, Entspannt, Neutral
- ⭐ **Favoriten & Tags** - Schnelles Organisieren und Wiederfinden
- ✅ **Completed Notes** - Notizen als erledigt markieren
- ⏰ **Reminder** - Push-Benachrichtigungen zur richtigen Zeit
- 🎤 **Speech Recognition** - Spracheingabe für schnelle Erfassung
- 🔍 **Suche & Filter** - Nach Mood, Tags, Datum filtern

### AI Features

- 🤖 **Smart Suggestions** - AI analysiert Notizen und gibt konkrete Vorschläge
- 🔒 **PII Detection** - Persönliche Daten werden automatisch anonymisiert
- 📊 **Learning Weights** - System lernt aus Accept/Reject-Entscheidungen
- 📋 **Prompt Templates** - Strukturierte Vorlagen für verschiedene Aufgaben

### 6 Suggestion-Typen

| Typ | Icon | Beschreibung |
|-----|------|--------------|
| **Quick Win** | ⚡ | Minimaler Aufwand, schneller Erfolg |
| **Split Task** | ✂️ | Große Aufgaben in Teilschritte zerlegen |
| **Plan Steps** | 📋 | Konkrete Handlungsanweisungen |
| **Creative Twist** | 💡 | Neue Perspektiven |
| **Template** | 📐 | Bewährte Muster anwenden |
| **Clarifying Question** | ❓ | Rückfragen bei Unklarheit |

### UI/UX

- 🎨 **Glass Design** - Modernes, transparentes Design
- 🌓 **Dark/Light Mode** - Automatisch oder manuell wählbar
- 📅 **Kalender-Dashboard** - Aktivitäts-Heatmap und Statistiken
- ✨ **Smooth Animations** - 60fps Transitions
- 📱 **Responsive Design** - Optimiert für alle Bildschirmgrößen

---

## 📸 Screenshots

<p align="center">
  <img src="docs/images/screenshot_home.png" width="180" alt="Home Screen">
  <img src="docs/images/screenshot_calendar.png" width="180" alt="Calendar Dashboard">
  <img src="docs/images/screenshot_detail.png" width="180" alt="Note Detail">
  <img src="docs/images/screenshot_ai.png" width="180" alt="AI Suggestions">
  <img src="docs/images/screenshot_settings.png" width="180" alt="Settings">
</p>

| Screen | Beschreibung |
|--------|--------------|
| **Home** | Mood-Widget mit Quick Stats und letzten Notizen |
| **Kalender** | Monatsansicht mit GitHub-Style Aktivitäts-Heatmap |
| **Detail** | Inline-Bearbeitung mit PromptNote Logo und Tags |
| **AI Section** | Smart Suggestions mit Warum, Nächster Schritt und LLM Prompt |
| **Einstellungen** | Theme-Auswahl, Auto-Save und App-Info |

---

## 🏗️ Architecture

### Tech Stack

| Kategorie | Technologie |
|-----------|-------------|
| **Sprache** | Kotlin 1.9+ |
| **UI Framework** | Jetpack Compose (Material 3) |
| **Architecture** | MVVM + Clean Architecture |
| **Dependency Injection** | Manual (Factory Pattern) |
| **Local Database** | Room |
| **Preferences** | DataStore |
| **Async** | Kotlin Coroutines + Flow |
| **AI Integration** | OpenAI API (GPT-4) |
| **PII Detection** | Google ML Kit (Entity Extraction) |

### Projektstruktur

```
de.codequadrat.promptnote/
├── 📁 data/
│   ├── local/
│   │   ├── database/          # Room Database, DAOs, Entities
│   │   └── datastore/         # User Preferences
│   ├── remote/
│   │   └── api/               # OpenAI Client, PromptBuilder
│   └── repository/            # Repository Implementations
├── 📁 domain/
│   ├── model/                 # Domain Models (Note, Mood, Suggestion)
│   └── usecase/               # Business Logic (AI UseCases)
│       ├── AnonymizeNoteUseCase.kt
│       ├── GenerateSuggestionsUseCase.kt
│       └── UpdateLearningWeightsUseCase.kt
├── 📁 ui/
│   ├── components/            # Reusable UI Components (25+)
│   ├── navigation/            # Navigation Graph
│   ├── screens/               # Feature Screens
│   │   ├── home/              # Home mit Mood Widget
│   │   ├── notedetail/        # Note Editor mit AI
│   │   ├── calendar/          # Kalender Dashboard
│   │   ├── completed/         # Erledigte Notizen
│   │   ├── settings/          # Einstellungen
│   │   └── ...
│   └── theme/                 # Glass Design Theme
└── 📁 utils/
    └── PIIDetector.kt         # ML Kit + Regex PII Detection
```

### UML: Sequence Diagram (AI Suggestions Flow)

```mermaid
sequenceDiagram
    participant User
    participant UI as NoteDetailScreen
    participant VM as ViewModel
    participant Anon as AnonymizeUseCase
    participant Gen as GenerateSuggestionsUseCase
    participant API as OpenAI API
    participant DB as Room Database

    User->>UI: Tap "PromptNote" Button
    UI->>VM: requestAISuggestions()
    VM->>Anon: execute(note)
    Anon->>Anon: Detect PII
    Anon->>Anon: Replace with Placeholders
    Anon-->>VM: AnonymizedDigest
    VM->>UI: Show Preview Dialog
    
    User->>UI: Confirm
    UI->>VM: confirmAndGenerateSuggestions()
    VM->>Gen: execute(note, mood)
    Gen->>API: POST /chat/completions
    API-->>Gen: Suggestions (JSON)
    Gen->>Gen: Restore PII
    Gen->>DB: Save Suggestions
    Gen-->>VM: Success
    VM->>UI: Update Suggestions List
    
    User->>UI: Accept/Reject Suggestion
    UI->>VM: acceptSuggestion() / rejectSuggestion()
    VM->>DB: Update Learning Weights
```

### UML: Class Diagram (Core Models)

```mermaid
classDiagram
    class Note {
        +Long id
        +String? title
        +String body
        +Mood mood
        +Boolean isFavorite
        +Boolean isCompleted
        +LocalDateTime? reminderAt
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
        +List~Tag~ tags
    }
    
    class Mood {
        <<enumeration>>
        FOCUSED
        CREATIVE
        STRESSED
        RELAXED
        NEUTRAL
        +String displayName
        +Color color
        +Int iconResId
    }
    
    class Suggestion {
        +Long id
        +Long noteId
        +SuggestionType type
        +String title
        +String description
        +String promptText
        +SuggestionEffort effort
        +SuggestionStatus status
        +accept()
        +reject()
    }
    
    class Tag {
        +Long id
        +String name
        +LocalDateTime createdAt
    }
    
    Note --> Mood
    Note --> Tag : has many
    Suggestion --> Note : belongs to
```

### UML: Entity Relationship Diagram

```mermaid
erDiagram
    NOTE ||--o{ NOTE_TAG_CROSS_REF : has
    TAG ||--o{ NOTE_TAG_CROSS_REF : has
    NOTE ||--o{ SUGGESTION : has
    SUGGESTION ||--o{ PII_MAP : has
    
    NOTE {
        Long id PK
        String title
        String body
        String mood
        Boolean isFavorite
        Boolean isCompleted
        DateTime completedAt
        DateTime reminderAt
        DateTime createdAt
        DateTime updatedAt
    }
    
    TAG {
        Long id PK
        String name UK
        DateTime createdAt
    }
    
    NOTE_TAG_CROSS_REF {
        Long noteId PK_FK
        Long tagId PK_FK
    }
    
    SUGGESTION {
        Long id PK
        Long noteId FK
        String type
        String title
        String description
        String promptText
        String effort
        String status
        String rejectReason
        DateTime createdAt
    }
    
    PII_MAP {
        Long id PK
        Long suggestionId FK
        String placeholder
        String originalValue
        String piiType
    }
    
    LEARNING_WEIGHTS {
        Long id PK
        String mood
        String type
        Float weight
        Int acceptCount
        Int rejectCount
        DateTime updatedAt
    }
```

---

## 🚀 Installation

### Voraussetzungen

- Android Studio Hedgehog (2023.1.1) oder neuer
- JDK 17+
- Android SDK 34
- Min SDK: 26 (Android 8.0)

### Setup

1. **Repository klonen**
   ```bash
   git clone https://github.com/CodeQuadrat/PromptNote.git
   cd PromptNote
   ```

2. **API Key konfigurieren**
   ```bash
   cp local.properties.template local.properties
   ```
   Füge deinen OpenAI API Key in `local.properties` ein:
   ```properties
   OPENAI_API_KEY=sk-your-api-key-here
   ```

3. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   ```
   Oder öffne das Projekt in Android Studio und klicke auf "Run".

### Projekt-Konfiguration

| Property | Wert |
|----------|------|
| `applicationId` | `de.codequadrat.promptnote` |
| `minSdk` | 26 |
| `targetSdk` | 34 |
| `compileSdk` | 34 |
| `versionCode` | 1 |
| `versionName` | 1.0.0 |

---

## 🎨 Design System

### Glass Design

Die App verwendet ein durchgängiges "Glass Design" mit semi-transparenten Oberflächen:

| Element | Light Mode | Dark Mode |
|---------|------------|-----------|
| Background | `#F0F4FF` | `#0A0E1A` |
| Card | `#FFFFFF` | `#1A1F2C` |
| Primary | `#4A90D9` | `#4A90D9` |
| Border | `rgba(0,0,0,0.1)` | `rgba(255,255,255,0.1)` |

### Mood Colors

| Mood | Icon | Farbe | Beschreibung |
|------|------|-------|--------------|
| 🎯 **Fokussiert** | 🎯 | `#10B981` | Konzentriert und zielorientiert |
| 💡 **Kreativ** | 💡 | `#FF9500` | Inspiriert und ideenreich |
| 😰 **Gestresst** | 😰 | `#FF6B6B` | Unter Druck, viel zu tun |
| 😌 **Entspannt** | 😌 | `#B794F6` | Ruhig und gelassen |
| 😐 **Neutral** | 😐 | `#64D2FF` | Ausgeglichen |

---

## 👥 Team

<table>
  <tr>
    <td align="center">
      <h3>🏢 Team CodeQuadrat</h3>
      <p><strong>Syntax GmbH</strong></p>
      <p>Wochenprojekt Januar 2026</p>
    </td>
  </tr>
</table>

### Entwickler

| Name | Rolle | Beitrag |
|------|-------|---------|
| **Nikolas Kato** | Lead Developer | Architecture, AI Integration, UI/UX |
| **Team CodeQuadrat** | Development Team | Features, Testing, Documentation |

### Projekt-Info

| Info | Details |
|------|---------|
| **Unternehmen** | Syntax GmbH |
| **Projekttyp** | Wochenprojekt (1 Woche) |
| **Zeitraum** | 19.01.2026 - 23.01.2026 |
| **Standort** | Deutschland |

---

## 📚 Dokumentation

- [🎬 Präsentation (PDF)](docs/PromptNote_AI_meets_Privacy.pdf) - 15 Slides mit AI-Architektur
- [📖 Architecture Documentation](docs/ARCHITECTURE.md) - Detaillierte technische Dokumentation
- [📝 Changelog](CHANGELOG.md) - Versionshistorie
- [🤝 Contributing Guide](CONTRIBUTING.md) - Wie du beitragen kannst
- [📋 Presentation Notes](PRESENTATION.md) - Ausführliche Präsentations-Notizen

---

## 📄 Lizenz

Dieses Projekt ist proprietär und gehört der **Syntax GmbH** und dem **Team CodeQuadrat**.

```
Copyright © 2026 Syntax GmbH / Team CodeQuadrat
Alle Rechte vorbehalten.
```

---

## 🙏 Danksagung

- **Syntax GmbH** - Für die Möglichkeit, dieses Projekt umzusetzen
- **Jetpack Compose Team** - Für das großartige UI Framework
- **OpenAI** - Für die API zur AI-Integration
- **Google ML Kit** - Für die offline-fähige PII-Erkennung
- **Material Design** - Für die Design Guidelines

---

<p align="center">
  <strong>Made with ❤️ by Team CodeQuadrat</strong>
</p>

<p align="center">
  <sub>Syntax GmbH · Deutschland · Januar 2026</sub>
</p>
