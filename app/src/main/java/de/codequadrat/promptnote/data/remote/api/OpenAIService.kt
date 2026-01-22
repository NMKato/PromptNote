/**
 * OpenAIService.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Retrofit Interface fuer OpenAI Chat Completions API.
 * Definiert die HTTP-Endpoints fuer AI-Kommunikation.
 */

package de.codequadrat.promptnote.data.remote.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// MARK: - OpenAIService Interface
/**
 * Retrofit Service Interface fuer OpenAI API.
 *
 * Base URL: https://api.openai.com/v1
 * Authorization: Bearer Token (via Interceptor)
 */
interface OpenAIService {
    
    /**
     * Sendet eine Chat Completion Anfrage an OpenAI.
     *
     * Endpoint: POST /chat/completions
     * Content-Type: application/json
     * Authorization: Bearer {API_KEY}
     *
     * @param request Die Chat Completion Anfrage
     * @return Response mit der generierten Antwort
     */
    @POST("chat/completions")
    suspend fun createChatCompletion(
        @Body request: ChatCompletionRequest
    ): Response<ChatCompletionResponse>
}
