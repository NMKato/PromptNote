/**
 * OpenAIRepository.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Repository fuer OpenAI API Kommunikation.
 * Abstrahiert API-Calls, parst Responses und behandelt Fehler.
 */

package de.codequadrat.promptnote.data.repository

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import de.codequadrat.promptnote.data.remote.api.ChatCompletionRequest
import de.codequadrat.promptnote.data.remote.api.OpenAIClient
import de.codequadrat.promptnote.data.remote.api.OpenAIErrorResponse
import de.codequadrat.promptnote.data.remote.api.PromptBuilder
import de.codequadrat.promptnote.data.remote.api.SuggestionResponse
import de.codequadrat.promptnote.domain.model.AnonymizedDigest
import de.codequadrat.promptnote.domain.model.MoodPolicy
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.domain.model.SuggestionEffort
import de.codequadrat.promptnote.domain.model.SuggestionStatus
import de.codequadrat.promptnote.domain.model.SuggestionType
import de.codequadrat.promptnote.utils.ApiKeyValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

// MARK: - Result Wrapper
/**
 * Sealed Class fuer API-Ergebnisse.
 */
sealed class OpenAIResult<out T> {
    data class Success<T>(val data: T) : OpenAIResult<T>()
    data class Error(val message: String, val code: String? = null) : OpenAIResult<Nothing>()
}

// MARK: - OpenAIRepository Interface
/**
 * Interface fuer OpenAI Repository.
 */
interface OpenAIRepository {
    
    /**
     * Generiert Suggestions fuer eine Notiz.
     *
     * @param noteId ID der Notiz
     * @param digest Anonymisierter Notiz-Inhalt
     * @param moodPolicy Aktuelle Mood-Policy
     * @param preferredTypes Bevorzugte Typen aus Learning Loop
     * @param avoidTypes Zu vermeidende Typen aus Learning Loop
     * @return Liste der generierten Suggestions oder Fehler
     */
    suspend fun generateSuggestions(
        noteId: Long,
        digest: AnonymizedDigest,
        moodPolicy: MoodPolicy,
        preferredTypes: List<SuggestionType> = emptyList(),
        avoidTypes: List<SuggestionType> = emptyList()
    ): OpenAIResult<List<Suggestion>>
    
    /**
     * Prueft ob der Service verfuegbar ist.
     */
    fun isAvailable(): Boolean
}

// MARK: - OpenAIRepositoryImpl
/**
 * Implementation des OpenAI Repositories.
 */
class OpenAIRepositoryImpl : OpenAIRepository {
    
    private val gson = Gson()
    
    // =========================================================================
    // MARK: - Generate Suggestions
    // =========================================================================
    
    override suspend fun generateSuggestions(
        noteId: Long,
        digest: AnonymizedDigest,
        moodPolicy: MoodPolicy,
        preferredTypes: List<SuggestionType>,
        avoidTypes: List<SuggestionType>
    ): OpenAIResult<List<Suggestion>> = withContext(Dispatchers.IO) {
        
        // Pruefe ob API verfuegbar
        if (!isAvailable()) {
            return@withContext OpenAIResult.Error(
                message = "OpenAI API ist nicht konfiguriert. Bitte API Key in local.properties eintragen.",
                code = "API_KEY_MISSING"
            )
        }
        
        // Pruefe ob Digest genuegend Inhalt hat
        if (!digest.hasSufficientContent) {
            return@withContext OpenAIResult.Error(
                message = "Notiz hat zu wenig Inhalt fuer Suggestions (min. 50 Zeichen oder 2 Bullets).",
                code = "INSUFFICIENT_CONTENT"
            )
        }
        
        try {
            // Erstelle Request
            val request = PromptBuilder.buildRequest(
                digest = digest,
                moodPolicy = moodPolicy,
                model = ApiKeyValidator.getModel(),
                preferredTypes = preferredTypes,
                avoidTypes = avoidTypes
            )
            
            // Sende Request
            val response = OpenAIClient.service.createChatCompletion(request)
            
            // Handle Response
            if (response.isSuccessful) {
                val body = response.body()
                val content = body?.firstContent
                
                if (content.isNullOrBlank()) {
                    return@withContext OpenAIResult.Error(
                        message = "Leere Antwort von OpenAI erhalten.",
                        code = "EMPTY_RESPONSE"
                    )
                }
                
                // Parse JSON Response
                val suggestionResponse = parseSuggestionResponse(content)
                    ?: return@withContext OpenAIResult.Error(
                        message = "Konnte Antwort nicht parsen.",
                        code = "PARSE_ERROR"
                    )
                
                // Konvertiere zu Domain Models
                val suggestions = suggestionResponse.suggestions.mapNotNull { data ->
                    convertToSuggestion(
                        noteId = noteId,
                        data = data,
                        moodPolicy = moodPolicy,
                        promptHash = generatePromptHash(request)
                    )
                }
                
                return@withContext OpenAIResult.Success(suggestions)
                
            } else {
                // Handle Error Response
                val errorBody = response.errorBody()?.string()
                val errorResponse = try {
                    gson.fromJson(errorBody, OpenAIErrorResponse::class.java)
                } catch (e: Exception) {
                    null
                }
                
                val errorMessage = errorResponse?.error?.message 
                    ?: "API Fehler: ${response.code()} ${response.message()}"
                val errorCode = errorResponse?.error?.code ?: response.code().toString()
                
                return@withContext OpenAIResult.Error(
                    message = errorMessage,
                    code = errorCode
                )
            }
            
        } catch (e: Exception) {
            return@withContext OpenAIResult.Error(
                message = "Netzwerkfehler: ${e.localizedMessage ?: "Unbekannter Fehler"}",
                code = "NETWORK_ERROR"
            )
        }
    }
    
    // =========================================================================
    // MARK: - Availability Check
    // =========================================================================
    
    override fun isAvailable(): Boolean {
        return OpenAIClient.isReady()
    }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Parst die JSON-Antwort zu SuggestionResponse.
     */
    private fun parseSuggestionResponse(json: String): SuggestionResponse? {
        return try {
            gson.fromJson(json, SuggestionResponse::class.java)
        } catch (e: JsonSyntaxException) {
            null
        }
    }
    
    /**
     * Konvertiert API-Daten zu Domain Model.
     */
    private fun convertToSuggestion(
        noteId: Long,
        data: de.codequadrat.promptnote.data.remote.api.SuggestionData,
        moodPolicy: MoodPolicy,
        promptHash: String
    ): Suggestion? {
        // Parse Type
        val type = SuggestionType.fromApiValue(data.type) ?: return null
        
        // Parse Effort
        val effort = SuggestionEffort.fromApiValue(data.effort) ?: SuggestionEffort.SMALL
        
        return Suggestion(
            noteId = noteId,
            type = type,
            title = data.title.take(50),
            suggestion = data.suggestion.take(200),
            why = data.why.take(200),
            effort = effort,
            nextStep = data.nextStep.take(200),
            promptText = data.promptText.take(Suggestion.MAX_PROMPT_LENGTH), // V2.1: 1200 Zeichen
            promptVersion = Suggestion.CURRENT_PROMPT_VERSION,
            promptHash = promptHash,
            status = SuggestionStatus.NEW,
            moodPolicyUsed = moodPolicy
        )
    }
    
    /**
     * Generiert einen Hash des Prompts fuer Learning Loop.
     */
    private fun generatePromptHash(request: ChatCompletionRequest): String {
        val content = request.messages.joinToString("|") { it.content }
        val bytes = MessageDigest.getInstance("MD5").digest(content.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(16)
    }
    
    // =========================================================================
    // MARK: - Companion Object
    // =========================================================================
    
    companion object {
        @Volatile
        private var INSTANCE: OpenAIRepositoryImpl? = null
        
        /**
         * Gibt die Singleton-Instanz zurueck.
         */
        fun getInstance(): OpenAIRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: OpenAIRepositoryImpl().also { INSTANCE = it }
            }
        }
    }
}
