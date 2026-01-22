/**
 * UpdateLearningWeightsUseCase.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Use Case fuer Learning Loop Updates.
 * Aktualisiert die Weights basierend auf User-Feedback:
 * - Accept: +1.0
 * - Reject: -1.0
 * - Ignore: -0.2
 */

package de.codequadrat.promptnote.domain.usecase

import de.codequadrat.promptnote.data.local.database.LearningWeightsDao
import de.codequadrat.promptnote.data.local.database.LearningWeightsEntity
import de.codequadrat.promptnote.data.local.database.SuggestionDao
import de.codequadrat.promptnote.data.local.database.SuggestionEntity
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.RejectReasonCode
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.domain.model.SuggestionStatus
import de.codequadrat.promptnote.domain.model.SuggestionType

// MARK: - UpdateLearningWeightsUseCase
/**
 * Use Case fuer das Update der Learning Weights.
 *
 * Learning Loop Regeln:
 * - Accept: weight += 1.0
 * - Reject: weight -= 1.0
 * - Ignore: weight -= 0.2
 *
 * Weights sind Mood-spezifisch:
 * - Jede Mood-Type Kombination hat eigenes Weight
 * - Beeinflusst preferred_types und avoid_types bei naechster Generierung
 *
 * @property suggestionDao DAO fuer Suggestions
 * @property learningWeightsDao DAO fuer Learning Weights
 */
class UpdateLearningWeightsUseCase(
    private val suggestionDao: SuggestionDao,
    private val learningWeightsDao: LearningWeightsDao
) {
    
    // =========================================================================
    // MARK: - Accept Suggestion
    // =========================================================================
    
    /**
     * Markiert eine Suggestion als akzeptiert und updated Weights.
     *
     * @param suggestionId ID der Suggestion
     */
    suspend fun acceptSuggestion(suggestionId: Long) {
        val entity = suggestionDao.getById(suggestionId) ?: return
        
        // Update Status
        suggestionDao.updateStatus(suggestionId, SuggestionStatus.ACCEPTED.apiValue)
        
        // Update Learning Weight (+1)
        updateWeight(
            mood = entity.noteMood,
            type = entity.type,
            action = FeedbackAction.ACCEPT
        )
    }
    
    // =========================================================================
    // MARK: - Reject Suggestion
    // =========================================================================
    
    /**
     * Markiert eine Suggestion als abgelehnt und updated Weights.
     *
     * @param suggestionId ID der Suggestion
     * @param reasonCode Optionaler Ablehnungsgrund
     */
    suspend fun rejectSuggestion(
        suggestionId: Long,
        reasonCode: RejectReasonCode? = null
    ) {
        val entity = suggestionDao.getById(suggestionId) ?: return
        
        // Update Status mit Grund
        suggestionDao.updateStatusWithReason(
            suggestionId = suggestionId,
            status = SuggestionStatus.REJECTED.apiValue,
            reasonCode = reasonCode?.apiValue
        )
        
        // Update Learning Weight (-1)
        updateWeight(
            mood = entity.noteMood,
            type = entity.type,
            action = FeedbackAction.REJECT
        )
    }
    
    // =========================================================================
    // MARK: - Ignore Suggestion
    // =========================================================================
    
    /**
     * Markiert eine Suggestion als ignoriert und updated Weights.
     *
     * @param suggestionId ID der Suggestion
     */
    suspend fun ignoreSuggestion(suggestionId: Long) {
        val entity = suggestionDao.getById(suggestionId) ?: return
        
        // Update Status
        suggestionDao.updateStatus(suggestionId, SuggestionStatus.IGNORED.apiValue)
        
        // Update Learning Weight (-0.2)
        updateWeight(
            mood = entity.noteMood,
            type = entity.type,
            action = FeedbackAction.IGNORE
        )
    }
    
    /**
     * Markiert alle offenen Suggestions einer Notiz als ignoriert.
     * Wird aufgerufen wenn User Notiz schliesst ohne zu reagieren.
     *
     * @param noteId ID der Notiz
     */
    suspend fun ignoreAllForNote(noteId: Long) {
        val newSuggestions = suggestionDao.getNewForNote(noteId)
        
        for (entity in newSuggestions) {
            // Update Weight fuer jede Suggestion
            updateWeight(
                mood = entity.noteMood,
                type = entity.type,
                action = FeedbackAction.IGNORE
            )
        }
        
        // Bulk-Update Status
        suggestionDao.markAllAsIgnored(noteId)
    }
    
    // =========================================================================
    // MARK: - Initialize Weights
    // =========================================================================
    
    /**
     * Initialisiert alle Mood-Type Kombinationen mit neutralem Weight.
     * Sollte beim ersten App-Start aufgerufen werden.
     */
    suspend fun initializeWeightsIfNeeded() {
        val existingCount = learningWeightsDao.count()
        
        // Bereits initialisiert?
        val expectedCount = Mood.entries.size * SuggestionType.entries.size
        if (existingCount >= expectedCount) {
            return
        }
        
        // Initialisiere alle Kombinationen
        for (mood in Mood.entries) {
            for (type in SuggestionType.entries) {
                learningWeightsDao.initializeWeight(
                    mood = mood.name,
                    type = type.apiValue
                )
            }
        }
    }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Updated das Weight fuer eine Mood-Type Kombination.
     */
    private suspend fun updateWeight(
        mood: String,
        type: String,
        action: FeedbackAction
    ) {
        // Stelle sicher dass Eintrag existiert
        val existing = learningWeightsDao.get(mood, type)
        if (existing == null) {
            // Erstelle neuen Eintrag
            learningWeightsDao.insertOrUpdate(
                LearningWeightsEntity(
                    mood = mood,
                    type = type,
                    weight = action.weightDelta,
                    acceptCount = if (action == FeedbackAction.ACCEPT) 1 else 0,
                    rejectCount = if (action == FeedbackAction.REJECT) 1 else 0,
                    ignoreCount = if (action == FeedbackAction.IGNORE) 1 else 0
                )
            )
        } else {
            // Update existierenden Eintrag
            when (action) {
                FeedbackAction.ACCEPT -> learningWeightsDao.incrementForAccept(mood, type)
                FeedbackAction.REJECT -> learningWeightsDao.decrementForReject(mood, type)
                FeedbackAction.IGNORE -> learningWeightsDao.decrementForIgnore(mood, type)
            }
        }
    }
    
    // =========================================================================
    // MARK: - Feedback Action Enum
    // =========================================================================
    
    /**
     * Moegliche Feedback-Aktionen mit ihrem Weight-Delta.
     */
    private enum class FeedbackAction(val weightDelta: Float) {
        ACCEPT(1.0f),
        REJECT(-1.0f),
        IGNORE(-0.2f)
    }
}
