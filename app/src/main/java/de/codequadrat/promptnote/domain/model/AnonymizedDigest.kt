/**
 * AnonymizedDigest.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Anonymisierter Digest einer Notiz fuer OpenAI API.
 * WICHTIG: Enthaelt KEINE PII (Personal Identifiable Information).
 * PII wird lokal durch Platzhalter ersetzt.
 */

package de.codequadrat.promptnote.domain.model

import java.time.LocalDateTime

// MARK: - AnonymizedDigest
/**
 * Anonymisierte Version einer Notiz fuer AI-Verarbeitung.
 *
 * PRIVACY RULES:
 * - Keine Namen, Adressen, Telefonnummern, E-Mails
 * - Keine persoenlichen IDs, Kundendaten
 * - Keine praezisen Ortsangaben
 * - PII wird durch Platzhalter ersetzt: [PERSON_1], [ADDRESS_1], etc.
 *
 * @property noteId ID der Original-Notiz (fuer Zuordnung)
 * @property anonymizedTitle Titel mit PII-Platzhaltern
 * @property anonymizedBody Body mit PII-Platzhaltern
 * @property keyPoints Extrahierte Kernpunkte (max 5)
 * @property checklistItems Offene Checklist-Items (anonymisiert)
 * @property tags Tag-Namen (ohne PII)
 * @property mood Mood der Notiz
 * @property hasDeadline Ob ein Deadline existiert (ohne genaues Datum)
 * @property wordCount Anzahl Worte im Original
 * @property bulletCount Anzahl Bullet-Points
 * @property createdAt Erstellungszeit des Digests
 */
data class AnonymizedDigest(
    val noteId: Long,
    val anonymizedTitle: String?,
    val anonymizedBody: String,
    val keyPoints: List<String>,
    val checklistItems: List<String>,
    val tags: List<String>,
    val mood: Mood,
    val hasDeadline: Boolean,
    val wordCount: Int,
    val bulletCount: Int,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    
    // MARK: - Computed Properties
    
    /**
     * Prueft ob der Digest genug Inhalt fuer sinnvolle Suggestions hat.
     * Minimum: 50 Zeichen oder 2 Bullets.
     */
    val hasSufficientContent: Boolean
        get() = anonymizedBody.length >= MIN_CONTENT_LENGTH || bulletCount >= MIN_BULLET_COUNT
    
    /**
     * Gibt eine Kurzform des Digests fuer Logging zurueck (ohne sensible Daten).
     */
    val debugSummary: String
        get() = "Digest(noteId=$noteId, words=$wordCount, bullets=$bulletCount, mood=${mood.name})"
    
    /**
     * Konvertiert den Digest zu JSON fuer OpenAI API.
     * WICHTIG: Nur anonymisierte Daten!
     */
    fun toApiJson(): String {
        return buildString {
            append("{")
            append("\"title\":\"${anonymizedTitle?.take(100) ?: ""}\",")
            append("\"content\":\"${anonymizedBody.take(500)}\",")
            append("\"key_points\":[${keyPoints.take(5).joinToString(",") { "\"$it\"" }}],")
            append("\"open_items\":[${checklistItems.take(5).joinToString(",") { "\"$it\"" }}],")
            append("\"tags\":[${tags.take(5).joinToString(",") { "\"$it\"" }}],")
            append("\"mood\":\"${mood.name.lowercase()}\",")
            append("\"has_deadline\":$hasDeadline,")
            append("\"word_count\":$wordCount,")
            append("\"bullet_count\":$bulletCount")
            append("}")
        }
    }
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Minimale Inhaltslaenge fuer sinnvolle Suggestions.
         */
        const val MIN_CONTENT_LENGTH = 50
        
        /**
         * Minimale Anzahl Bullets fuer sinnvolle Suggestions.
         */
        const val MIN_BULLET_COUNT = 2
        
        /**
         * Erstellt einen leeren Digest (fuer Fehlerfall).
         */
        fun empty(noteId: Long, mood: Mood): AnonymizedDigest {
            return AnonymizedDigest(
                noteId = noteId,
                anonymizedTitle = null,
                anonymizedBody = "",
                keyPoints = emptyList(),
                checklistItems = emptyList(),
                tags = emptyList(),
                mood = mood,
                hasDeadline = false,
                wordCount = 0,
                bulletCount = 0
            )
        }
    }
}

// MARK: - PIIPlaceholder Enum
/**
 * Standard-Platzhalter fuer verschiedene PII-Typen.
 * Diese werden lokal im PIIMap gespeichert.
 */
enum class PIIPlaceholder(
    val prefix: String,
    val description: String
) {
    PERSON("PERSON", "Namen von Personen"),
    ADDRESS("ADDRESS", "Adressen und Orte"),
    EMAIL("EMAIL", "E-Mail-Adressen"),
    PHONE("PHONE", "Telefonnummern"),
    ORG("ORG", "Organisationen/Firmen"),
    ID("ID", "IDs und Nummern"),
    DATE("DATE", "Spezifische Daten"),
    MONEY("MONEY", "Geldbetraege");
    
    /**
     * Generiert einen Platzhalter mit Index.
     * z.B. [PERSON_1], [ADDRESS_2]
     */
    fun withIndex(index: Int): String {
        return "[${prefix}_$index]"
    }
    
    companion object {
        /**
         * Regex-Pattern um Platzhalter im Text zu finden.
         */
        val PLACEHOLDER_PATTERN = Regex("\\[(PERSON|ADDRESS|EMAIL|PHONE|ORG|ID|DATE|MONEY)_\\d+\\]")
        
        /**
         * Prueft ob ein Text Platzhalter enthaelt.
         */
        fun containsPlaceholders(text: String): Boolean {
            return PLACEHOLDER_PATTERN.containsMatchIn(text)
        }
        
        /**
         * Extrahiert alle Platzhalter aus einem Text.
         */
        fun extractPlaceholders(text: String): List<String> {
            return PLACEHOLDER_PATTERN.findAll(text).map { it.value }.toList()
        }
    }
}

// MARK: - PIIMapping
/**
 * Lokale Zuordnung von Platzhalter zu Originalwert.
 * WICHTIG: Wird NUR lokal gespeichert, NIE an API gesendet!
 *
 * @property noteId Zugehoerige Notiz
 * @property placeholder Der Platzhalter (z.B. [PERSON_1])
 * @property originalValue Der Originalwert (z.B. "Max Mustermann")
 * @property type Typ des PII
 */
data class PIIMapping(
    val noteId: Long,
    val placeholder: String,
    val originalValue: String,
    val type: PIIPlaceholder
)
