/**
 * OpenAIClient.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Singleton Client fuer OpenAI API.
 * Konfiguriert Retrofit mit OkHttp, Logging und Auth-Interceptor.
 */

package de.codequadrat.promptnote.data.remote.api

import de.codequadrat.promptnote.BuildConfig
import de.codequadrat.promptnote.utils.ApiKeyValidator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// MARK: - OpenAIClient Singleton
/**
 * Singleton Client fuer OpenAI API Kommunikation.
 *
 * Features:
 * - Automatische Authorization Header Injection
 * - HTTP Logging im Debug-Modus
 * - Timeout-Konfiguration (30 Sekunden)
 * - Fehlerbehandlung
 */
object OpenAIClient {
    
    // =========================================================================
    // MARK: - Constants
    // =========================================================================
    
    /**
     * Timeout fuer API-Calls in Sekunden.
     * OpenAI kann bei komplexen Anfragen etwas laenger brauchen.
     */
    private const val TIMEOUT_SECONDS = 60L
    
    // =========================================================================
    // MARK: - Lazy Initialization
    // =========================================================================
    
    /**
     * OkHttp Client mit Interceptors.
     */
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }
    
    /**
     * Retrofit Instance.
     */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(ApiKeyValidator.getBaseUrl() + "/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * OpenAI Service Instance.
     */
    val service: OpenAIService by lazy {
        retrofit.create(OpenAIService::class.java)
    }
    
    // =========================================================================
    // MARK: - Interceptors
    // =========================================================================
    
    /**
     * Interceptor fuer Authorization Header.
     * Fuegt automatisch den Bearer Token zu jeder Anfrage hinzu.
     */
    private val authInterceptor: Interceptor
        get() = Interceptor { chain ->
            val apiKey = ApiKeyValidator.getApiKeyOrNull()
            
            val request = chain.request().newBuilder()
                .apply {
                    if (apiKey != null) {
                        addHeader("Authorization", "Bearer $apiKey")
                    }
                    addHeader("Content-Type", "application/json")
                }
                .build()
            
            chain.proceed(request)
        }
    
    /**
     * Interceptor fuer HTTP Logging.
     * Nur aktiv im Debug-Modus.
     */
    private val loggingInterceptor: HttpLoggingInterceptor
        get() = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG_MODE) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Prueft ob der Client einsatzbereit ist.
     */
    fun isReady(): Boolean {
        return ApiKeyValidator.isUsable
    }
    
    /**
     * Gibt Status-Informationen zurueck.
     */
    fun getStatusInfo(): String {
        return buildString {
            appendLine("=== OpenAI Client Status ===")
            appendLine("Ready: ${isReady()}")
            appendLine("Base URL: ${ApiKeyValidator.getBaseUrl()}")
            appendLine("Model: ${ApiKeyValidator.getModel()}")
            appendLine("API Key: ${ApiKeyValidator.getMaskedKey()}")
            appendLine("Timeout: ${TIMEOUT_SECONDS}s")
            appendLine("============================")
        }
    }
}
