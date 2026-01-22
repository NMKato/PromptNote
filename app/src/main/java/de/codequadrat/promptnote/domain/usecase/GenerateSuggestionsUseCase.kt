/**
 * GenerateSuggestionsUseCase.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Haupt-Use-Case fuer AI Suggestion-Generierung.
 * Orchestriert den gesamten Flow:
 * 1. Anonymisierung der Notiz
 * 2. Laden von Learning Preferences
 * 3. API-Call zu OpenAI
 * 4. Speicherung der Suggestions
 * 5. Update des Request-Status
 */

package de.codequadrat.promptnote.domain.usecase

import android.content.Context
import de.codequadrat.promptnote.data.local.database.LearningWeightsDao
import de.codequadrat.promptnote.data.local.database.PIIMapDao
import de.codequadrat.promptnote.data.local.database.SuggestionDao
import de.codequadrat.promptnote.data.local.database.SuggestionEntity
import de.codequadrat.promptnote.data.local.database.SuggestionRequestDao
import de.codequadrat.promptnote.data.repository.OpenAIRepository
import de.codequadrat.promptnote.data.repository.OpenAIRepositoryImpl
import de.codequadrat.promptnote.data.repository.OpenAIResult
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.MoodPolicy
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.domain.model.SuggestionType

// MARK: - GenerateSuggestionsResult
/**
 * Ergebnis der Suggestion-Generierung.
 */
sealed class GenerateSuggestionsResult {
    /**
     * Erfolgreiche Generierung.
     *
     * @property suggestions Liste der generierten Suggestions
     * @property piiCount Anzahl anonymisierter PII-Elemente
     */
    data class Success(
        val suggestions: List<Suggestion>,
        val piiCount: Int
    ) : GenerateSuggestionsResult()
    
    /**
     * Fehler bei der Generierung.
     */
    data class Error(
        val message: String,
        val code: String? = null
    ) : GenerateSuggestionsResult()
    
    /**
     * Notiz hat zu wenig Inhalt.
     */
    data object InsufficientContent : GenerateSuggestionsResult()
    
    /**
     * API ist nicht verfuegbar (kein API Key).
     */
    data object ApiNotAvailable : GenerateSuggestionsResult()
    
    /**
     * Anti-Spam: Zu viele Suggestions heute.
     */
    data object RateLimited : GenerateSuggestionsResult()
}

// MARK: - GenerateSuggestionsUseCase
/**
 * Use Case fuer die Generierung von AI Suggestions.
 *
 * @property context Application Context
 * @property suggestionDao DAO fuer Suggestions
 * @property piiMapDao DAO fuer PII-Mappings
 * @property learningWeightsDao DAO fuer Learning Weights
 * @property suggestionRequestDao DAO fuer Request Tracking
 * @property openAIRepository Repository fuer OpenAI API
 */
class GenerateSuggestionsUseCase(
    private val context: Context,
    private val suggestionDao: SuggestionDao,
    private val piiMapDao: PIIMapDao,
    private val learningWeightsDao: LearningWeightsDao,
    private val suggestionRequestDao: SuggestionRequestDao? = null,
    private val openAIRepository: OpenAIRepository = OpenAIRepositoryImpl.getInstance()
) {
    
    // =========================================================================
    // MARK: - Constants
    // =========================================================================
    
    companion object {
        /**
         * Maximale Suggestions pro Notiz pro Tag.
         */
        const val MAX_SUGGESTIONS_PER_NOTE_PER_DAY = 3
        
        /**
         * Tage nach denen ein Suggestion-Typ wiederholt werden darf.
         */
        const val SUGGESTION_TYPE_COOLDOWN_DAYS = 7
    }
    
    // =========================================================================
    // MARK: - Execute
    // =========================================================================
    
    /**
     * Generiert Suggestions fuer eine Notiz.
     *
     * @param note Die Notiz fuer die Suggestions generiert werden sollen
     * @param currentMood Aktueller User-Mood
     * @param openTaskCount Anzahl offener Tasks (fuer Stress-Budget)
     * @param requestId Optional: ID des Suggestion-Requests fuer Tracking
     * @return GenerateSuggestionsResult mit Suggestions oder Fehler
     */
    suspend fun execute(
        note: Note,
        currentMood: Mood,
        openTaskCount: Int = 0,
        requestId: Long? = null
    ): GenerateSuggestionsResult {
        
        // Pruefe API Verfuegbarkeit
        if (!openAIRepository.isAvailable()) {
            return GenerateSuggestionsResult.ApiNotAvailable
        }
        
        // Anti-Spam Check
        val todayStart = getTodayStartTimestamp()
        val todayCount = suggestionDao.countTodayForNote(note.id, todayStart)
        if (todayCount >= MAX_SUGGESTIONS_PER_NOTE_PER_DAY) {
            return GenerateSuggestionsResult.RateLimited
        }
        
        // Update Request Status: Running
        requestId?.let { 
            suggestionRequestDao?.markAsRunning(it) 
        }
        
        try {
            // 1. Anonymisiere Notiz
            val anonymizeUseCase = AnonymizeNoteUseCase(context, piiMapDao)
            val anonymizeResult = anonymizeUseCase.execute(note)
            
            when (anonymizeResult) {
                is AnonymizeNoteResult.InsufficientContent -> {
                    requestId?.let { 
                        suggestionRequestDao?.markAsFailed(it, "Insufficient content") 
                    }
                    return GenerateSuggestionsResult.InsufficientContent
                }
                is AnonymizeNoteResult.Error -> {
                    requestId?.let { 
                        suggestionRequestDao?.markAsFailed(it, anonymizeResult.message) 
                    }
                    return GenerateSuggestionsResult.Error(anonymizeResult.message)
                }
                is AnonymizeNoteResult.Success -> {
                    // Weiter mit Digest
                }
            }
            
            val digest = (anonymizeResult as AnonymizeNoteResult.Success).digest
            val piiCount = anonymizeResult.piiCount
            
            // 2. Erstelle MoodPolicy
            val moodPolicy = MoodPolicy(
                noteMood = note.mood,
                currentMood = currentMood,
                stressBudget = MoodPolicy.calculateStressBudget(currentMood, openTaskCount)
            )
            
            // 3. Lade Learning Preferences
            val (preferredTypes, avoidTypes) = loadLearningPreferences(note.mood)
            
            // 4. Hole kuerzlich verwendete Typen (Anti-Repetition)
            val cooldownTimestamp = System.currentTimeMillis() - 
                (SUGGESTION_TYPE_COOLDOWN_DAYS * 24 * 60 * 60 * 1000L)
            val recentTypes = suggestionDao.getRecentTypesForNote(note.id, cooldownTimestamp)
            
            // Fuege kuerzlich verwendete Typen zu avoid hinzu
            val recentTypeEnums = recentTypes.mapNotNull { SuggestionType.fromApiValue(it) }
            val finalAvoidTypes = (avoidTypes + recentTypeEnums).distinct()
            
            // 5. API Call
            val apiResult = openAIRepository.generateSuggestions(
                noteId = note.id,
                digest = digest,
                moodPolicy = moodPolicy,
                preferredTypes = preferredTypes,
                avoidTypes = finalAvoidTypes
            )
            
            return when (apiResult) {
                is OpenAIResult.Success -> {
                    val suggestions = apiResult.data
                    
                    // 6. Speichere Suggestions
                    if (suggestions.isNotEmpty()) {
                        val entities = suggestions.map { SuggestionEntity.fromDomainModel(it) }
                        suggestionDao.insertAll(entities)
                    }
                    
                    // Update Request Status: Done
                    requestId?.let { 
                        suggestionRequestDao?.markAsDone(it, suggestions.size) 
                    }
                    
                    GenerateSuggestionsResult.Success(
                        suggestions = suggestions,
                        piiCount = piiCount
                    )
                }
                is OpenAIResult.Error -> {
                    requestId?.let { 
                        suggestionRequestDao?.markAsFailed(it, apiResult.message) 
                    }
                    GenerateSuggestionsResult.Error(
                        message = apiResult.message,
                        code = apiResult.code
                    )
                }
            }
            
        } catch (e: Exception) {
            requestId?.let { 
                suggestionRequestDao?.markAsFailed(it, e.localizedMessage ?: "Unknown error") 
            }
            return GenerateSuggestionsResult.Error(
                message = e.localizedMessage ?: "Unbekannter Fehler"
            )
        }
    }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Laedt Learning Preferences fuer einen Mood.
     */
    private suspend fun loadLearningPreferences(
        mood: Mood
    ): Pair<List<SuggestionType>, List<SuggestionType>> {
        
        val preferredTypeStrings = learningWeightsDao.getPreferredTypes(mood.name, 3)
        val avoidTypeStrings = learningWeightsDao.getAvoidTypes(mood.name, 2)
        
        val preferredTypes = preferredTypeStrings.mapNotNull { SuggestionType.fromApiValue(it) }
        val avoidTypes = avoidTypeStrings.mapNotNull { SuggestionType.fromApiValue(it) }
        
        return Pair(preferredTypes, avoidTypes)
    }
    
    /**
     * Gibt den Timestamp fuer Tagesbeginn zurueck.
     */
    private fun getTodayStartTimestamp(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
