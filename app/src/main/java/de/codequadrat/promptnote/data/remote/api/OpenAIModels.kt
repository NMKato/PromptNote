/**
 * OpenAIModels.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Request/Response DTOs fuer OpenAI Chat Completions API.
 * Verwendet Gson fuer JSON Serialization.
 * 
 * API Dokumentation: https://platform.openai.com/docs/api-reference/chat
 */

package de.codequadrat.promptnote.data.remote.api

import com.google.gson.annotations.SerializedName

// =============================================================================
// MARK: - Request Models
// =============================================================================

/**
 * Request fuer OpenAI Chat Completions API.
 *
 * @property model Das zu verwendende Model (z.B. "gpt-4o")
 * @property messages Liste der Chat-Nachrichten
 * @property temperature Kreativitaet (0.0 = deterministisch, 2.0 = sehr kreativ)
 * @property maxTokens Maximale Anzahl Tokens in der Antwort
 * @property responseFormat Format der Antwort (optional JSON)
 */
data class ChatCompletionRequest(
    @SerializedName("model")
    val model: String,
    
    @SerializedName("messages")
    val messages: List<ChatMessage>,
    
    @SerializedName("temperature")
    val temperature: Double = 0.7,
    
    @SerializedName("max_tokens")
    val maxTokens: Int = 1000,
    
    @SerializedName("response_format")
    val responseFormat: ResponseFormat? = null
)

/**
 * Eine einzelne Chat-Nachricht.
 *
 * @property role Rolle des Senders (system, user, assistant)
 * @property content Inhalt der Nachricht
 */
data class ChatMessage(
    @SerializedName("role")
    val role: String,
    
    @SerializedName("content")
    val content: String
) {
    companion object {
        // MARK: - Role Constants
        const val ROLE_SYSTEM = "system"
        const val ROLE_USER = "user"
        const val ROLE_ASSISTANT = "assistant"
        
        /**
         * Erstellt eine System-Nachricht.
         */
        fun system(content: String): ChatMessage {
            return ChatMessage(role = ROLE_SYSTEM, content = content)
        }
        
        /**
         * Erstellt eine User-Nachricht.
         */
        fun user(content: String): ChatMessage {
            return ChatMessage(role = ROLE_USER, content = content)
        }
        
        /**
         * Erstellt eine Assistant-Nachricht.
         */
        fun assistant(content: String): ChatMessage {
            return ChatMessage(role = ROLE_ASSISTANT, content = content)
        }
    }
}

/**
 * Format der API-Antwort.
 * Fuer strukturierte JSON-Antworten.
 */
data class ResponseFormat(
    @SerializedName("type")
    val type: String = "json_object"
)

// =============================================================================
// MARK: - Response Models
// =============================================================================

/**
 * Response von OpenAI Chat Completions API.
 *
 * @property id Eindeutige ID der Completion
 * @property objectType Typ des Objekts (immer "chat.completion")
 * @property created Unix Timestamp der Erstellung
 * @property model Verwendetes Model
 * @property choices Liste der generierten Antworten
 * @property usage Token-Verbrauch
 */
data class ChatCompletionResponse(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("object")
    val objectType: String,
    
    @SerializedName("created")
    val created: Long,
    
    @SerializedName("model")
    val model: String,
    
    @SerializedName("choices")
    val choices: List<Choice>,
    
    @SerializedName("usage")
    val usage: Usage?
) {
    /**
     * Gibt den Inhalt der ersten Antwort zurueck.
     */
    val firstContent: String?
        get() = choices.firstOrNull()?.message?.content
}

/**
 * Eine einzelne Antwort-Option.
 *
 * @property index Index der Antwort
 * @property message Die generierte Nachricht
 * @property finishReason Grund fuer das Ende der Generierung
 */
data class Choice(
    @SerializedName("index")
    val index: Int,
    
    @SerializedName("message")
    val message: ChatMessage,
    
    @SerializedName("finish_reason")
    val finishReason: String?
)

/**
 * Token-Verbrauch der Anfrage.
 *
 * @property promptTokens Tokens im Prompt
 * @property completionTokens Tokens in der Antwort
 * @property totalTokens Gesamte Tokens
 */
data class Usage(
    @SerializedName("prompt_tokens")
    val promptTokens: Int,
    
    @SerializedName("completion_tokens")
    val completionTokens: Int,
    
    @SerializedName("total_tokens")
    val totalTokens: Int
)

// =============================================================================
// MARK: - Error Models
// =============================================================================

/**
 * Fehler-Response von OpenAI API.
 */
data class OpenAIErrorResponse(
    @SerializedName("error")
    val error: OpenAIError?
)

/**
 * Details eines API-Fehlers.
 *
 * @property message Fehlermeldung
 * @property type Fehlertyp
 * @property param Betroffener Parameter (optional)
 * @property code Fehlercode (optional)
 */
data class OpenAIError(
    @SerializedName("message")
    val message: String,
    
    @SerializedName("type")
    val type: String,
    
    @SerializedName("param")
    val param: String?,
    
    @SerializedName("code")
    val code: String?
)

// =============================================================================
// MARK: - PromptNote Specific Models
// =============================================================================

/**
 * PromptNote-spezifische Suggestion-Anfrage.
 * Wird in den User-Prompt eingebettet.
 *
 * @property noteMood Mood der Notiz
 * @property currentMood Aktueller User-Mood
 * @property stressBudget Stress-Budget (0-100)
 * @property preferredTypes Bevorzugte Suggestion-Typen
 * @property avoidTypes Zu vermeidende Typen
 * @property anonymizedDigest Anonymisierter Notiz-Inhalt
 */
data class SuggestionRequest(
    @SerializedName("note_mood")
    val noteMood: String,
    
    @SerializedName("current_mood")
    val currentMood: String,
    
    @SerializedName("stress_budget")
    val stressBudget: Int,
    
    @SerializedName("preferred_types")
    val preferredTypes: List<String>,
    
    @SerializedName("avoid_types")
    val avoidTypes: List<String>,
    
    @SerializedName("digest")
    val anonymizedDigest: DigestData
)

/**
 * Anonymisierter Digest fuer API-Request.
 */
data class DigestData(
    @SerializedName("title")
    val title: String?,
    
    @SerializedName("content")
    val content: String,
    
    @SerializedName("key_points")
    val keyPoints: List<String>,
    
    @SerializedName("open_items")
    val openItems: List<String>,
    
    @SerializedName("tags")
    val tags: List<String>,
    
    @SerializedName("has_deadline")
    val hasDeadline: Boolean,
    
    @SerializedName("word_count")
    val wordCount: Int,
    
    @SerializedName("bullet_count")
    val bulletCount: Int
)

/**
 * PromptNote-spezifische Suggestion-Antwort.
 * Wird aus der JSON-Antwort geparst.
 *
 * @property suggestions Liste der generierten Suggestions
 * @property oneQuestionIfNeeded Optionale Rueckfrage bei unklarem Kontext
 */
data class SuggestionResponse(
    @SerializedName("suggestions")
    val suggestions: List<SuggestionData>,
    
    @SerializedName("one_question_if_needed")
    val oneQuestionIfNeeded: String?
)

/**
 * Eine einzelne Suggestion aus der API-Antwort.
 */
data class SuggestionData(
    @SerializedName("type")
    val type: String,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("suggestion")
    val suggestion: String,
    
    @SerializedName("why")
    val why: String,
    
    @SerializedName("effort")
    val effort: String,
    
    @SerializedName("next_step")
    val nextStep: String,
    
    @SerializedName("prompt_text")
    val promptText: String
)
