/**
 * MoodChip.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 21.01.26 - Custom Icons statt Emojis
 *
 * Beschreibung: Kompakter Mood-Badge/Chip zur Anzeige des Moods.
 * Zeigt Custom Icon und optional den Namen des Moods.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.BorderWidth
import de.codequadrat.promptnote.ui.theme.ComponentSize
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - MoodChip Composable
/**
 * Kompakter Mood-Chip mit Custom Icon und optionalem Text.
 *
 * @param mood Der anzuzeigende Mood
 * @param showLabel Ob der Mood-Name angezeigt werden soll
 * @param isSelected Ob der Chip ausgewaehlt ist (dickere Border)
 * @param onClick Optionaler Click-Handler
 * @param modifier Modifier fuer das Layout
 */
@Composable
fun MoodChip(
    mood: Mood,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val backgroundColor = mood.color.copy(alpha = 0.15f)
    val borderColor = if (isSelected) mood.color else mood.color.copy(alpha = 0.3f)
    val borderWidth = if (isSelected) BorderWidth.thick else BorderWidth.thin

    Row(
        modifier = modifier
            .clip(PromptNoteShapes.moodChip)
            .background(backgroundColor)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = PromptNoteShapes.moodChip
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                }
            )
            .padding(
                horizontal = MaterialTheme.spacing.smallMedium,
                vertical = MaterialTheme.spacing.extraSmall
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
    ) {
        // Custom Mood Icon (Original PNG mit Details)
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(36.dp),
            contentScale = ContentScale.Fit
        )

        // Mood Label (optional)
        if (showLabel) {
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = mood.color
            )
        }
    }
}

// MARK: - MoodChip Small Variante
/**
 * Kleine Variante des MoodChips (nur Icon).
 */
@Composable
fun MoodChipSmall(
    mood: Mood,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val backgroundColor = mood.color.copy(alpha = 0.15f)
    val borderColor = if (isSelected) mood.color else mood.color.copy(alpha = 0.3f)
    val borderWidth = if (isSelected) BorderWidth.thick else BorderWidth.thin

    Box(
        modifier = modifier
            .size(ComponentSize.chipHeight)
            .clip(PromptNoteShapes.tagChip)
            .background(backgroundColor)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = PromptNoteShapes.tagChip
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Custom Mood Icon (Original PNG mit Details)
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(40.dp),
            contentScale = ContentScale.Fit
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun MoodChipPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Mood.entries.forEach { mood ->
                MoodChip(mood = mood)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun MoodChipSelectedPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MoodChip(mood = Mood.CREATIVE, isSelected = true)
            MoodChip(mood = Mood.FOCUSED, isSelected = false)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun MoodChipSmallPreview() {
    PromptNoteTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Mood.entries.forEach { mood ->
                MoodChipSmall(mood = mood)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun MoodChipLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Mood.entries.forEach { mood ->
                MoodChip(mood = mood)
            }
        }
    }
}
