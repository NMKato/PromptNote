/**
 * SuggestionStatus.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Status-Enum fuer den Suggestion-Lifecycle.
 * Wichtig fuer Learning Loop - Accept/Reject veraendert zukuenftige Suggestions.
 */

package de.codequadrat.promptnote.domain.model

// MARK: - SuggestionStatus Enum
/**
 * Lifecycle-Status einer Suggestion.
 *
 * Flow: NEW -> (ACCEPTED | REJECTED | IGNORED) -> ARCHIVED
 *
 * @property apiValue Wert fuer Datenbank
 * @property displayName Anzeigename
 * @property learningWeight Gewicht fuer Learning Loop (+1, -1, -0.2)
 */
enum class SuggestionStatus(
    val apiValue: String,
    val displayName: String,
    val learningWeight: Float
) {
    // MARK: - Status Values
    
    /**
     * Neue Suggestion, noch nicht vom User bearbeitet.
     */
    NEW(
        apiValue = "new",
        displayName = "Neu",
        learningWeight = 0f
    ),
    
    /**
     * User hat Suggestion akzeptiert.
     * Erhoeht Gewicht fuer diesen Typ im Learning Loop.
     */
    ACCEPTED(
        apiValue = "accepted",
        displayName = "Akzeptiert",
        learningWeight = 1f
    ),
    
    /**
     * User hat Suggestion abgelehnt.
     * Verringert Gewicht fuer diesen Typ im Learning Loop.
     */
    REJECTED(
        apiValue = "rejected",
        displayName = "Abgelehnt",
        learningWeight = -1f
    ),
    
    /**
     * User hat Suggestion ignoriert (nicht reagiert).
     * Leicht negatives Signal fuer Learning Loop.
     */
    IGNORED(
        apiValue = "ignored",
        displayName = "Ignoriert",
        learningWeight = -0.2f
    ),
    
    /**
     * Suggestion wurde archiviert (nach Zeit oder manuell).
     * Kein weiterer Learning-Effekt.
     */
    ARCHIVED(
        apiValue = "archived",
        displayName = "Archiviert",
        learningWeight = 0f
    );
    
    // MARK: - Computed Properties
    
    /**
     * Prueft ob dieser Status als "abgeschlossen" gilt.
     */
    val isFinalized: Boolean
        get() = this in listOf(ACCEPTED, REJECTED, IGNORED, ARCHIVED)
    
    /**
     * Prueft ob dieser Status positives Feedback darstellt.
     */
    val isPositive: Boolean
        get() = this == ACCEPTED
    
    /**
     * Prueft ob dieser Status negatives Feedback darstellt.
     */
    val isNegative: Boolean
        get() = this in listOf(REJECTED, IGNORED)
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Findet Status anhand des API-Werts.
         */
        fun fromApiValue(value: String): SuggestionStatus? {
            return entries.find { it.apiValue == value }
        }
    }
}

// MARK: - RejectReasonCode Enum
/**
 * Gruende fuer Ablehnung einer Suggestion.
 * Hilft dem Learning Loop zu verstehen WARUM etwas abgelehnt wurde.
 *
 * @property apiValue Wert fuer Datenbank
 * @property displayName Anzeigename fuer UI
 */
enum class RejectReasonCode(
    val apiValue: String,
    val displayName: String
) {
    TOO_LONG(
        apiValue = "too_long",
        displayName = "Zu lang/aufwendig"
    ),
    TOO_HARD(
        apiValue = "too_hard",
        displayName = "Zu komplex"
    ),
    NOT_RELEVANT(
        apiValue = "not_relevant",
        displayName = "Nicht relevant"
    ),
    WRONG_MOOD(
        apiValue = "wrong_mood",
        displayName = "Passt nicht zur Stimmung"
    ),
    DUPLICATE(
        apiValue = "duplicate",
        displayName = "Bereits gemacht"
    ),
    OTHER(
        apiValue = "other",
        displayName = "Sonstiges"
    );
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Alle Gruende als Liste fuer UI-Auswahl.
         */
        val all: List<RejectReasonCode> = entries
        
        /**
         * Findet Grund anhand des API-Werts.
         */
        fun fromApiValue(value: String): RejectReasonCode? {
            return entries.find { it.apiValue == value }
        }
    }
}
