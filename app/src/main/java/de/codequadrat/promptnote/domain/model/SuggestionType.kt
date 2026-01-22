/**
 * SuggestionType.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Enum fuer die erlaubten AI-Suggestion-Typen.
 * Kontrollierte Menge - kein freier Text erlaubt.
 * Jeder Typ hat spezifische Eigenschaften fuer UI und Mood-Policy.
 */

package de.codequadrat.promptnote.domain.model

// MARK: - SuggestionType Enum
/**
 * Erlaubte Typen fuer AI-generierte Suggestions.
 *
 * Laut Spec sind nur diese 6 Typen erlaubt:
 * - low_effort_win: Schneller Erfolg mit minimalem Aufwand
 * - split_task: Grosse Aufgabe in kleinere Teile zerlegen
 * - plan_steps: Konkrete Schritte planen
 * - creative_twist: Kreative Alternative oder neuer Blickwinkel
 * - template_apply: Vorlage oder bewährtes Muster anwenden
 * - ask_clarifying_question: Rueckfrage bei unklarem Kontext
 *
 * @property apiValue Wert fuer OpenAI API (snake_case)
 * @property displayName Anzeigename fuer UI (Deutsch)
 * @property description Kurze Beschreibung
 * @property icon Emoji-Icon fuer schnelle visuelle Erkennung
 */
enum class SuggestionType(
    val apiValue: String,
    val displayName: String,
    val description: String,
    val icon: String
) {
    // MARK: - Enum Values
    
    LOW_EFFORT_WIN(
        apiValue = "low_effort_win",
        displayName = "Quick Win",
        description = "Schneller Erfolg mit minimalem Aufwand",
        icon = "⚡"
    ),
    
    SPLIT_TASK(
        apiValue = "split_task",
        displayName = "Aufteilen",
        description = "Grosse Aufgabe in kleinere Teile zerlegen",
        icon = "✂️"
    ),
    
    PLAN_STEPS(
        apiValue = "plan_steps",
        displayName = "Planen",
        description = "Konkrete naechste Schritte definieren",
        icon = "📋"
    ),
    
    CREATIVE_TWIST(
        apiValue = "creative_twist",
        displayName = "Kreativ",
        description = "Neue Perspektive oder Alternative",
        icon = "💡"
    ),
    
    TEMPLATE_APPLY(
        apiValue = "template_apply",
        displayName = "Vorlage",
        description = "Bewaehrtes Muster anwenden",
        icon = "📐"
    ),
    
    ASK_CLARIFYING_QUESTION(
        apiValue = "ask_clarifying_question",
        displayName = "Rueckfrage",
        description = "Klaerende Frage bei unklarem Kontext",
        icon = "❓"
    );
    
    // MARK: - Computed Properties
    
    /**
     * Standard-Effort fuer diesen Typ.
     * Kann von LLM ueberschrieben werden.
     */
    val defaultEffort: SuggestionEffort
        get() = when (this) {
            LOW_EFFORT_WIN -> SuggestionEffort.SMALL
            SPLIT_TASK -> SuggestionEffort.MEDIUM
            PLAN_STEPS -> SuggestionEffort.MEDIUM
            CREATIVE_TWIST -> SuggestionEffort.SMALL
            TEMPLATE_APPLY -> SuggestionEffort.MEDIUM
            ASK_CLARIFYING_QUESTION -> SuggestionEffort.SMALL
        }
    
    // MARK: - Mood Compatibility
    
    /**
     * Prueft ob dieser Typ fuer einen bestimmten Mood empfohlen wird.
     * Basiert auf der Mood-Policy aus dem Spec.
     */
    fun isPreferredForMood(mood: Mood): Boolean {
        return when (mood) {
            Mood.STRESSED -> this in listOf(LOW_EFFORT_WIN, CREATIVE_TWIST)
            Mood.FOCUSED -> this in listOf(PLAN_STEPS, SPLIT_TASK)
            Mood.CREATIVE -> this in listOf(CREATIVE_TWIST, TEMPLATE_APPLY)
            Mood.NEUTRAL -> this in listOf(SPLIT_TASK, PLAN_STEPS, LOW_EFFORT_WIN)
        }
    }
    
    /**
     * Prueft ob dieser Typ fuer einen bestimmten Mood vermieden werden soll.
     */
    fun shouldAvoidForMood(mood: Mood): Boolean {
        return when (mood) {
            Mood.STRESSED -> this in listOf(PLAN_STEPS, SPLIT_TASK) // Zu viel Aufwand
            Mood.FOCUSED -> this == ASK_CLARIFYING_QUESTION // Unterbricht Flow
            Mood.CREATIVE -> this == PLAN_STEPS // Zu strukturiert
            Mood.NEUTRAL -> false // Alles erlaubt
        }
    }
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Alle Typen als Liste.
         */
        val all: List<SuggestionType> = entries
        
        /**
         * Findet Typ anhand des API-Werts.
         */
        fun fromApiValue(value: String): SuggestionType? {
            return entries.find { it.apiValue == value }
        }
        
        /**
         * Gibt bevorzugte Typen fuer einen Mood zurueck.
         */
        fun preferredForMood(mood: Mood): List<SuggestionType> {
            return entries.filter { it.isPreferredForMood(mood) }
        }
        
        /**
         * Gibt zu vermeidende Typen fuer einen Mood zurueck.
         */
        fun avoidForMood(mood: Mood): List<SuggestionType> {
            return entries.filter { it.shouldAvoidForMood(mood) }
        }
    }
}

// MARK: - SuggestionEffort Enum
/**
 * Aufwand-Level fuer Suggestions.
 * Wird mit stress_budget abgeglichen.
 *
 * @property apiValue Wert fuer API (S/M/L)
 * @property displayName Anzeigename
 * @property maxMinutes Geschaetzte Maximalzeit in Minuten
 */
enum class SuggestionEffort(
    val apiValue: String,
    val displayName: String,
    val maxMinutes: Int
) {
    SMALL(
        apiValue = "S",
        displayName = "Klein",
        maxMinutes = 15
    ),
    MEDIUM(
        apiValue = "M",
        displayName = "Mittel",
        maxMinutes = 60
    ),
    LARGE(
        apiValue = "L",
        displayName = "Gross",
        maxMinutes = 240
    );
    
    // MARK: - Stress Budget Compatibility
    
    /**
     * Prueft ob dieser Aufwand mit dem Stress-Budget kompatibel ist.
     * Low budget (0-33): Nur S
     * Medium budget (34-66): S und M
     * High budget (67-100): S, M und L
     */
    fun isAllowedForStressBudget(stressBudget: Int): Boolean {
        return when {
            stressBudget <= 33 -> this == SMALL
            stressBudget <= 66 -> this in listOf(SMALL, MEDIUM)
            else -> true // Alle erlaubt
        }
    }
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Findet Effort anhand des API-Werts.
         */
        fun fromApiValue(value: String): SuggestionEffort? {
            return entries.find { it.apiValue == value }
        }
        
        /**
         * Gibt erlaubte Efforts fuer ein Stress-Budget zurueck.
         */
        fun allowedForStressBudget(stressBudget: Int): List<SuggestionEffort> {
            return entries.filter { it.isAllowedForStressBudget(stressBudget) }
        }
    }
}
