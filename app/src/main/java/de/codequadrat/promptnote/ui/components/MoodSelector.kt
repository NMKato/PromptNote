/**
 * MoodSelector.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 21.01.26 - Custom Icons statt Emojis
 *
 * Beschreibung: Mood-Auswahl-Grid (2x2) fuer die Stimmungsauswahl.
 * Wird im Onboarding und beim Mood-Aendern verwendet.
 * Verwendet Custom Icons aus drawable.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.AnimationDuration
import de.codequadrat.promptnote.ui.theme.BorderWidth
import de.codequadrat.promptnote.ui.theme.ComponentSize
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - MoodSelector Composable
/**
 * Mood-Auswahl-Grid (2x2) mit animierten Karten.
 *
 * @param selectedMood Der aktuell ausgewaehlte Mood
 * @param onMoodSelected Callback wenn ein Mood ausgewaehlt wird
 * @param modifier Modifier fuer das Layout
 */
@Composable
fun MoodSelector(
    selectedMood: Mood?,
    onMoodSelected: (Mood) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
    ) {
        // Erste Reihe: FOCUSED, CREATIVE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            MoodCard(
                mood = Mood.FOCUSED,
                isSelected = selectedMood == Mood.FOCUSED,
                onClick = { onMoodSelected(Mood.FOCUSED) },
                modifier = Modifier.weight(1f)
            )
            MoodCard(
                mood = Mood.CREATIVE,
                isSelected = selectedMood == Mood.CREATIVE,
                onClick = { onMoodSelected(Mood.CREATIVE) },
                modifier = Modifier.weight(1f)
            )
        }

        // Zweite Reihe: STRESSED, NEUTRAL
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            MoodCard(
                mood = Mood.STRESSED,
                isSelected = selectedMood == Mood.STRESSED,
                onClick = { onMoodSelected(Mood.STRESSED) },
                modifier = Modifier.weight(1f)
            )
            MoodCard(
                mood = Mood.NEUTRAL,
                isSelected = selectedMood == Mood.NEUTRAL,
                onClick = { onMoodSelected(Mood.NEUTRAL) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// MARK: - MoodCard Composable
/**
 * Einzelne Mood-Karte fuer die Auswahl.
 * Verwendet Custom Icon aus drawable.
 */
@Composable
private fun MoodCard(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animierte Werte
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.2f)
        } else {
            mood.color.copy(alpha = 0.08f)
        },
        animationSpec = tween(AnimationDuration.fast),
        label = "backgroundColor"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color
        } else {
            mood.color.copy(alpha = 0.3f)
        },
        animationSpec = tween(AnimationDuration.fast),
        label = "borderColor"
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) BorderWidth.moodAccent else BorderWidth.thin,
        animationSpec = tween(AnimationDuration.fast),
        label = "borderWidth"
    )

    Box(
        modifier = modifier
            .height(ComponentSize.moodCardSize)
            .clip(PromptNoteShapes.glassCard)
            .background(backgroundColor)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = PromptNoteShapes.glassCard
            )
            .clickable { onClick() }
            .padding(MaterialTheme.spacing.medium),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Custom Mood Icon (Original PNG mit Details)
            Image(
                painter = painterResource(id = mood.iconResId),
                contentDescription = mood.displayName,
                modifier = Modifier.size(48.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

            // Mood Name
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) mood.color else MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))

            // Mood Beschreibung
            Text(
                text = mood.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

// MARK: - MoodSelector Horizontal Variante
/**
 * Horizontale Mood-Auswahl als Chip-Reihe.
 */
@Composable
fun MoodSelectorRow(
    selectedMood: Mood?,
    onMoodSelected: (Mood) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
    ) {
        Mood.entries.forEach { mood ->
            MoodChip(
                mood = mood,
                isSelected = selectedMood == mood,
                onClick = { onMoodSelected(mood) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun MoodSelectorPreview() {
    PromptNoteTheme(darkTheme = true) {
        var selectedMood by remember { mutableStateOf<Mood?>(null) }

        MoodSelector(
            selectedMood = selectedMood,
            onMoodSelected = { selectedMood = it },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun MoodSelectorSelectedPreview() {
    PromptNoteTheme(darkTheme = true) {
        MoodSelector(
            selectedMood = Mood.CREATIVE,
            onMoodSelected = { },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun MoodSelectorLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        MoodSelector(
            selectedMood = Mood.FOCUSED,
            onMoodSelected = { },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun MoodSelectorRowPreview() {
    PromptNoteTheme(darkTheme = true) {
        var selectedMood by remember { mutableStateOf<Mood?>(Mood.NEUTRAL) }

        MoodSelectorRow(
            selectedMood = selectedMood,
            onMoodSelected = { selectedMood = it },
            modifier = Modifier.padding(16.dp)
        )
    }
}
