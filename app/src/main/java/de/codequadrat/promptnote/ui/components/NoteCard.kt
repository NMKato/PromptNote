/**
 * NoteCard.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Notiz-Karte für Listen-Anzeige.
 * Zeigt Titel, Preview, Mood-Badge, Favorit-Status und Timestamp.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.BorderWidth
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.FavoriteInactive
import de.codequadrat.promptnote.ui.theme.GlassBackgroundAlpha
import de.codequadrat.promptnote.ui.theme.GlassBorderAlpha
import de.codequadrat.promptnote.ui.theme.GlassWhite
import de.codequadrat.promptnote.ui.theme.IconSize
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - NoteCard Composable
/**
 * Notiz-Karte für Listen-Anzeige.
 *
 * @param title Notiz-Titel (optional)
 * @param body Notiz-Inhalt (Preview)
 * @param mood Mood der Notiz
 * @param timestamp Zeitstempel als String
 * @param isFavorite Ob die Notiz favorisiert ist
 * @param hasReminder Ob die Notiz einen Reminder hat
 * @param tags Liste der Tags (optional)
 * @param onClick Click-Handler für die Karte
 * @param onFavoriteClick Click-Handler für Favorit-Toggle
 * @param modifier Modifier für das Layout
 */
@Composable
fun NoteCard(
    title: String?,
    body: String,
    mood: Mood,
    timestamp: String,
    isFavorite: Boolean = false,
    hasReminder: Boolean = false,
    tags: List<String> = emptyList(),
    onClick: () -> Unit,
    onFavoriteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(PromptNoteShapes.noteCard)
            .background(GlassWhite.copy(alpha = GlassBackgroundAlpha))
            .border(
                width = BorderWidth.thin,
                color = GlassWhite.copy(alpha = GlassBorderAlpha),
                shape = PromptNoteShapes.noteCard
            )
            .clickable { onClick() }
    ) {
        // MARK: - Mood-Akzent (linker Rand)
        // Wichtig: NICHT matchParentSize() verwenden, sonst überschreibt es die width()
        Box(
            modifier = Modifier
                .width(BorderWidth.moodAccent)
                .fillMaxHeight()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            mood.color,
                            mood.color.copy(alpha = 0.6f)
                        )
                    )
                )
        )

        // MARK: - Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = BorderWidth.moodAccent + MaterialTheme.spacing.medium)
                .padding(
                    top = MaterialTheme.spacing.medium,
                    end = MaterialTheme.spacing.medium,
                    bottom = MaterialTheme.spacing.medium
                )
        ) {
            // MARK: - Header (Mood / Icons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoodChip(
                    mood = mood,
                    showLabel = false
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reminder-Icon
                    if (hasReminder) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Hat Reminder",
                            modifier = Modifier.size(IconSize.small),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Favorit-Icon
                    if (onFavoriteClick != null) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (isFavorite) "Favorit entfernen" else "Als Favorit markieren",
                            modifier = Modifier
                                .size(IconSize.medium)
                                .clickable { onFavoriteClick() },
                            tint = if (isFavorite) FavoriteActive else FavoriteInactive
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

            // MARK: - Titel (optional)
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            }

            // MARK: - Body Preview
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

            // MARK: - Footer (Tags / Timestamp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tags (max 2 anzeigen)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tags.take(2).forEach { tag ->
                        TagChip(text = tag)
                    }

                    if (tags.size > 2) {
                        Text(
                            text = "+${tags.size - 2}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Timestamp
                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// MARK: - TagChip Composable
/**
 * Kleiner Tag-Chip für NoteCard.
 */
@Composable
private fun TagChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(PromptNoteShapes.tagChip)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.extraSmall2
            )
    ) {
        Text(
            text = "#$text",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun NoteCardPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoteCard(
                title = "Meeting Notizen",
                body = "Wichtige Punkte aus dem heutigen Meeting:\n• Budget für Q2 besprochen\n• Neue Projektideen gesammelt",
                mood = Mood.FOCUSED,
                timestamp = "Vor 2 Stunden",
                isFavorite = true,
                hasReminder = true,
                tags = listOf("Arbeit", "Meeting"),
                onClick = { },
                onFavoriteClick = { }
            )

            NoteCard(
                title = null,
                body = "Eine schnelle Notiz ohne Titel. Manchmal braucht man einfach nur schnell etwas aufschreiben.",
                mood = Mood.CREATIVE,
                timestamp = "Gestern",
                isFavorite = false,
                onClick = { },
                onFavoriteClick = { }
            )

            NoteCard(
                title = "Deadline nächste Woche!",
                body = "Projekt muss bis Freitag fertig sein. Noch viel zu tun!",
                mood = Mood.STRESSED,
                timestamp = "Vor 5 Min",
                hasReminder = true,
                tags = listOf("Dringend", "Projekt", "Deadline"),
                onClick = { },
                onFavoriteClick = { }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun NoteCardLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoteCard(
                title = "Einkaufsliste",
                body = "Milch, Brot, Käse, Äpfel, Bananen",
                mood = Mood.NEUTRAL,
                timestamp = "Heute",
                onClick = { },
                onFavoriteClick = { }
            )

            NoteCard(
                title = "Kreative Idee",
                body = "Was wäre wenn wir die App mit AI-Features erweitern?",
                mood = Mood.CREATIVE,
                timestamp = "Vor 1 Woche",
                isFavorite = true,
                tags = listOf("Idee"),
                onClick = { },
                onFavoriteClick = { }
            )
        }
    }
}