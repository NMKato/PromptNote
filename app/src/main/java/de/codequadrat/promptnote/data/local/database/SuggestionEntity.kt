/**
 * SuggestionEntity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Room Entity fuer AI-generierte Suggestions.
 * Speichert sowohl human-readable Form als auch LLM-ready prompt_text.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.MoodPolicy
import de.codequadrat.promptnote.domain.model.RejectReasonCode
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.domain.model.SuggestionEffort
import de.codequadrat.promptnote.domain.model.SuggestionStatus
import de.codequadrat.promptnote.domain.model.SuggestionType

// MARK: - SuggestionEntity
/**
 * Room Entity fuer Suggestions.
 *
 * Foreign Key zu NoteEntity mit CASCADE Delete.
 * Indices fuer schnelle Abfragen nach noteId und status.
 */
@Entity(
    tableName = "suggestions",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["note_id"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class SuggestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "note_id")
    val noteId: Long,
    
    // MARK: - Suggestion Type & Content
    
    @ColumnInfo(name = "type")
    val type: String,  // SuggestionType.apiValue
    
    @ColumnInfo(name = "title")
    val title: String,
    
    @ColumnInfo(name = "suggestion")
    val suggestion: String,
    
    @ColumnInfo(name = "why")
    val why: String,
    
    @ColumnInfo(name = "effort")
    val effort: String,  // SuggestionEffort.apiValue (S/M/L)
    
    @ColumnInfo(name = "next_step")
    val nextStep: String,
    
    // MARK: - LLM Prompt Data
    
    @ColumnInfo(name = "prompt_text")
    val promptText: String,
    
    @ColumnInfo(name = "prompt_version")
    val promptVersion: String,
    
    @ColumnInfo(name = "prompt_hash")
    val promptHash: String,
    
    // MARK: - Status & Feedback
    
    @ColumnInfo(name = "status")
    val status: String,  // SuggestionStatus.apiValue
    
    @ColumnInfo(name = "reject_reason_code")
    val rejectReasonCode: String?,  // RejectReasonCode.apiValue or null
    
    // MARK: - Mood Policy (Embedded)
    
    @ColumnInfo(name = "note_mood")
    val noteMood: String,  // Mood.name
    
    @ColumnInfo(name = "current_mood")
    val currentMood: String,  // Mood.name
    
    @ColumnInfo(name = "stress_budget")
    val stressBudget: Int,
    
    // MARK: - Timestamps
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long  // Epoch millis
) {
    
    // MARK: - Conversion to Domain Model
    
    /**
     * Konvertiert Entity zu Domain Model.
     */
    fun toDomainModel(): Suggestion {
        return Suggestion(
            id = id,
            noteId = noteId,
            type = SuggestionType.fromApiValue(type) ?: SuggestionType.LOW_EFFORT_WIN,
            title = title,
            suggestion = suggestion,
            why = why,
            effort = SuggestionEffort.fromApiValue(effort) ?: SuggestionEffort.SMALL,
            nextStep = nextStep,
            promptText = promptText,
            promptVersion = promptVersion,
            promptHash = promptHash,
            status = SuggestionStatus.fromApiValue(status) ?: SuggestionStatus.NEW,
            rejectReasonCode = rejectReasonCode?.let { RejectReasonCode.fromApiValue(it) },
            moodPolicyUsed = MoodPolicy(
                noteMood = Mood.fromName(noteMood),
                currentMood = Mood.fromName(currentMood),
                stressBudget = stressBudget
            ),
            createdAt = java.time.LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(createdAt),
                java.time.ZoneId.systemDefault()
            )
        )
    }
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Erstellt Entity aus Domain Model.
         */
        fun fromDomainModel(suggestion: Suggestion): SuggestionEntity {
            return SuggestionEntity(
                id = suggestion.id,
                noteId = suggestion.noteId,
                type = suggestion.type.apiValue,
                title = suggestion.title,
                suggestion = suggestion.suggestion,
                why = suggestion.why,
                effort = suggestion.effort.apiValue,
                nextStep = suggestion.nextStep,
                promptText = suggestion.promptText,
                promptVersion = suggestion.promptVersion,
                promptHash = suggestion.promptHash,
                status = suggestion.status.apiValue,
                rejectReasonCode = suggestion.rejectReasonCode?.apiValue,
                noteMood = suggestion.moodPolicyUsed.noteMood.name,
                currentMood = suggestion.moodPolicyUsed.currentMood.name,
                stressBudget = suggestion.moodPolicyUsed.stressBudget,
                createdAt = suggestion.createdAt
                    .atZone(java.time.ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
            )
        }
    }
}
