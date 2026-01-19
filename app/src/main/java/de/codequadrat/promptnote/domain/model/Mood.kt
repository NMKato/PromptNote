/**
 * Mood.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Mood-Enum für die verschiedenen Stimmungen in PromptNote.
 */

package de.codequadrat.promptnote.domain.model

import androidx.compose.ui.graphics.Color
import de.codequadrat.promptnote.ui.theme.MoodCreative
import de.codequadrat.promptnote.ui.theme.MoodFocused
import de.codequadrat.promptnote.ui.theme.MoodNeutral
import de.codequadrat.promptnote.ui.theme.MoodStressed

// MARK: - Mood Enum
enum class Mood(
    val displayName: String,
    val icon: String,
    val description: String
) {
    FOCUSED(
        displayName = "Fokussiert",
        icon = "🎯",
        description = "Konzentriert und produktiv"
    ),
    CREATIVE(
        displayName = "Kreativ",
        icon = "💡",
        description = "Inspiriert und ideenreich"
    ),
    STRESSED(
        displayName = "Gestresst",
        icon = "⚡",
        description = "Unter Zeitdruck"
    ),
    NEUTRAL(
        displayName = "Neutral",
        icon = "○",
        description = "Ausgeglichen"
    );
    
    // MARK: - Computed Properties
    val color: Color
        get() = when (this) {
            FOCUSED -> MoodFocused
            CREATIVE -> MoodCreative
            STRESSED -> MoodStressed
            NEUTRAL -> MoodNeutral
        }
    
    // MARK: - Companion Object
    companion object {
        val DEFAULT = NEUTRAL
        val all: List<Mood> = entries
        
        fun fromName(name: String): Mood {
            return entries.find { 
                it.name.equals(name, ignoreCase = true) 
            } ?: DEFAULT
        }
    }
}
