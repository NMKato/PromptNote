/**
 * ApiKeyValidator.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Utility zur Validierung des OpenAI API Keys.
 * Prueft ob der Key konfiguriert und gueltig formatiert ist.
 */

package de.codequadrat.promptnote.utils

import de.codequadrat.promptnote.BuildConfig

// MARK: - ApiKeyValidator
/**
 * Validiert den OpenAI API Key aus BuildConfig.
 */
object ApiKeyValidator {
    
    // =========================================================================
    // MARK: - Constants
    // =========================================================================
    
    /**
     * Prefix fuer OpenAI API Keys.
     */
    private const val OPENAI_KEY_PREFIX = "sk-"
    
    /**
     * Minimale Laenge eines gueltigen API Keys.
     */
    private const val MIN_KEY_LENGTH = 20
    
    /**
     * Platzhalter-Werte die auf fehlende Konfiguration hinweisen.
     */
    private val PLACEHOLDER_VALUES = listOf(
        "",
        "YOUR_API_KEY_HERE",
        "sk-DEIN_API_KEY_HIER_EINTRAGEN",
        "sk-xxx",
        "sk-your-api-key"
    )
    
    // =========================================================================
    // MARK: - Validation
    // =========================================================================
    
    /**
     * Prueft ob der API Key konfiguriert ist.
     */
    val isConfigured: Boolean
        get() {
            val key = BuildConfig.OPENAI_API_KEY
            return key.isNotBlank() && key !in PLACEHOLDER_VALUES
        }
    
    /**
     * Prueft ob der API Key ein gueltiges Format hat.
     */
    val isValidFormat: Boolean
        get() {
            val key = BuildConfig.OPENAI_API_KEY
            return key.startsWith(OPENAI_KEY_PREFIX) && key.length >= MIN_KEY_LENGTH
        }
    
    /**
     * Prueft ob der API Key verwendbar ist (konfiguriert + gueltiges Format).
     */
    val isUsable: Boolean
        get() = isConfigured && isValidFormat
    
    /**
     * Gibt den API Key zurueck (nur wenn gueltig).
     * @throws ApiKeyNotConfiguredException wenn Key nicht konfiguriert
     */
    fun getApiKey(): String {
        if (!isConfigured) {
            throw ApiKeyNotConfiguredException(
                "OpenAI API Key ist nicht konfiguriert. " +
                "Bitte in local.properties eintragen: OPENAI_API_KEY=sk-..."
            )
        }
        if (!isValidFormat) {
            throw ApiKeyInvalidFormatException(
                "OpenAI API Key hat ein ungueltiges Format. " +
                "Der Key muss mit 'sk-' beginnen."
            )
        }
        return BuildConfig.OPENAI_API_KEY
    }
    
    /**
     * Gibt den API Key zurueck oder null wenn nicht gueltig.
     */
    fun getApiKeyOrNull(): String? {
        return if (isUsable) BuildConfig.OPENAI_API_KEY else null
    }
    
    /**
     * Gibt eine maskierte Version des Keys zurueck (fuer Logging).
     * z.B. "sk-...abc123"
     */
    fun getMaskedKey(): String {
        val key = BuildConfig.OPENAI_API_KEY
        return when {
            key.isBlank() -> "[nicht konfiguriert]"
            key in PLACEHOLDER_VALUES -> "[Platzhalter]"
            key.length < 10 -> "[ungueltig]"
            else -> "${key.take(4)}...${key.takeLast(6)}"
        }
    }
    
    /**
     * Gibt das konfigurierte Model zurueck.
     */
    fun getModel(): String {
        return BuildConfig.OPENAI_MODEL.ifBlank { "gpt-4o" }
    }
    
    /**
     * Gibt die Base URL zurueck.
     */
    fun getBaseUrl(): String {
        return BuildConfig.OPENAI_BASE_URL.ifBlank { "https://api.openai.com/v1" }
    }
    
    // =========================================================================
    // MARK: - Status Info
    // =========================================================================
    
    /**
     * Gibt einen Status-String fuer Debugging zurueck.
     */
    fun getStatusInfo(): String {
        return buildString {
            appendLine("=== OpenAI API Configuration ===")
            appendLine("Key configured: $isConfigured")
            appendLine("Key format valid: $isValidFormat")
            appendLine("Key usable: $isUsable")
            appendLine("Masked key: ${getMaskedKey()}")
            appendLine("Model: ${getModel()}")
            appendLine("Base URL: ${getBaseUrl()}")
            appendLine("================================")
        }
    }
}

// MARK: - Exceptions

/**
 * Exception wenn API Key nicht konfiguriert ist.
 */
class ApiKeyNotConfiguredException(message: String) : Exception(message)

/**
 * Exception wenn API Key ungueltiges Format hat.
 */
class ApiKeyInvalidFormatException(message: String) : Exception(message)
