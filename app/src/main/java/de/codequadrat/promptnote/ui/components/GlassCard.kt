/**
 * GlassCard.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Basis Glass-Container mit Glassmorphism-Effekt.
 * Kann optional einen Mood-Akzent am linken Rand anzeigen.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.BorderWidth
import de.codequadrat.promptnote.ui.theme.GlassBackgroundAlpha
import de.codequadrat.promptnote.ui.theme.GlassBorderAlpha
import de.codequadrat.promptnote.ui.theme.GlassWhite
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - GlassCard Composable
/**
 * Basis Glass-Container mit Glassmorphism-Effekt.
 *
 * @param modifier Modifier für das Layout
 * @param mood Optionaler Mood für farbigen Akzent am linken Rand
 * @param accentWidth Breite des Mood-Akzents (Standard: 3dp)
 * @param content Der Inhalt der Card
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    mood: Mood? = null,
    accentWidth: Dp = BorderWidth.moodAccent,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(PromptNoteShapes.glassCard)
            .background(
                color = GlassWhite.copy(alpha = GlassBackgroundAlpha)
            )
            .border(
                width = BorderWidth.thin,
                color = GlassWhite.copy(alpha = GlassBorderAlpha),
                shape = PromptNoteShapes.glassCard
            )
            .then(
                if (mood != null) {
                    Modifier.drawMoodAccent(mood.color, accentWidth)
                } else {
                    Modifier
                }
            )
    ) {
        content()
    }
}

// MARK: - Mood Accent Modifier
/**
 * Zeichnet einen farbigen Akzent am linken Rand.
 */
private fun Modifier.drawMoodAccent(
    color: Color,
    width: Dp
): Modifier = this.then(
    Modifier.background(
        brush = Brush.horizontalGradient(
            0f to color,
            0.02f to color,
            0.02f to Color.Transparent,
            1f to Color.Transparent
        )
    )
)

// MARK: - GlassCard mit Padding Variante
/**
 * GlassCard mit Standard-Padding für Content.
 */
@Composable
fun GlassCardWithPadding(
    modifier: Modifier = Modifier,
    mood: Mood? = null,
    content: @Composable BoxScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        mood = mood
    ) {
        Box(
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        ) {
            content()
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun GlassCardPreview() {
    PromptNoteTheme(darkTheme = true) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Glass Card ohne Mood",
                modifier = Modifier.padding(16.dp),
                color = Color.White
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun GlassCardWithMoodPreview() {
    PromptNoteTheme(darkTheme = true) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            mood = Mood.CREATIVE
        ) {
            Text(
                text = "Glass Card mit Creative Mood",
                modifier = Modifier.padding(16.dp),
                color = Color.White
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun GlassCardAllMoodsPreview() {
    PromptNoteTheme(darkTheme = true) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            Mood.entries.forEach { mood ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    mood = mood
                ) {
                    Text(
                        text = "${mood.icon} ${mood.displayName}",
                        modifier = Modifier.padding(16.dp),
                        color = Color.White
                    )
                }
            }
        }
    }
}
