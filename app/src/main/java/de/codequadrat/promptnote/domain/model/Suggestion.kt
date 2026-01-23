/**
 * Suggestion.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Domain Model fuer AI-generierte Suggestions.
 * Jede Suggestion hat zwei Formen:
 * 1. Human-readable: title, suggestion, why, next_step
 * 2. LLM-ready: prompt_text fuer Weiterarbeit mit AI-Partner
 */

package de.codequadrat.promptnote.domain.model

import java.time.LocalDateTime

// MARK: - Suggestion Domain Model
/**
 * AI-generierte Suggestion fuer eine Notiz.
 *
 * Enthaelt sowohl menschenlesbare Kurzform als auch
 * LLM-ready Prompt fuer Weiterarbeit mit AI-Partner.
 *
 * @property id Eindeutige ID
 * @property noteId ID der zugehoerigen Notiz
 * @property type Typ der Suggestion (aus kontrollierter Menge)
 * @property title Kurztitel (max 6 Worte)
 * @property suggestion Hauptvorschlag (max 1 Satz)
 * @property why Begruendung (max 1 Satz)
 * @property effort Geschaetzter Aufwand (S/M/L)
 * @property nextStep Konkreter naechster Schritt (max 1 Bullet)
 * @property promptText LLM-ready Prompt (max 900 Zeichen, keine PII)
 * @property promptVersion Version des Prompt-Formats
 * @property promptHash Hash fuer Learning Loop
 * @property status Aktueller Status (new/accepted/rejected/ignored/archived)
 * @property rejectReasonCode Optionaler Ablehnungsgrund
 * @property moodPolicyUsed Die Mood-Parameter bei Erstellung
 * @property createdAt Erstellungszeitpunkt
 */
data class Suggestion(
    val id: Long = 0,
    val noteId: Long,
    val type: SuggestionType,
    val title: String,
    val suggestion: String,
    val why: String,
    val effort: SuggestionEffort,
    val nextStep: String,
    val promptText: String,
    val promptVersion: String = CURRENT_PROMPT_VERSION,
    val promptHash: String = "",
    val status: SuggestionStatus = SuggestionStatus.NEW,
    val rejectReasonCode: RejectReasonCode? = null,
    val moodPolicyUsed: MoodPolicy,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    
    // MARK: - Computed Properties
    
    /**
     * Prueft ob die Suggestion neu und unbearbeitet ist.
     */
    val isNew: Boolean
        get() = status == SuggestionStatus.NEW
    
    /**
     * Prueft ob die Suggestion akzeptiert wurde.
     */
    val isAccepted: Boolean
        get() = status == SuggestionStatus.ACCEPTED
    
    /**
     * Prueft ob die Suggestion abgelehnt wurde.
     */
    val isRejected: Boolean
        get() = status == SuggestionStatus.REJECTED
    
    /**
     * Prueft ob die Suggestion bereits bearbeitet wurde.
     */
    val isProcessed: Boolean
        get() = status.isFinalized
    
    /**
     * Gibt das Icon fuer den Suggestion-Typ zurueck.
     */
    val typeIcon: String
        get() = type.icon
    
    /**
     * Kurze Anzeige des Efforts.
     */
    val effortDisplay: String
        get() = when (effort) {
            SuggestionEffort.SMALL -> "~${effort.maxMinutes} Min"
            SuggestionEffort.MEDIUM -> "~1 Std"
            SuggestionEffort.LARGE -> "~${effort.maxMinutes / 60} Std"
        }
    
    // MARK: - Actions
    
    /**
     * Markiert Suggestion als akzeptiert.
     */
    fun accept(): Suggestion {
        return copy(status = SuggestionStatus.ACCEPTED)
    }
    
    /**
     * Markiert Suggestion als abgelehnt mit optionalem Grund.
     */
    fun reject(reason: RejectReasonCode? = null): Suggestion {
        return copy(
            status = SuggestionStatus.REJECTED,
            rejectReasonCode = reason
        )
    }
    
    /**
     * Markiert Suggestion als ignoriert.
     */
    fun ignore(): Suggestion {
        return copy(status = SuggestionStatus.IGNORED)
    }
    
    /**
     * Archiviert die Suggestion.
     */
    fun archive(): Suggestion {
        return copy(status = SuggestionStatus.ARCHIVED)
    }
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Aktuelle Version des Prompt-Formats.
         * V2.1: Tiefere Struktur mit Mini-Plan, Alternative, Risiko, Bonus
         */
        const val CURRENT_PROMPT_VERSION = "pn_prompt_v2.1"
        
        /**
         * Maximale Laenge des Prompt-Texts.
         * V2.1: Erhöht für strukturierte Prompts
         */
        const val MAX_PROMPT_LENGTH = 1200
        
        /**
         * Maximale Anzahl Worte im Titel.
         */
        const val MAX_TITLE_WORDS = 6
    }
}

// MARK: - MoodPolicy Data Class
/**
 * Die Mood-Parameter die bei Suggestion-Erstellung verwendet wurden.
 * Wichtig fuer Learning Loop und Debugging.
 *
 * @property noteMood Mood der Notiz bei Erstellung
 * @property currentMood Aktueller User-Mood
 * @property stressBudget Stress-Budget (0-100)
 */
data class MoodPolicy(
    val noteMood: Mood,
    val currentMood: Mood,
    val stressBudget: Int
) {
    // MARK: - Computed Properties
    
    /**
     * Gibt bevorzugte Suggestion-Typen basierend auf Note-Mood zurueck.
     */
    val preferredTypes: List<SuggestionType>
        get() = SuggestionType.preferredForMood(noteMood)
    
    /**
     * Gibt zu vermeidende Suggestion-Typen zurueck.
     */
    val avoidTypes: List<SuggestionType>
        get() = SuggestionType.avoidForMood(noteMood)
    
    /**
     * Gibt erlaubte Effort-Level basierend auf Stress-Budget zurueck.
     */
    val allowedEfforts: List<SuggestionEffort>
        get() = SuggestionEffort.allowedForStressBudget(stressBudget)
    
    /**
     * Kurze Beschreibung fuer UI/Debugging.
     */
    val summary: String
        get() = "Note: ${noteMood.displayName}, User: ${currentMood.displayName}, Budget: $stressBudget%"
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Berechnet Stress-Budget basierend auf Mood und offenen Tasks.
         *
         * Formel:
         * - Basis je nach Mood (stressed=20, focused=80, creative=60, neutral=50)
         * - Minus 2 pro offenem Task (max -40)
         * - Ergebnis zwischen 0 und 100
         */
        fun calculateStressBudget(
            currentMood: Mood,
            openTaskCount: Int
        ): Int {
            val baseBudget = when (currentMood) {
                Mood.STRESSED -> 20   // Wenig Kapazitaet
                Mood.FOCUSED -> 80    // Viel Kapazitaet
                Mood.CREATIVE -> 60   // Mittlere Kapazitaet
                Mood.NEUTRAL -> 50    // Standard
            }
            
            // Reduziere Budget basierend auf offenen Tasks
            val taskPenalty = (openTaskCount * 2).coerceAtMost(40)
            
            return (baseBudget - taskPenalty).coerceIn(0, 100)
        }
    }
}

// MARK: - Extension Functions

/**
 * Filtert Suggestions nach Status.
 */
fun List<Suggestion>.filterByStatus(status: SuggestionStatus): List<Suggestion> {
    return filter { it.status == status }
}

/**
 * Gibt nur neue (unbearbeitete) Suggestions zurueck.
 */
fun List<Suggestion>.onlyNew(): List<Suggestion> {
    return filter { it.isNew }
}

/**
 * Zaehlt Suggestions nach Status.
 */
fun List<Suggestion>.countByStatus(): Map<SuggestionStatus, Int> {
    return groupBy { it.status }.mapValues { it.value.size }
}
