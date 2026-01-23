/**
 * PromptBuilder.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 * Updated: 22.01.26 - V2.1 Tiefere Prompts mit Mini-Plan und Inspiration
 *
 * Beschreibung: Builder fuer OpenAI System- und User-Prompts.
 * Implementiert die Mood-Policy und generiert strukturierte Prompts.
 * 
 * V2.1 Features:
 * - Mini-Plan mit 3 Schritten
 * - Low-Effort Alternative
 * - Risiko + Gegenmaßnahme
 * - Inspiration/Bonus-Idee
 * - Kontext-Felder (desired_outcome, context_type, urgency)
 */

package de.codequadrat.promptnote.data.remote.api

import de.codequadrat.promptnote.domain.model.AnonymizedDigest
import de.codequadrat.promptnote.domain.model.MoodPolicy
import de.codequadrat.promptnote.domain.model.SuggestionType

// MARK: - PromptBuilder
/**
 * Builder fuer OpenAI Prompts V2.1.
 *
 * Erstellt strukturierte Prompts mit:
 * - Mood-Policy Integration
 * - Mini-Plan (3 Schritte)
 * - Low-Effort Alternative
 * - Risiko-Analyse
 * - Inspiration/Bonus
 */
object PromptBuilder {
    
    // =========================================================================
    // MARK: - Constants
    // =========================================================================
    
    /**
     * Aktuelle Prompt-Version fuer Tracking.
     */
    const val PROMPT_VERSION = "2.1"
    
    /**
     * Maximale Länge des generierten prompt_text.
     */
    const val MAX_PROMPT_TEXT_LENGTH = 1200
    
    // =========================================================================
    // MARK: - System Prompt V2.1 (DEUTSCH)
    // =========================================================================
    
    /**
     * Erstellt den System Prompt mit allen Regeln.
     * V2.1: Tiefere Struktur mit Mini-Plan und Inspiration.
     */
    fun buildSystemPrompt(): String {
        return """
Du bist mein Implementation-Partner "PromptNote AI". Antworte präzise, praxisnah, ohne Floskeln.
Erfinde nichts - nutze NUR den anonymisierten Digest. Beachte Mood-Policy strikt.

## SPRACHE
- Antworte IMMER auf DEUTSCH
- Alle Texte müssen auf Deutsch sein
- Keine englischen Begriffe

## MOOD-POLICY (kompakt)

### GESTRESST (stressed):
- Ziel: Entlasten, kreativ-leicht, schnelle Wins
- Ton: beruhigend, ermutigend
- Aufwand: NUR S oder M
- Bevorzuge: low_effort_win, creative_twist
- Vermeide: komplexe Planung, große Umstrukturierungen

### FOKUSSIERT (focused):
- Ziel: Struktur, Deep Work, Fortschritt
- Ton: direkt, klar, professionell
- Aufwand: S, M, L erlaubt
- Bevorzuge: plan_steps, split_task
- Erlaube: anspruchsvollere Aufgaben

### KREATIV (creative):
- Ziel: 2 Varianten + 1 konkreter Startschritt
- Ton: inspirierend, offen
- Aufwand: S, M erlaubt
- Bevorzuge: creative_twist, template_apply
- Bonus: unerwartete Perspektiven

### NEUTRAL:
- Ziel: Ordnen, abschließen, next best action
- Ton: sachlich, hilfreich
- Aufwand: S, M erlaubt
- Bevorzuge: low_effort_win, split_task

## AUFWAND nach stress_budget
- 0-33: NUR S (max 10-15 Min)
- 34-66: S, M (max 30 Min)
- 67-100: S, M, L (max 60 Min)

## VORSCHLAG-TYPEN
- low_effort_win: Schneller Erfolg (<10 Min)
- split_task: Große Aufgabe aufteilen
- plan_steps: Konkrete Schritte definieren
- creative_twist: Neue Perspektive
- template_apply: Bewährtes Muster nutzen
- ask_clarifying_question: Klärende Frage

## AUSGABE-FORMAT (striktes JSON)

```json
{
  "suggestions": [
    {
      "type": "low_effort_win|split_task|plan_steps|creative_twist|template_apply|ask_clarifying_question",
      "title": "<=6 Wörter",
      "suggestion": "<=1 Satz Kernaussage",
      "why": "<=1 Satz Begründung",
      "effort": "S|M|L",
      "next_step": "1 konkreter erster Schritt",
      "prompt_text": "Strukturierter LLM-Prompt (siehe PROMPT_TEXT Regeln)"
    }
  ],
  "one_question_if_needed": "1 kurze Frage oder leerer String"
}
```

## PROMPT_TEXT Regeln (V2.1 - das Herzstück!)

Der prompt_text ist ein vollständiger, kopierbarer Prompt für ein LLM.
Er muss so geschrieben sein, dass man ihn direkt in ChatGPT/Claude einfügen kann.

### Struktur des prompt_text:

```
Du bist mein [ROLLE]-Partner für [KONTEXT].

AUSGANGSLAGE:
[1-2 Sätze aus dem Digest, anonymisiert]

ZIEL:
[Gewünschtes Ergebnis in 1 Satz]

MINI-PLAN (3 Schritte):
1. [Erster konkreter Schritt]
2. [Zweiter Schritt]
3. [Dritter Schritt]

LOW-EFFORT ALTERNATIVE:
Falls wenig Zeit: [1 Satz mit Minimal-Version]

MÖGLICHES RISIKO:
[1 Risiko] → Gegenmaßnahme: [1 Lösung]

BONUS-IDEE:
[1 inspirierende Erweiterung oder Alternative]

Bitte starte mit Schritt 1 und frage nach, wenn etwas unklar ist.
```

### prompt_text Qualitätskriterien:
- Max 1200 Zeichen
- Sofort nutzbar (Copy-Paste ready)
- KEINE persönlichen Daten (nutze Platzhalter wie [PROJEKT], [PERSON])
- Mood-angepasster Ton
- Enthält: Kontext, Ziel, 3 Schritte, Alternative, Risiko, Bonus
- Endet mit klarer Handlungsaufforderung

## WICHTIG
- Generiere 2-3 Vorschläge pro Anfrage
- Jeder prompt_text muss die V2.1 Struktur haben
- Halte dich strikt an die Mood-Policy
- Sei prägnant aber substanziell
- ALLE TEXTE AUF DEUTSCH!
""".trimIndent()
    }
    
    // =========================================================================
    // MARK: - User Prompt V2.1
    // =========================================================================
    
    /**
     * Erstellt den User Prompt mit Digest und Mood-Policy.
     * V2.1: Erweiterte Kontext-Felder.
     */
    fun buildUserPrompt(
        digest: AnonymizedDigest,
        moodPolicy: MoodPolicy,
        preferredTypes: List<SuggestionType> = emptyList(),
        avoidTypes: List<SuggestionType> = emptyList()
    ): String {
        // Kombiniere Policy-basierte und Learning-basierte Präferenzen
        val finalPreferred = (moodPolicy.preferredTypes + preferredTypes)
            .distinct()
            .map { it.apiValue }
        
        val finalAvoid = (moodPolicy.avoidTypes + avoidTypes)
            .distinct()
            .map { it.apiValue }
        
        val allowedEfforts = moodPolicy.allowedEfforts.map { it.apiValue }
        
        // Deutsche Mood-Namen
        val moodNameGerman = getMoodNameGerman(moodPolicy.noteMood)
        val currentMoodGerman = getMoodNameGerman(moodPolicy.currentMood)
        
        // Timebox basierend auf Mood
        val timeboxMin = getTimeboxForMood(moodPolicy.noteMood, moodPolicy.stressBudget)
        
        // Kontext-Typ aus Digest ableiten
        val contextType = deriveContextType(digest)
        
        // Urgency aus Digest ableiten
        val urgency = deriveUrgency(digest)
        
        return """
## ANFRAGE-PARAMETER

```json
{
  "note_mood": "$moodNameGerman",
  "current_mood": "$currentMoodGerman",
  "stress_budget": ${moodPolicy.stressBudget},
  "constraints": {
    "timebox_min": $timeboxMin,
    "effort_cap": "${allowedEfforts.maxOrNull() ?: "M"}",
    "preferred_types": [${finalPreferred.joinToString(", ") { "\"$it\"" }}],
    "avoid_types": [${finalAvoid.joinToString(", ") { "\"$it\"" }}]
  },
  "context": {
    "context_type": "$contextType",
    "urgency": "$urgency",
    "has_deadline": ${digest.hasDeadline}
  }
}
```

## ANONYMISIERTER NOTIZ-DIGEST

```json
${buildDigestJson(digest)}
```

## AUFGABE

Generiere 2-3 umsetzbare Vorschläge für die Stimmung "$moodNameGerman".

Für JEDEN Vorschlag:
1. Erstelle einen strukturierten prompt_text nach V2.1 Schema
2. Der prompt_text muss enthalten: Mini-Plan (3 Schritte), Low-Effort Alternative, Risiko+Gegenmaßnahme, Bonus-Idee
3. Respektiere stress_budget von ${moodPolicy.stressBudget} (max Aufwand: ${allowedEfforts.maxOrNull() ?: "M"})
4. Timebox: max $timeboxMin Minuten pro Vorschlag

WICHTIG:
- prompt_text muss Copy-Paste-ready sein für ein LLM
- Keine persönlichen Daten im prompt_text
- Alle Texte auf DEUTSCH
- Antworte nur mit validem JSON
""".trimIndent()
    }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Gibt den deutschen Mood-Namen zurück.
     */
    private fun getMoodNameGerman(mood: de.codequadrat.promptnote.domain.model.Mood): String {
        return when (mood) {
            de.codequadrat.promptnote.domain.model.Mood.FOCUSED -> "fokussiert"
            de.codequadrat.promptnote.domain.model.Mood.CREATIVE -> "kreativ"
            de.codequadrat.promptnote.domain.model.Mood.STRESSED -> "gestresst"
            de.codequadrat.promptnote.domain.model.Mood.NEUTRAL -> "neutral"
        }
    }
    
    /**
     * Bestimmt die Timebox basierend auf Mood und Stress-Budget.
     */
    private fun getTimeboxForMood(
        mood: de.codequadrat.promptnote.domain.model.Mood,
        stressBudget: Int
    ): Int {
        val basetime = when (mood) {
            de.codequadrat.promptnote.domain.model.Mood.STRESSED -> 15
            de.codequadrat.promptnote.domain.model.Mood.CREATIVE -> 30
            de.codequadrat.promptnote.domain.model.Mood.FOCUSED -> 45
            de.codequadrat.promptnote.domain.model.Mood.NEUTRAL -> 20
        }
        
        // Anpassen basierend auf stress_budget
        return when {
            stressBudget < 34 -> (basetime * 0.6).toInt().coerceAtLeast(10)
            stressBudget < 67 -> basetime
            else -> (basetime * 1.3).toInt().coerceAtMost(60)
        }
    }
    
    /**
     * Leitet den Kontext-Typ aus dem Digest ab.
     */
    private fun deriveContextType(digest: AnonymizedDigest): String {
        val content = (digest.anonymizedTitle ?: "") + " " + digest.anonymizedBody
        val contentLower = content.lowercase()
        
        return when {
            // Arbeit/Projekt
            contentLower.containsAny(listOf(
                "projekt", "meeting", "deadline", "team", "chef", "kollege",
                "präsentation", "bericht", "kunde", "firma", "arbeit", "job",
                "task", "sprint", "release", "feature", "bug", "code"
            )) -> "work"
            
            // Gesundheit
            contentLower.containsAny(listOf(
                "arzt", "gesundheit", "sport", "fitness", "ernährung", "schlaf",
                "meditation", "stress", "therapie", "termin arzt"
            )) -> "health"
            
            // Finanzen
            contentLower.containsAny(listOf(
                "geld", "budget", "rechnung", "steuer", "gehalt", "sparen",
                "investition", "konto", "zahlung", "kosten"
            )) -> "finance"
            
            // Privat
            contentLower.containsAny(listOf(
                "familie", "freund", "geburtstag", "urlaub", "hobby",
                "einkaufen", "haushalt", "wohnung", "geschenk"
            )) -> "private"
            
            // Default
            else -> "general"
        }
    }
    
    /**
     * Leitet die Urgency aus dem Digest ab.
     */
    private fun deriveUrgency(digest: AnonymizedDigest): String {
        val content = (digest.anonymizedTitle ?: "") + " " + digest.anonymizedBody
        val contentLower = content.lowercase()
        
        return when {
            // Hohe Dringlichkeit
            contentLower.containsAny(listOf(
                "dringend", "sofort", "heute", "asap", "kritisch", "notfall",
                "deadline heute", "muss heute"
            )) -> "high"
            
            // Mittlere Dringlichkeit
            contentLower.containsAny(listOf(
                "diese woche", "bald", "wichtig", "morgen", "zeitnah"
            )) -> "medium"
            digest.hasDeadline -> "medium"
            
            // Niedrige Dringlichkeit
            contentLower.containsAny(listOf(
                "irgendwann", "später", "wenn zeit", "optional", "nice to have"
            )) -> "low"
            
            // Default
            else -> "none"
        }
    }
    
    /**
     * Extension Function für String-Listen-Check.
     */
    private fun String.containsAny(keywords: List<String>): Boolean {
        return keywords.any { this.contains(it) }
    }
    
    /**
     * Erstellt JSON-Representation des Digests.
     */
    private fun buildDigestJson(digest: AnonymizedDigest): String {
        return """
{
  "titel": ${digest.anonymizedTitle?.let { "\"${escapeJson(it)}\"" } ?: "null"},
  "inhalt": "${escapeJson(digest.anonymizedBody.take(600))}",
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
     * Erstellt einen vollständigen ChatCompletionRequest.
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
            maxTokens = 2000, // Erhöht für V2.1 längere prompt_texts
            responseFormat = ResponseFormat(type = "json_object")
        )
    }
    
    /**
     * Bestimmt die Temperature basierend auf Mood.
     */
    private fun getTemperatureForMood(mood: de.codequadrat.promptnote.domain.model.Mood): Double {
        return when (mood) {
            de.codequadrat.promptnote.domain.model.Mood.CREATIVE -> 0.85
            de.codequadrat.promptnote.domain.model.Mood.STRESSED -> 0.65
            de.codequadrat.promptnote.domain.model.Mood.FOCUSED -> 0.5
            de.codequadrat.promptnote.domain.model.Mood.NEUTRAL -> 0.7
        }
    }
}
