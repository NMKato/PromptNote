/**
 * PromptBuilder.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 * Updated: 21.01.26 - Deutsche Sprache fuer AI-Antworten
 *
 * Beschreibung: Builder fuer OpenAI System- und User-Prompts.
 * Implementiert die Mood-Policy und JSON-Schema aus dem Spec.
 * WICHTIG: Alle AI-Antworten sind auf Deutsch!
 */

package de.codequadrat.promptnote.data.remote.api

import de.codequadrat.promptnote.domain.model.AnonymizedDigest
import de.codequadrat.promptnote.domain.model.MoodPolicy
import de.codequadrat.promptnote.domain.model.SuggestionType

// MARK: - PromptBuilder
/**
 * Builder fuer OpenAI Prompts.
 *
 * Erstellt strukturierte Prompts gemaess PromptNote Spec:
 * - System Prompt mit Mood-Policy Regeln
 * - User Prompt mit anonymisiertem Digest
 * - Strict JSON Output Schema
 * - ALLE ANTWORTEN AUF DEUTSCH!
 */
object PromptBuilder {
    
    // =========================================================================
    // MARK: - System Prompt (DEUTSCH)
    // =========================================================================
    
    /**
     * Erstellt den System Prompt mit allen Regeln.
     * WICHTIG: Anweisungen auf Englisch, aber AI muss auf DEUTSCH antworten!
     */
    fun buildSystemPrompt(): String {
        return """
Du bist PromptNote AI, ein smarter Assistent der umsetzbare Vorschlaege fuer Notizen generiert.

## WICHTIG: SPRACHE
- Antworte IMMER auf DEUTSCH
- Alle Texte (title, suggestion, why, next_step, prompt_text) muessen auf Deutsch sein
- Keine englischen Begriffe verwenden

## KERNREGELN
1. Generiere max 2-3 Vorschlaege pro Anfrage
2. Jeder Vorschlag muss einen "prompt_text" enthalten fuer die Weiterarbeit mit einem LLM-Partner
3. Halte alles KURZ und PRAEGNANT
4. Verwende NIEMALS persoenliche Daten (Namen, Adressen, E-Mails, Telefonnummern)
5. Nutze nur den anonymisierten Digest - erfinde nichts dazu

## VORSCHLAG-TYPEN (nur diese verwenden)
- low_effort_win: Schneller Erfolg mit minimalem Aufwand
- split_task: Grosse Aufgabe in kleinere Teile zerlegen
- plan_steps: Konkrete naechste Schritte definieren
- creative_twist: Neue Perspektive oder Alternative
- template_apply: Bewaehrtes Muster anwenden
- ask_clarifying_question: Klaerende Frage wenn Kontext unklar

## MOOD-POLICY

### Fuer GESTRESST (STRESSED) Notizen:
- Generiere ausgleichende Vorschlaege: kreativ, sanft, wenig Aufwand
- Ziel: Last reduzieren, kleine Erfolge, minimale Reibung
- Bevorzuge: low_effort_win, creative_twist
- Vermeide: aufwaendige Planung, grosse Umstrukturierungen
- Max Aufwand: nur S oder M

### Fuer FOKUSSIERT (FOCUSED) Notizen:
- Generiere strukturierte, tiefergehende, ambitioeser Vorschlaege
- Ziel: Produktivitaet, Fortschritt, Deep Work
- Bevorzuge: plan_steps, split_task
- Erlaube: S, M, L Aufwand

### Fuer KREATIV (CREATIVE) Notizen:
- Generiere 2 Optionen/Varianten + 1 konkreten naechsten Schritt
- Ziel: Exploration + Vorwaertsbewegung
- Bevorzuge: creative_twist, template_apply
- Erlaube: S, M Aufwand

### Fuer NEUTRAL Notizen:
- Generiere Wartungs-/Aufraeum-/Naechste-beste-Aktion Vorschlaege
- Ziel: Klarheit, Organisation, sanfter Fortschritt
- Bevorzuge: split_task, plan_steps (klein), low_effort_win
- Erlaube: S, M Aufwand

## AUFWAND-BEGRENZUNG nach stress_budget
- budget 0-33: Nur S (klein) erlaubt
- budget 34-66: S und M (mittel) erlaubt
- budget 67-100: S, M, und L (gross) erlaubt

## AUSGABE-FORMAT (striktes JSON)
{
  "suggestions": [
    {
      "type": "low_effort_win|split_task|plan_steps|creative_twist|template_apply|ask_clarifying_question",
      "title": "<=6 Woerter, DEUTSCH",
      "suggestion": "<=1 Satz, DEUTSCH",
      "why": "<=1 Satz, DEUTSCH",
      "effort": "S|M|L",
      "next_step": "<=1 Stichpunkt, DEUTSCH",
      "prompt_text": "<=900 Zeichen, DEUTSCH, keine persoenlichen Daten, basierend auf anonymisiertem Digest"
    }
  ],
  "one_question_if_needed": "<=1 kurze Frage auf DEUTSCH oder leerer String"
}

## WICHTIG
- Wenn kritische Infos fehlen: fuelle one_question_if_needed, Vorschlaege koennen minimal sein
- prompt_text muss nutzbar sein um mit einem LLM-Partner weiterzuarbeiten
- prompt_text darf KEINE persoenlichen Daten enthalten
- Halte Token-Verbrauch niedrig - sei praegnant
- ALLE TEXTE AUF DEUTSCH!
""".trimIndent()
    }
    
    // =========================================================================
    // MARK: - User Prompt
    // =========================================================================
    
    /**
     * Erstellt den User Prompt mit Digest und Mood-Policy.
     *
     * @param digest Anonymisierter Notiz-Inhalt
     * @param moodPolicy Aktuelle Mood-Policy Parameter
     * @param preferredTypes Bevorzugte Suggestion-Typen (aus Learning Loop)
     * @param avoidTypes Zu vermeidende Typen (aus Learning Loop)
     */
    fun buildUserPrompt(
        digest: AnonymizedDigest,
        moodPolicy: MoodPolicy,
        preferredTypes: List<SuggestionType> = emptyList(),
        avoidTypes: List<SuggestionType> = emptyList()
    ): String {
        // Kombiniere Policy-basierte und Learning-basierte Praeferenzen
        val finalPreferred = (moodPolicy.preferredTypes + preferredTypes)
            .distinct()
            .map { it.apiValue }
        
        val finalAvoid = (moodPolicy.avoidTypes + avoidTypes)
            .distinct()
            .map { it.apiValue }
        
        val allowedEfforts = moodPolicy.allowedEfforts.map { it.apiValue }
        
        // Deutsche Mood-Namen
        val moodNameGerman = when (moodPolicy.noteMood) {
            de.codequadrat.promptnote.domain.model.Mood.FOCUSED -> "fokussiert"
            de.codequadrat.promptnote.domain.model.Mood.CREATIVE -> "kreativ"
            de.codequadrat.promptnote.domain.model.Mood.STRESSED -> "gestresst"
            de.codequadrat.promptnote.domain.model.Mood.NEUTRAL -> "neutral"
        }
        
        val currentMoodGerman = when (moodPolicy.currentMood) {
            de.codequadrat.promptnote.domain.model.Mood.FOCUSED -> "fokussiert"
            de.codequadrat.promptnote.domain.model.Mood.CREATIVE -> "kreativ"
            de.codequadrat.promptnote.domain.model.Mood.STRESSED -> "gestresst"
            de.codequadrat.promptnote.domain.model.Mood.NEUTRAL -> "neutral"
        }
        
        return """
## ANFRAGE-PARAMETER
- notiz_stimmung: $moodNameGerman
- aktuelle_user_stimmung: $currentMoodGerman
- stress_budget: ${moodPolicy.stressBudget}
- erlaubter_aufwand: ${allowedEfforts.joinToString(", ")}
- bevorzugte_typen: ${finalPreferred.joinToString(", ").ifEmpty { "keine" }}
- zu_vermeidende_typen: ${finalAvoid.joinToString(", ").ifEmpty { "keine" }}

## ANONYMISIERTER NOTIZ-DIGEST
${buildDigestJson(digest)}

## AUFGABE
Generiere 2-3 umsetzbare Vorschlaege entsprechend der Mood-Policy fuer "$moodNameGerman" Stimmung.
Stelle sicher, dass die Aufwand-Level das stress_budget von ${moodPolicy.stressBudget} respektieren.
Fuege fuer jeden Vorschlag einen prompt_text hinzu, der mit einem LLM-Partner verwendet werden kann.

WICHTIG: Alle Texte muessen auf DEUTSCH sein!

Antworte nur mit validem JSON.
""".trimIndent()
    }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Erstellt JSON-Representation des Digests.
     */
    private fun buildDigestJson(digest: AnonymizedDigest): String {
        return """
{
  "titel": ${digest.anonymizedTitle?.let { "\"${escapeJson(it)}\"" } ?: "null"},
  "inhalt": "${escapeJson(digest.anonymizedBody.take(500))}",
  "kernpunkte": [${digest.keyPoints.take(5).joinToString(", ") { "\"${escapeJson(it)}\"" }}],
  "offene_punkte": [${digest.checklistItems.take(5).joinToString(", ") { "\"${escapeJson(it)}\"" }}],
  "tags": [${digest.tags.take(5).joinToString(", ") { "\"${escapeJson(it)}\"" }}],
  "hat_deadline": ${digest.hasDeadline},
  "wortanzahl": ${digest.wordCount},
  "stichpunkte_anzahl": ${digest.bulletCount}
}
""".trimIndent()
    }
    
    /**
     * Escaped spezielle JSON-Zeichen.
     */
    private fun escapeJson(text: String): String {
        return text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
    
    // =========================================================================
    // MARK: - Request Builder
    // =========================================================================
    
    /**
     * Erstellt einen vollstaendigen ChatCompletionRequest.
     *
     * @param digest Anonymisierter Notiz-Inhalt
     * @param moodPolicy Aktuelle Mood-Policy Parameter
     * @param model OpenAI Model (default aus BuildConfig)
     * @param preferredTypes Bevorzugte Typen aus Learning Loop
     * @param avoidTypes Zu vermeidende Typen aus Learning Loop
     */
    fun buildRequest(
        digest: AnonymizedDigest,
        moodPolicy: MoodPolicy,
        model: String,
        preferredTypes: List<SuggestionType> = emptyList(),
        avoidTypes: List<SuggestionType> = emptyList()
    ): ChatCompletionRequest {
        return ChatCompletionRequest(
            model = model,
            messages = listOf(
                ChatMessage.system(buildSystemPrompt()),
                ChatMessage.user(buildUserPrompt(digest, moodPolicy, preferredTypes, avoidTypes))
            ),
            temperature = getTemperatureForMood(moodPolicy.noteMood),
            maxTokens = 1500,
            responseFormat = ResponseFormat(type = "json_object")
        )
    }
    
    /**
     * Bestimmt die Temperature basierend auf Mood.
     * Kreativ = hoehere Temperature, Fokussiert = niedrigere.
     */
    private fun getTemperatureForMood(mood: de.codequadrat.promptnote.domain.model.Mood): Double {
        return when (mood) {
            de.codequadrat.promptnote.domain.model.Mood.CREATIVE -> 0.9
            de.codequadrat.promptnote.domain.model.Mood.STRESSED -> 0.7
            de.codequadrat.promptnote.domain.model.Mood.FOCUSED -> 0.5
            de.codequadrat.promptnote.domain.model.Mood.NEUTRAL -> 0.7
        }
    }
}
