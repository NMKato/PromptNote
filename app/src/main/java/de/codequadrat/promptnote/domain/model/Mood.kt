/**
 * Mood.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 21.01.26 - Custom Icons statt Emojis
 *
 * Beschreibung: Mood-Enum für die verschiedenen Stimmungen in PromptNote.
 * Jeder Mood hat eine Farbe und ein Custom Icon.
 */

package de.codequadrat.promptnote.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import de.codequadrat.promptnote.R
import de.codequadrat.promptnote.ui.theme.MoodCreative
import de.codequadrat.promptnote.ui.theme.MoodFocused
import de.codequadrat.promptnote.ui.theme.MoodNeutral
import de.codequadrat.promptnote.ui.theme.MoodStressed

// MARK: - Mood Enum
/**
 * Mood-Enum für die verschiedenen Stimmungen.
 *
 * @property displayName Anzeigename für UI
 * @property emoji Fallback-Emoji (für Text-only Anzeige)
 * @property description Kurze Beschreibung
 */
enum class Mood(
    val displayName: String,
    val emoji: String,
    val description: String
) {
    FOCUSED(
        displayName = "Fokussiert",
        emoji = "🎯",
        description = "Konzentriert und produktiv"
    ),
    CREATIVE(
        displayName = "Kreativ",
        emoji = "💡",
        description = "Inspiriert und ideenreich"
    ),
    STRESSED(
        displayName = "Gestresst",
        emoji = "⚡",
        description = "Unter Zeitdruck"
    ),
    NEUTRAL(
        displayName = "Neutral",
        emoji = "○",
        description = "Ausgeglichen"
    );
    
    // MARK: - Computed Properties
    
    /**
     * Farbe für diesen Mood.
     */
    val color: Color
        get() = when (this) {
            FOCUSED -> MoodFocused
            CREATIVE -> MoodCreative
            STRESSED -> MoodStressed
            NEUTRAL -> MoodNeutral
        }
    
    /**
     * Custom Icon Ressource für diesen Mood.
     */
    @get:DrawableRes
    val iconResId: Int
        get() = when (this) {
            FOCUSED -> R.drawable.ic_mood_focused
            CREATIVE -> R.drawable.ic_mood_creative
            STRESSED -> R.drawable.ic_mood_stressed
            NEUTRAL -> R.drawable.ic_mood_neutral
        }
    
    // MARK: - Companion Object
    companion object {
        val DEFAULT = NEUTRAL
        val all: List<Mood> = entries
        
        /**
         * Findet Mood anhand des Namens.
         */
        fun fromName(name: String): Mood {
            return entries.find { 
                it.name.equals(name, ignoreCase = true) 
            } ?: DEFAULT
        }
    }
}
