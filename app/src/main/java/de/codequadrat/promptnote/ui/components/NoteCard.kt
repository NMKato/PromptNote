/**
 * NoteCard.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 * Updated: 21.01.26 - Custom Icons statt Emojis
 *
 * Beschreibung: Notiz-Karte fuer Listen-Anzeige.
 * Glass Design mit Glow-Effekt und subtilen Borders.
 * Verwendet Custom Icons aus drawable.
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - NoteCard Composable
/**
 * Notiz-Karte fuer Listen-Anzeige mit Glass Design.
 *
 * @param title Notiz-Titel (optional)
 * @param body Notiz-Inhalt (Preview)
 * @param mood Mood der Notiz
 * @param timestamp Zeitstempel als String
 * @param isFavorite Ob die Notiz favorisiert ist
 * @param hasReminder Ob die Notiz einen Reminder hat
 * @param tags Liste der Tags (optional)
 * @param onClick Click-Handler fuer die Karte
 * @param onFavoriteClick Click-Handler fuer Favorit-Toggle
 * @param modifier Modifier fuer das Layout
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
    val glassTheme = MaterialTheme.glassColors
    val cardShape = RoundedCornerShape(16.dp)
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Glow-Effekt basierend auf Mood
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = mood.color.copy(alpha = 0.2f),
                spotColor = mood.color.copy(alpha = 0.15f)
            )
            .clip(cardShape)
            // Glass Background
            .background(
                color = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
            )
            // Gradient Border
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        mood.color.copy(alpha = 0.5f),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        mood.color.copy(alpha = 0.3f)
                    )
                ),
                shape = cardShape
            )
            .clickable { onClick() }
    ) {
        // MARK: - Mood Accent Strip (links) - BREITER (8dp)
        Box(
            modifier = Modifier
                .width(8.dp)
                .matchParentSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            mood.color,
                            mood.color.copy(alpha = 0.5f)
                        )
                    )
                )
        )

        // MARK: - Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp + 16.dp)  // Mood strip + padding
                .padding(
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 16.dp
                )
        ) {
            // MARK: - Header (Mood / Icons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassMoodChip(
                    mood = mood,
                    showLabel = false
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reminder-Icon - GROESSER und besser sichtbar
                    if (hasReminder) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Hat Reminder",
                            modifier = Modifier.size(24.dp),
                            tint = glassTheme.textPrimary
                        )
                    }

                    // Favorit-Icon
                    if (onFavoriteClick != null) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (isFavorite) "Favorit entfernen" else "Als Favorit markieren",
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { onFavoriteClick() },
                            tint = if (isFavorite) FavoriteActive else glassTheme.iconDefault
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // MARK: - Titel (optional) - MEHRZEILIG (max 2 Zeilen)
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = glassTheme.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // MARK: - Body Preview
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = glassTheme.textSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // MARK: - Footer (Tags / Timestamp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tags (max 2 anzeigen)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tags.take(2).forEach { tag ->
                        GlassTagChip(text = tag)
                    }

                    if (tags.size > 2) {
                        Text(
                            text = "+${tags.size - 2}",
                            style = MaterialTheme.typography.labelSmall,
                            color = glassTheme.textTertiary
                        )
                    }
                }

                // Timestamp
                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = glassTheme.textTertiary
                )
            }
        }
    }
}

// MARK: - GlassMoodChip
/**
 * Mood Chip mit Glass Design.
 * Verwendet Custom Icon aus drawable.
 */
@Composable
fun GlassMoodChip(
    mood: Mood,
    showLabel: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(mood.color.copy(alpha = 0.15f))
            .border(
                width = 1.dp,
                color = mood.color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Custom Mood Icon (Original PNG mit Details)
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(36.dp),
            contentScale = ContentScale.Fit
        )
        
        if (showLabel) {
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = mood.color,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// MARK: - GlassTagChip
/**
 * Tag Chip mit Glass Design.
 */
@Composable
fun GlassTagChip(
    text: String,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.5f))
            .border(
                width = 0.5.dp,
                color = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = "#$text",
            style = MaterialTheme.typography.labelSmall,
            color = glassTheme.textSecondary
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun NoteCardDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoteCard(
                title = "Meeting Notizen",
                body = "Wichtige Punkte aus dem heutigen Meeting:\n- Budget fuer Q2 besprochen\n- Neue Projektideen gesammelt",
                mood = Mood.FOCUSED,
                timestamp = "Vor 2 Stunden",
                isFavorite = true,
                hasReminder = true,
                tags = listOf("Arbeit", "Meeting"),
                onClick = { },
                onFavoriteClick = { }
            )

            NoteCard(
                title = "Kreative Idee",
                body = "Was waere wenn wir die App mit AI-Features erweitern?",
                mood = Mood.CREATIVE,
                timestamp = "Gestern",
                isFavorite = false,
                onClick = { },
                onFavoriteClick = { }
            )

            NoteCard(
                title = "Deadline naechste Woche!",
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

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun NoteCardLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoteCard(
                title = "Einkaufsliste",
                body = "Milch, Brot, Kaese, Aepfel, Bananen",
                mood = Mood.NEUTRAL,
                timestamp = "Heute",
                onClick = { },
                onFavoriteClick = { }
            )

            NoteCard(
                title = "Kreative Idee",
                body = "Eine App mit modernem Glass Design entwickeln!",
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
