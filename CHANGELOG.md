# Changelog

Alle wichtigen Änderungen am Projekt werden hier dokumentiert.

Das Format basiert auf [Keep a Changelog](https://keepachangelog.com/de/1.0.0/).

---

## [1.0.0] - 2026-01-23

### 🎉 Initial Release - MVP Complete

Erste vollständige Version von PromptNote mit allen geplanten Features.

### Added

#### Core Features
- **Notizen CRUD** - Erstellen, Bearbeiten, Löschen mit Auto-Save (500ms Debounce)
- **Mood System** - 5 Stimmungen: Fokussiert, Kreativ, Gestresst, Entspannt, Neutral
- **Favoriten** - Notizen als Favorit markieren und filtern
- **Tags** - Eigene Tags erstellen und Notizen zuweisen
- **Bullet Points** - Add Point Flow für strukturiertes Denken
- **Completed Notes** - Notizen als erledigt markieren
- **Reminder** - Push-Benachrichtigungen mit kompaktem Dialog
- **Speech Recognition** - Spracheingabe für schnelle Erfassung

#### AI Features
- **Smart Suggestions** - AI analysiert Notizen und gibt Vorschläge
- **PII Detection** - Automatische Anonymisierung persönlicher Daten
- **Learning Weights** - System lernt aus Accept/Reject Entscheidungen
- **Prompt Templates V2.1** - Strukturiertes Format für AI-Anfragen

#### UI/UX
- **Glass Design** - Modernes, semi-transparentes Design
- **Dark/Light Mode** - Automatisch oder manuell wählbar
- **Kalender-Dashboard** - Monatsansicht, Heatmap, Statistiken
- **Responsive Design** - Optimiert für alle Bildschirmgrößen
- **Smooth Animations** - 60fps Transitions

#### Screens
- Home Screen mit Mood Widget und Quick Stats
- Notes List mit Suche und Filter
- Note Detail mit Inline-Bearbeitung
- Quick Capture für schnelle Notizen
- Kalender Dashboard
- Completed Notes Übersicht
- Reminder Screen
- Settings Screen
- Onboarding Screen

### Technical
- Kotlin 1.9+
- Jetpack Compose mit Material 3
- Room Database (Version 3)
- DataStore für Preferences
- MVVM + Clean Architecture
- Coroutines + Flow

---

## [0.9.0] - 2026-01-22

### Added
- AI Suggestions UI mit Card-Design
- Swipe-to-Delete für Suggestions
- "Alle löschen" mit Sicherheits-Dialog

### Fixed
- Dialog Buttons responsive ohne Textumbruch
- Prompt-Text Preview scrollbar
- Keyboard Layout im Quick Capture

---

## [0.8.0] - 2026-01-21

### Added
- AI Smart Suggestions Feature (T-020)
- Privacy-First PII Anonymisierung
- Accept/Reject Flow mit Feedback
- Learning Weights System

### Changed
- Prompt Template auf V2.1 aktualisiert

---

## [0.7.0] - 2026-01-20

### Added
- Reminder mit Notifications
- Tag System
- Settings Screen
- Screen Transitions mit Animationen

---

## [0.6.0] - 2026-01-19

### Added
- Note Detail Screen mit Auto-Save
- Add Point Flow
- Mood Change Dialog
- Favoriten Toggle

---

## [0.5.0] - 2026-01-19

### Added
- Home Screen mit Mood Widget
- Notes List Screen
- Quick Capture Screen
- Glass Design Theme

---

## [0.4.0] - 2026-01-19

### Added
- Room Database Setup
- Repository Pattern
- DataStore für Preferences
- Domain Models

---

## [0.3.0] - 2026-01-19

### Added
- Navigation mit Jetpack Navigation Compose
- Bottom Navigation Bar
- Screen Routing

---

## [0.2.0] - 2026-01-19

### Added
- Projekt Setup
- Gradle Konfiguration
- Material 3 Theme

---

## [0.1.0] - 2026-01-19

### Added
- Initial Project Creation
- Basic Android Project Structure

---

## Legende

- 🎉 **Added** - Neue Features
- 🔄 **Changed** - Änderungen an bestehenden Features
- 🐛 **Fixed** - Bugfixes
- 🗑️ **Removed** - Entfernte Features
- 🔒 **Security** - Sicherheitsrelevante Änderungen
- ⚠️ **Deprecated** - Features die bald entfernt werden
