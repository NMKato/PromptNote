# PromptNote - Präsentation
## AI-fähige Notiz-App mit Privacy-First Architektur

**Team:** CodeQuadrat  
**Entwickler:** Nikolas Kato  
**Unternehmen:** Syntax GmbH  
**Zeitraum:** 19.01.2026 - 23.01.2026  
**Plattform:** Android (Kotlin, Jetpack Compose)

---

## Inhaltsverzeichnis

1. [Projektübersicht](#1-projektübersicht)
2. [Kernfunktionen](#2-kernfunktionen)
3. [Technologie-Stack](#3-technologie-stack)
4. [Architektur](#4-architektur)
5. [AI/LLM Integration (Hauptteil)](#5-aillm-integration-hauptteil)
6. [UI/UX Design](#6-uiux-design)
7. [Screens & Features](#7-screens--features)
8. [Lessons Learned](#8-lessons-learned)
9. [Demo-Ablauf](#9-demo-ablauf)

---

## 1. Projektübersicht

### Was ist PromptNote?

PromptNote ist eine **AI-fähige Notiz-App**, die:
- Gedanken schnell erfasst (Fast Capture < 3 Sekunden)
- Notizen nach Stimmung (Mood) organisiert
- **Intelligente AI-Vorschläge** generiert
- **Privacy-First**: PII-Anonymisierung vor jedem API-Call

### Kernprinzipien

| Prinzip | Beschreibung |
|---------|--------------|
| **Local-First** | App funktioniert komplett offline |
| **Privacy-First** | Persönliche Daten werden NIEMALS an APIs gesendet |
| **Fast Capture** | Idee → Notiz in unter 3 Sekunden |
| **Mood-Aware** | Stimmung beeinflusst AI-Vorschläge |
| **Adaptive Learning** | System lernt aus User-Feedback |

### Projektstatus

- **21 Tickets** in 5 Tagen abgeschlossen
- **100% Feature-Complete** für MVP
- **25+ UI-Komponenten** entwickelt
- **Vollständige Dokumentation** (README, CHANGELOG, ARCHITECTURE)

---

## 2. Kernfunktionen

### Basis-Features

| Feature | Beschreibung |
|---------|--------------|
| **Notizen CRUD** | Erstellen, Bearbeiten, Löschen mit Auto-Save |
| **Mood System** | 5 Stimmungen: Fokussiert, Kreativ, Gestresst, Entspannt, Neutral |
| **Tags** | Flexible Kategorisierung |
| **Favoriten** | Wichtige Notizen markieren |
| **Reminder** | Push-Notifications mit Date/Time Picker |
| **Spracheingabe** | Speech-to-Text Integration |
| **Kalender-Dashboard** | Heatmap, Statistiken, Tagesübersicht |

### AI-Features (Kernstück)

| Feature | Beschreibung |
|---------|--------------|
| **Smart Suggestions** | AI analysiert Notizen und generiert Vorschläge |
| **PII Detection** | Automatische Erkennung persönlicher Daten |
| **PII Anonymization** | Ersetzung durch Platzhalter vor API-Call |
| **Learning Loop** | System lernt aus Accept/Reject Feedback |
| **Mood-Policy** | Vorschläge passen sich der Stimmung an |
| **Prompt Generation** | Generierte Prompts für Weiterarbeit mit AI |

---

## 3. Technologie-Stack

### Haupt-Technologien

| Kategorie | Technologie | Version |
|-----------|-------------|---------|
| **Sprache** | Kotlin | 1.9+ |
| **UI Framework** | Jetpack Compose | Material 3 |
| **Architektur** | MVVM + Clean Architecture | - |
| **Datenbank** | Room | 2.6+ |
| **Preferences** | DataStore | 1.0+ |
| **Async** | Coroutines + Flow | 1.7+ |
| **AI Backend** | OpenAI API | GPT-4 |
| **PII Detection** | Google ML Kit | Entity Extraction |

### Projekt-Struktur

```
de/codequadrat/promptnote/
├── data/
│   ├── local/database/     → Room DB (7 Entities, 6 DAOs)
│   ├── local/datastore/    → User Preferences
│   ├── remote/api/         → OpenAI Client + Prompt Builder
│   └── repository/         → Repository Pattern
├── domain/
│   ├── model/              → Domain Models (Note, Suggestion, Mood)
│   └── usecase/            → Business Logic (3 Use Cases)
├── ui/
│   ├── components/         → 25+ Wiederverwendbare Komponenten
│   ├── navigation/         → NavGraph + Screen Routes
│   ├── screens/            → 9 Screens
│   └── theme/              → Glass Design System
└── utils/                  → PIIDetector, Extensions
```

---

## 4. Architektur

### MVVM + Clean Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        UI LAYER                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │   Screens   │  │  Components │  │     ViewModels      │  │
│  │  (Compose)  │  │   (Glass)   │  │  (StateFlow/Flow)   │  │
│  └──────┬──────┘  └──────┬──────┘  └──────────┬──────────┘  │
└─────────┼────────────────┼─────────────────────┼────────────┘
          │                │                     │
          ▼                ▼                     ▼
┌─────────────────────────────────────────────────────────────┐
│                      DOMAIN LAYER                            │
│  ┌─────────────────────────────────────────────────────┐    │
│  │                    Use Cases                         │    │
│  │  • AnonymizeNoteUseCase                             │    │
│  │  • GenerateSuggestionsUseCase                       │    │
│  │  • UpdateLearningWeightsUseCase                     │    │
│  └──────────────────────┬──────────────────────────────┘    │
│  ┌──────────────────────┴──────────────────────────────┐    │
│  │              Domain Models                           │    │
│  │  Note, Suggestion, Mood, AnonymizedDigest           │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
          │                                     │
          ▼                                     ▼
┌─────────────────────────────────────────────────────────────┐
│                       DATA LAYER                             │
│  ┌─────────────────┐  ┌─────────────┐  ┌─────────────────┐  │
│  │   Room DB       │  │  DataStore  │  │  OpenAI API     │  │
│  │  (7 Entities)   │  │ (Settings)  │  │  (Repository)   │  │
│  └─────────────────┘  └─────────────┘  └─────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### Datenbank-Schema (Room)

```
┌──────────────────┐     ┌───────────────────┐
│      notes       │     │   suggestions     │
├──────────────────┤     ├───────────────────┤
│ id (PK)          │◄────│ note_id (FK)      │
│ title            │     │ type              │
│ body             │     │ title             │
│ mood             │     │ suggestion        │
│ is_favorite      │     │ prompt_text       │
│ is_completed     │     │ status            │
│ reminder_at      │     │ created_at        │
│ created_at       │     └───────────────────┘
│ updated_at       │
└──────────────────┘
         │
         │ M:N
         ▼
┌──────────────────┐     ┌───────────────────┐
│   note_tags      │     │   pii_mappings    │
├──────────────────┤     ├───────────────────┤
│ note_id (FK)     │     │ note_id (FK)      │
│ tag_id (FK)      │     │ placeholder       │
└──────────────────┘     │ original_value    │
         │               │ type              │
         ▼               └───────────────────┘
┌──────────────────┐
│      tags        │     ┌───────────────────┐
├──────────────────┤     │ learning_weights  │
│ id (PK)          │     ├───────────────────┤
│ name             │     │ mood              │
│ color            │     │ type              │
└──────────────────┘     │ weight            │
                         │ accept_count      │
                         │ reject_count      │
                         └───────────────────┘
```

---

## 5. AI/LLM Integration (Hauptteil)

### Übersicht: Der AI-Flow

Dies ist das **Herzstück** der App. Der gesamte Flow wurde mit **Privacy-First** Prinzip entwickelt.

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         AI SUGGESTION FLOW                               │
│                                                                          │
│  ┌──────────┐    ┌──────────────┐    ┌──────────────┐    ┌───────────┐ │
│  │   User   │───▶│  Note Input  │───▶│ PII Detector │───▶│ Anonymize │ │
│  │  Input   │    │  (Title +    │    │ (ML Kit +    │    │  Digest   │ │
│  │          │    │   Body)      │    │  Regex)      │    │           │ │
│  └──────────┘    └──────────────┘    └──────────────┘    └─────┬─────┘ │
│                                                                 │       │
│                                                                 ▼       │
│  ┌──────────┐    ┌──────────────┐    ┌──────────────┐    ┌───────────┐ │
│  │ Learning │◀───│   Update     │◀───│   Display    │◀───│  OpenAI   │ │
│  │  Weights │    │   Status     │    │ Suggestions  │    │    API    │ │
│  │          │    │              │    │              │    │           │ │
│  └──────────┘    └──────────────┘    └──────────────┘    └───────────┘ │
│       │                                      │                          │
│       │              ┌───────────────────────┘                          │
│       │              │                                                  │
│       ▼              ▼                                                  │
│  ┌─────────────────────────────────┐                                   │
│  │     User Feedback               │                                   │
│  │  • Accept  (+1.0 weight)        │                                   │
│  │  • Reject  (-1.0 weight)        │                                   │
│  │  • Ignore  (-0.2 weight)        │                                   │
│  └─────────────────────────────────┘                                   │
└─────────────────────────────────────────────────────────────────────────┘
```

---

### 5.1 PII Detection (Privacy-First)

#### Was ist PII?

**PII = Personally Identifiable Information** (Persönlich identifizierbare Informationen)

| PII-Typ | Beispiel | Platzhalter |
|---------|----------|-------------|
| Person | "Max Mustermann" | `[PERSON_1]` |
| Adresse | "Musterstraße 12, 12345 Berlin" | `[ADDRESS_1]` |
| E-Mail | "max@example.com" | `[EMAIL_1]` |
| Telefon | "+49 123 456789" | `[PHONE_1]` |
| IBAN | "DE89 3704 0044 0532 0130 00" | `[ID_1]` |
| Geldbeträge | "500 €" | `[MONEY_1]` |

#### Technische Umsetzung

```kotlin
// PIIDetector.kt - Singleton mit ML Kit + Regex Fallback

class PIIDetector private constructor(private val context: Context) {
    
    // ML Kit Entity Extractor für Deutsch
    private var extractor: EntityExtractor? = null
    
    suspend fun detectAndAnonymize(noteId: Long, text: String): PIIDetectionResult {
        // 1. ML Kit Entity Extraction (offline-fähig)
        val annotations = extractor?.annotate(text)
        
        // 2. Verarbeite erkannte Entities
        for (annotation in annotations) {
            val piiType = mapEntityToPIIType(annotation.entity)
            val placeholder = generatePlaceholder(piiType)  // [PERSON_1]
            anonymizedText = text.replace(originalValue, placeholder)
            
            // Speichere Mapping LOKAL (nie an API!)
            mappings.add(PIIMapping(noteId, placeholder, originalValue, piiType))
        }
        
        // 3. Regex-Fallback für E-Mails, Telefon, IBAN
        anonymizedText = detectWithRegex(anonymizedText)
        
        return PIIDetectionResult(anonymizedText, mappings, count)
    }
}
```

#### Beispiel: Anonymisierung

**Vorher (User-Input):**
```
Treffen mit Max Müller am Freitag.
Kontakt: max.mueller@firma.de, +49 170 1234567
Adresse: Hauptstraße 42, 80331 München
Budget: 5.000 €
```

**Nachher (an OpenAI gesendet):**
```
Treffen mit [PERSON_1] am Freitag.
Kontakt: [EMAIL_1], [PHONE_1]
Adresse: [ADDRESS_1]
Budget: [MONEY_1]
```

**Lokal gespeichert (PIIMap):**
| Platzhalter | Original | Typ |
|-------------|----------|-----|
| `[PERSON_1]` | Max Müller | PERSON |
| `[EMAIL_1]` | max.mueller@firma.de | EMAIL |
| `[PHONE_1]` | +49 170 1234567 | PHONE |
| `[ADDRESS_1]` | Hauptstraße 42, 80331 München | ADDRESS |
| `[MONEY_1]` | 5.000 € | MONEY |

---

### 5.2 Anonymized Digest

Der **AnonymizedDigest** ist das strukturierte Datenformat, das an die OpenAI API gesendet wird.

```kotlin
// AnonymizedDigest.kt

data class AnonymizedDigest(
    val noteId: Long,
    val anonymizedTitle: String?,      // Titel mit Platzhaltern
    val anonymizedBody: String,        // Body mit Platzhaltern
    val keyPoints: List<String>,       // Extrahierte Kernpunkte (max 5)
    val checklistItems: List<String>,  // Offene Checklist-Items
    val tags: List<String>,            // Tag-Namen
    val mood: Mood,                    // Stimmung der Notiz
    val hasDeadline: Boolean,          // Ob Deadline existiert
    val wordCount: Int,                // Statistik
    val bulletCount: Int               // Statistik
) {
    // Konvertierung zu JSON für API
    fun toApiJson(): String {
        return """
        {
            "title": "$anonymizedTitle",
            "content": "$anonymizedBody",
            "key_points": $keyPoints,
            "mood": "${mood.name.lowercase()}",
            "has_deadline": $hasDeadline
        }
        """
    }
}
```

---

### 5.3 Mood-Policy System

Das **Mood-Policy System** passt AI-Vorschläge an die aktuelle Stimmung des Users an.

#### Mood-Typen

| Mood | Icon | Beschreibung | Bevorzugte Vorschläge |
|------|------|--------------|----------------------|
| **Fokussiert** | 🎯 | Konzentriert, produktiv | Plan Steps, Split Task |
| **Kreativ** | 💡 | Inspiriert, offen | Creative Twist, Template |
| **Gestresst** | 😰 | Überlastet, unter Druck | Quick Win, Creative Twist |
| **Entspannt** | 😌 | Ruhig, ausgeglichen | Alle Typen |
| **Neutral** | 😐 | Standard-Modus | Split Task, Plan Steps |

#### Stress-Budget Berechnung

```kotlin
// MoodPolicy.kt

data class MoodPolicy(
    val noteMood: Mood,      // Mood der Notiz
    val currentMood: Mood,   // Aktueller User-Mood
    val stressBudget: Int    // 0-100
) {
    companion object {
        fun calculateStressBudget(currentMood: Mood, openTaskCount: Int): Int {
            // Basis-Budget je nach Mood
            val baseBudget = when (currentMood) {
                Mood.STRESSED -> 20   // Wenig Kapazität
                Mood.FOCUSED -> 80    // Viel Kapazität
                Mood.CREATIVE -> 60   // Mittlere Kapazität
                Mood.NEUTRAL -> 50    // Standard
            }
            
            // Reduziere um 2 pro offenem Task (max -40)
            val taskPenalty = (openTaskCount * 2).coerceAtMost(40)
            
            return (baseBudget - taskPenalty).coerceIn(0, 100)
        }
    }
}
```

#### Effort-Filter basierend auf Stress-Budget

| Stress-Budget | Erlaubte Efforts |
|---------------|------------------|
| 0-33 (niedrig) | Nur **Small** (< 15 Min) |
| 34-66 (mittel) | **Small** + **Medium** (< 1 Std) |
| 67-100 (hoch) | **Small** + **Medium** + **Large** (< 4 Std) |

---

### 5.4 Suggestion Types

Es gibt **6 kontrollierte Suggestion-Typen** (kein freier Text):

| Typ | API-Wert | Icon | Beschreibung |
|-----|----------|------|--------------|
| **Quick Win** | `low_effort_win` | ⚡ | Schneller Erfolg mit minimalem Aufwand |
| **Aufteilen** | `split_task` | ✂️ | Große Aufgabe in kleinere Teile |
| **Planen** | `plan_steps` | 📋 | Konkrete nächste Schritte |
| **Kreativ** | `creative_twist` | 💡 | Neue Perspektive oder Alternative |
| **Vorlage** | `template_apply` | 📐 | Bewährtes Muster anwenden |
| **Rückfrage** | `ask_clarifying_question` | ❓ | Klärende Frage bei unklarem Kontext |

#### Mood-Type Kompatibilität

```kotlin
// SuggestionType.kt

enum class SuggestionType {
    LOW_EFFORT_WIN,
    SPLIT_TASK,
    PLAN_STEPS,
    CREATIVE_TWIST,
    TEMPLATE_APPLY,
    ASK_CLARIFYING_QUESTION;
    
    fun isPreferredForMood(mood: Mood): Boolean {
        return when (mood) {
            Mood.STRESSED -> this in listOf(LOW_EFFORT_WIN, CREATIVE_TWIST)
            Mood.FOCUSED -> this in listOf(PLAN_STEPS, SPLIT_TASK)
            Mood.CREATIVE -> this in listOf(CREATIVE_TWIST, TEMPLATE_APPLY)
            Mood.NEUTRAL -> this in listOf(SPLIT_TASK, PLAN_STEPS, LOW_EFFORT_WIN)
        }
    }
    
    fun shouldAvoidForMood(mood: Mood): Boolean {
        return when (mood) {
            Mood.STRESSED -> this in listOf(PLAN_STEPS, SPLIT_TASK)  // Zu aufwändig
            Mood.FOCUSED -> this == ASK_CLARIFYING_QUESTION           // Stört Flow
            Mood.CREATIVE -> this == PLAN_STEPS                        // Zu strukturiert
            Mood.NEUTRAL -> false
        }
    }
}
```

---

### 5.5 OpenAI API Integration

#### Request-Aufbau

```kotlin
// PromptBuilder.kt (vereinfacht)

object PromptBuilder {
    
    fun buildRequest(
        digest: AnonymizedDigest,
        moodPolicy: MoodPolicy,
        preferredTypes: List<SuggestionType>,
        avoidTypes: List<SuggestionType>
    ): ChatCompletionRequest {
        
        val systemPrompt = """
        Du bist ein Produktivitäts-Assistent für PromptNote.
        
        REGELN:
        1. Generiere 1-3 Vorschläge
        2. Nur diese Typen: ${SuggestionType.entries.map { it.apiValue }}
        3. Mood-Policy: ${moodPolicy.summary}
        4. Bevorzugte Typen: ${preferredTypes.map { it.apiValue }}
        5. Vermeide Typen: ${avoidTypes.map { it.apiValue }}
        6. Max Effort: ${moodPolicy.allowedEfforts.maxByOrNull { it.maxMinutes }?.apiValue}
        
        WICHTIG: Der Text enthält Platzhalter wie [PERSON_1].
        Diese sind anonymisierte persönliche Daten.
        Behalte sie in deinen Vorschlägen bei!
        
        Antworte NUR mit JSON im Format:
        {
            "suggestions": [
                {
                    "type": "low_effort_win",
                    "title": "Kurztitel (max 6 Worte)",
                    "suggestion": "Hauptvorschlag (1 Satz)",
                    "why": "Begründung (1 Satz)",
                    "effort": "S",
                    "next_step": "Konkreter nächster Schritt",
                    "prompt_text": "LLM-ready Prompt (max 1200 Zeichen)"
                }
            ]
        }
        """
        
        val userPrompt = digest.toApiJson()
        
        return ChatCompletionRequest(
            model = "gpt-4",
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = userPrompt)
            ),
            temperature = 0.7,
            maxTokens = 1500
        )
    }
}
```

#### Response-Verarbeitung

```kotlin
// OpenAIRepository.kt

suspend fun generateSuggestions(
    noteId: Long,
    digest: AnonymizedDigest,
    moodPolicy: MoodPolicy
): OpenAIResult<List<Suggestion>> {
    
    // 1. Erstelle Request
    val request = PromptBuilder.buildRequest(digest, moodPolicy, preferredTypes, avoidTypes)
    
    // 2. API Call
    val response = OpenAIClient.service.createChatCompletion(request)
    
    // 3. Parse JSON Response
    val suggestionResponse = gson.fromJson(response.body().content, SuggestionResponse::class.java)
    
    // 4. Konvertiere zu Domain Models
    val suggestions = suggestionResponse.suggestions.map { data ->
        Suggestion(
            noteId = noteId,
            type = SuggestionType.fromApiValue(data.type),
            title = data.title,
            suggestion = data.suggestion,
            why = data.why,
            effort = SuggestionEffort.fromApiValue(data.effort),
            nextStep = data.nextStep,
            promptText = data.promptText.take(1200),  // Max 1200 Zeichen
            promptVersion = "pn_prompt_v2.1",
            status = SuggestionStatus.NEW,
            moodPolicyUsed = moodPolicy
        )
    }
    
    // 5. Speichere in DB
    suggestionDao.insertAll(suggestions)
    
    return OpenAIResult.Success(suggestions)
}
```

---

### 5.6 Learning Loop

Das **Learning Loop System** lernt aus dem User-Feedback und passt zukünftige Vorschläge an.

#### Feedback-Aktionen

| Aktion | Weight-Änderung | Beschreibung |
|--------|-----------------|--------------|
| **Accept** | +1.0 | User nimmt Vorschlag an |
| **Reject** | -1.0 | User lehnt ab (mit optionalem Grund) |
| **Ignore** | -0.2 | User reagiert nicht |

#### Reject-Gründe

| Code | Beschreibung |
|------|--------------|
| `not_relevant` | Passt nicht zum Thema |
| `too_complex` | Zu aufwändig |
| `already_done` | Bereits erledigt |
| `not_helpful` | Nicht hilfreich |
| `other` | Sonstiges |

#### Technische Umsetzung

```kotlin
// UpdateLearningWeightsUseCase.kt

class UpdateLearningWeightsUseCase(
    private val suggestionDao: SuggestionDao,
    private val learningWeightsDao: LearningWeightsDao
) {
    
    // Accept: +1.0 Weight
    suspend fun acceptSuggestion(suggestionId: Long) {
        val entity = suggestionDao.getById(suggestionId)
        
        // Update Status
        suggestionDao.updateStatus(suggestionId, SuggestionStatus.ACCEPTED)
        
        // Update Learning Weight
        learningWeightsDao.incrementForAccept(
            mood = entity.noteMood,
            type = entity.type
        )
    }
    
    // Reject: -1.0 Weight
    suspend fun rejectSuggestion(suggestionId: Long, reasonCode: RejectReasonCode?) {
        suggestionDao.updateStatusWithReason(suggestionId, REJECTED, reasonCode)
        learningWeightsDao.decrementForReject(mood, type)
    }
    
    // Ignore: -0.2 Weight (wenn User Notiz schließt ohne zu reagieren)
    suspend fun ignoreAllForNote(noteId: Long) {
        val newSuggestions = suggestionDao.getNewForNote(noteId)
        for (suggestion in newSuggestions) {
            learningWeightsDao.decrementForIgnore(suggestion.mood, suggestion.type)
        }
        suggestionDao.markAllAsIgnored(noteId)
    }
}
```

#### Learning Weights Datenbank

```sql
-- learning_weights Tabelle
CREATE TABLE learning_weights (
    mood TEXT NOT NULL,          -- FOCUSED, CREATIVE, STRESSED, etc.
    type TEXT NOT NULL,          -- low_effort_win, split_task, etc.
    weight REAL DEFAULT 0.0,     -- Aktuelles Gewicht
    accept_count INTEGER,        -- Anzahl Accepts
    reject_count INTEGER,        -- Anzahl Rejects
    ignore_count INTEGER,        -- Anzahl Ignores
    PRIMARY KEY (mood, type)
);
```

#### Wie Learning Weights verwendet werden

Bei der nächsten Suggestion-Generierung:

```kotlin
// GenerateSuggestionsUseCase.kt

// 1. Lade bevorzugte Typen (höchste Weights)
val preferredTypes = learningWeightsDao.getPreferredTypes(mood, limit = 3)

// 2. Lade zu vermeidende Typen (niedrigste Weights)
val avoidTypes = learningWeightsDao.getAvoidTypes(mood, limit = 2)

// 3. Anti-Repetition: Typen der letzten 7 Tage auch vermeiden
val recentTypes = suggestionDao.getRecentTypesForNote(noteId, cooldownDays = 7)
val finalAvoidTypes = (avoidTypes + recentTypes).distinct()

// 4. An OpenAI senden
val request = PromptBuilder.buildRequest(
    digest = digest,
    moodPolicy = moodPolicy,
    preferredTypes = preferredTypes,
    avoidTypes = finalAvoidTypes
)
```

---

### 5.7 Suggestion Domain Model

```kotlin
// Suggestion.kt

data class Suggestion(
    val id: Long = 0,
    val noteId: Long,
    val type: SuggestionType,          // Kontrollierter Typ
    val title: String,                  // Max 6 Worte
    val suggestion: String,             // Max 1 Satz
    val why: String,                    // Begründung
    val effort: SuggestionEffort,       // S/M/L
    val nextStep: String,               // Konkreter nächster Schritt
    val promptText: String,             // LLM-ready Prompt (max 1200 Zeichen)
    val promptVersion: String,          // "pn_prompt_v2.1"
    val promptHash: String,             // Für Learning Loop
    val status: SuggestionStatus,       // NEW/ACCEPTED/REJECTED/IGNORED
    val rejectReasonCode: RejectReasonCode?,
    val moodPolicyUsed: MoodPolicy,
    val createdAt: LocalDateTime
) {
    // Computed Properties
    val isNew: Boolean get() = status == SuggestionStatus.NEW
    val isProcessed: Boolean get() = status.isFinalized
    val effortDisplay: String get() = when (effort) {
        SMALL -> "~15 Min"
        MEDIUM -> "~1 Std"
        LARGE -> "~4 Std"
    }
}
```

---

### 5.8 Kompletter Use Case Flow

```kotlin
// GenerateSuggestionsUseCase.kt - Orchestriert den gesamten Flow

class GenerateSuggestionsUseCase(
    private val context: Context,
    private val suggestionDao: SuggestionDao,
    private val piiMapDao: PIIMapDao,
    private val learningWeightsDao: LearningWeightsDao,
    private val openAIRepository: OpenAIRepository
) {
    
    suspend fun execute(
        note: Note,
        currentMood: Mood,
        openTaskCount: Int
    ): GenerateSuggestionsResult {
        
        // SCHRITT 1: Anti-Spam Check (max 3 pro Notiz pro Tag)
        if (suggestionDao.countTodayForNote(note.id) >= 3) {
            return GenerateSuggestionsResult.RateLimited
        }
        
        // SCHRITT 2: Anonymisiere Notiz (Privacy-First!)
        val anonymizeUseCase = AnonymizeNoteUseCase(context, piiMapDao)
        val anonymizeResult = anonymizeUseCase.execute(note)
        
        if (anonymizeResult is AnonymizeNoteResult.InsufficientContent) {
            return GenerateSuggestionsResult.InsufficientContent
        }
        
        val digest = (anonymizeResult as AnonymizeNoteResult.Success).digest
        
        // SCHRITT 3: Erstelle MoodPolicy
        val moodPolicy = MoodPolicy(
            noteMood = note.mood,
            currentMood = currentMood,
            stressBudget = MoodPolicy.calculateStressBudget(currentMood, openTaskCount)
        )
        
        // SCHRITT 4: Lade Learning Preferences
        val preferredTypes = learningWeightsDao.getPreferredTypes(note.mood)
        val avoidTypes = learningWeightsDao.getAvoidTypes(note.mood)
        
        // SCHRITT 5: API Call
        val apiResult = openAIRepository.generateSuggestions(
            noteId = note.id,
            digest = digest,
            moodPolicy = moodPolicy,
            preferredTypes = preferredTypes,
            avoidTypes = avoidTypes
        )
        
        // SCHRITT 6: Return Result
        return when (apiResult) {
            is OpenAIResult.Success -> {
                GenerateSuggestionsResult.Success(
                    suggestions = apiResult.data,
                    piiCount = anonymizeResult.piiCount
                )
            }
            is OpenAIResult.Error -> {
                GenerateSuggestionsResult.Error(apiResult.message)
            }
        }
    }
}
```

---

### 5.9 AI Flow Diagramm (Zusammenfassung)

```
┌─────────────────────────────────────────────────────────────────────┐
│                    PRIVACY-FIRST AI PIPELINE                         │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  USER INPUT                                                          │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │  "Treffen mit Max Müller am Freitag.                        │    │
│  │   Kontakt: max@firma.de"                                    │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│                              ▼                                       │
│  PII DETECTION (ML Kit + Regex) ─────── LOKAL ──────────────────    │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │  Erkannt: "Max Müller" → [PERSON_1]                         │    │
│  │  Erkannt: "max@firma.de" → [EMAIL_1]                        │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│                              ▼                                       │
│  ANONYMIZED DIGEST                                                   │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │  "Treffen mit [PERSON_1] am Freitag.                        │    │
│  │   Kontakt: [EMAIL_1]"                                       │    │
│  │  + mood: FOCUSED                                            │    │
│  │  + tags: ["arbeit"]                                         │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│  ════════════════════════════╪═══════════════════════════════════   │
│                              │ INTERNET                              │
│                              ▼                                       │
│  OPENAI API                                                          │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │  Request: Anonymized Digest + MoodPolicy + Learning Prefs   │    │
│  │  Response: 1-3 Suggestions (JSON)                           │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│  ════════════════════════════╪═══════════════════════════════════   │
│                              │ LOKAL                                 │
│                              ▼                                       │
│  SUGGESTIONS (gespeichert in Room DB)                                │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │  ⚡ Quick Win: "Termin bestätigen"                          │    │
│  │  📋 Plan Steps: "Agenda vorbereiten"                        │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│                              ▼                                       │
│  USER FEEDBACK ──────────────────────────────────────────────────   │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │  ✅ Accept  │  ❌ Reject  │  😐 Ignore                      │    │
│  │   +1.0     │   -1.0     │   -0.2                           │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│                              ▼                                       │
│  LEARNING WEIGHTS (für nächste Generation)                           │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │  FOCUSED + low_effort_win: weight = 3.4                     │    │
│  │  FOCUSED + plan_steps: weight = 2.1                         │    │
│  │  FOCUSED + creative_twist: weight = -0.8                    │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 6. UI/UX Design

### Glass Design System

Die App verwendet ein durchgängiges **Glasmorphism** Design:

| Element | Light Mode | Dark Mode |
|---------|------------|-----------|
| Background | Weiß mit Gradient | Dunkelgrau mit Gradient |
| Cards | Weiß, 90% Opacity | Dunkel, 85% Opacity |
| Borders | Gradient (Primary → Secondary) | Gradient (leuchtend) |
| Text | Dunkel | Hell |

### Mood-Farben

| Mood | Farbe | Hex-Code |
|------|-------|----------|
| Fokussiert | Emerald Green | `#10B981` |
| Kreativ | Orange | `#FF9500` |
| Gestresst | Coral Red | `#FF6B6B` |
| Entspannt | Lavender | `#B794F6` |
| Neutral | Baby Blue | `#64D2FF` |

### Responsive Design

- **Dialog Buttons**: Automatischer Wechsel horizontal ↔ vertikal (360dp Threshold)
- **NoteCard**: 2-zeilige Titel, 8dp Mood-Streifen
- **ScrollView**: Bis zur Safe Area (Navigation Buttons)

---

## 7. Screens & Features

### Screen-Übersicht

| Screen | Funktion | Key Features |
|--------|----------|--------------|
| **Home** | Dashboard | Mood Widget, Quick Stats, Kalender-Button |
| **Notes List** | Notizen-Liste | Filter, Suche, Sortierung |
| **Note Detail** | Editor | AI Suggestions, Tags, Mood, Auto-Save |
| **Quick Capture** | Schnell-Erfassung | < 3 Sek, Speech-to-Text |
| **Calendar** | Kalender-Dashboard | Heatmap, Statistiken |
| **Completed** | Erledigte Notizen | Archiv mit Ultra Thin Glass |
| **Reminder** | Erinnerungen | Übersicht aller Reminder |
| **Settings** | Einstellungen | Theme, Auto-Save, App-Info |
| **Onboarding** | Intro | Für neue User |

### AI-Integration im Note Detail Screen

1. **AI Trigger Button** (PromptNote Logo, 80x80dp, 3D-Effekt)
2. **PII Preview Dialog** → Zeigt anonymisierte Version
3. **Suggestions List** → Cards mit Mood-Streifen
4. **Accept/Reject Buttons** → Mit Feedback
5. **Prompt Copy Button** → Für Weiterarbeit mit AI

---

## 8. Lessons Learned

### Technische Erkenntnisse

| Thema | Erkenntnis |
|-------|------------|
| **ML Kit** | Offline-fähige PII-Detection ist möglich, aber Regex-Fallback wichtig |
| **Room** | Migration Scripts früh planen, Entity-Änderungen sind aufwändig |
| **Compose** | `remember` + `LaunchedEffect` sorgfältig einsetzen |
| **API Design** | Strukturierte JSON-Responses erleichtern Parsing erheblich |
| **Learning Loop** | Einfache Weight-Logik (+1/-1/-0.2) funktioniert gut |

### Architektur-Erkenntnisse

| Thema | Erkenntnis |
|-------|------------|
| **Clean Architecture** | UseCases als zentrale Business-Logic zahlt sich aus |
| **Repository Pattern** | Klare Trennung zwischen Daten und Logik |
| **MVVM** | StateFlow + Compose = Reaktive UI ohne Boilerplate |
| **Privacy-First** | PII-Anonymisierung muss ERSTE Schicht sein, nicht letzte |

### Projekt-Erkenntnisse

| Thema | Erkenntnis |
|-------|------------|
| **Ticket-System** | Kleine, fokussierte Tickets (T-001 bis T-021) |
| **Dokumentation** | ProjektStatusFlow.md als Single Source of Truth |
| **Iteratives Design** | Glass Design erst nach Core-Features eingeführt |
| **Testing** | Frühe Tests auf echtem Gerät (Emulator-Limits bei Speech) |

---

## 9. Demo-Ablauf

### Vorgeschlagene Demo-Reihenfolge

1. **App starten** → Splash Screen → Home

2. **Notiz erstellen** (Quick Capture)
   - Titel: "Meeting mit Max Müller"
   - Body: "Kontakt: max@firma.de, Budget: 500€"
   - Mood: Fokussiert

3. **AI Suggestions anfordern**
   - Tap auf PromptNote AI Button
   - PII Preview Dialog zeigt Anonymisierung
   - "Senden" bestätigen

4. **Suggestions anzeigen**
   - Cards mit verschiedenen Typen
   - Mood-Streifen in Fokussiert-Farbe (grün)

5. **Suggestion akzeptieren**
   - "Annehmen" Button
   - Status wechselt zu "Akzeptiert"

6. **Suggestion ablehnen**
   - "Ablehnen" Button
   - Grund auswählen (z.B. "Zu aufwändig")

7. **Prompt kopieren**
   - "Prompt kopieren" Button
   - LLM-ready Prompt in Zwischenablage

8. **Kalender-Dashboard zeigen**
   - Heatmap mit Aktivität
   - Statistik-Cards

9. **Settings zeigen**
   - Theme wechseln (Light ↔ Dark)
   - Glass Design in beiden Modi

---

## Zusammenfassung

### Was macht PromptNote besonders?

1. **Privacy-First**: Keine persönlichen Daten verlassen das Gerät ungeschützt
2. **Mood-Aware AI**: Vorschläge passen sich der Stimmung an
3. **Adaptive Learning**: System wird mit der Zeit besser
4. **Strukturierte Prompts**: LLM-ready Outputs für Weiterarbeit
5. **Moderne Architektur**: MVVM + Clean Architecture + Compose

### Zahlen & Fakten

| Metrik | Wert |
|--------|------|
| Entwicklungszeit | 5 Tage |
| Tickets | 21 abgeschlossen |
| Screens | 9 |
| UI-Komponenten | 25+ |
| Room Entities | 7 |
| Use Cases | 3 |
| Suggestion Types | 6 |
| Mood Types | 5 |

---

**Team CodeQuadrat · Syntax GmbH · Januar 2026**

*Created by Nikolas Kato*
