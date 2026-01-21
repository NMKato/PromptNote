/**
 * RecentNotesList.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 *
 * Beschreibung: Liste der zuletzt bearbeiteten Notizen mit Glass Design.
 */

package de.codequadrat.promptnote.ui.screens.home.components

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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

// MARK: - RecentNotesList
/**
 * Liste der zuletzt bearbeiteten Notizen mit Glass Design.
 *
 * @param notes Liste der Notizen
 * @param onNoteClick Callback wenn auf eine Notiz geklickt wird
 * @param onFavoriteClick Callback wenn auf Favorit geklickt wird
 * @param onSeeAllClick Callback wenn auf "Alle anzeigen" geklickt wird
 * @param modifier Optionaler Modifier
 */
@Composable
fun RecentNotesList(
    notes: List<Note>,
    onNoteClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Letzte Notizen",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = glassTheme.textPrimary
            )
            
            TextButton(onClick = onSeeAllClick) {
                Text(
                    text = "Alle anzeigen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlassPrimary
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = GlassPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Notes List
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            notes.forEach { note ->
                GlassNoteCard(
                    note = note,
                    onClick = { onNoteClick(note.id) },
                    onFavoriteClick = { onFavoriteClick(note.id) }
                )
            }
        }
    }
}

// MARK: - GlassNoteCard
/**
 * Karte fuer eine einzelne Notiz mit Glass Design.
 */
@Composable
private fun GlassNoteCard(
    note: Note,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    val cardShape = RoundedCornerShape(16.dp)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Subtle Glow
            .shadow(
                elevation = 4.dp,
                shape = cardShape,
                ambientColor = note.mood.color.copy(alpha = 0.1f),
                spotColor = note.mood.color.copy(alpha = 0.05f)
            )
            .clip(cardShape)
            // Glass Background
            .background(
                color = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
            )
            // Subtle Border
            .border(
                width = 0.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        note.mood.color.copy(alpha = 0.3f),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f)
                    )
                ),
                shape = cardShape
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mood Indicator - Custom Icon (Original PNG mit Details)
            Image(
                painter = painterResource(id = note.mood.iconResId),
                contentDescription = note.mood.displayName,
                modifier = Modifier.size(48.dp),
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Titel - MEHRZEILIG (max 2 Zeilen)
                Text(
                    text = note.displayTitle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = glassTheme.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRelativeTime(note.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = glassTheme.textTertiary
                    )
                    
                    if (note.hasTags) {
                        Text(
                            text = " - ",
                            style = MaterialTheme.typography.bodySmall,
                            color = glassTheme.textTertiary
                        )
                        Text(
                            text = "${note.tags.size} Tags",
                            style = MaterialTheme.typography.bodySmall,
                            color = glassTheme.textTertiary
                        )
                    }
                    
                    if (note.pointCount > 0) {
                        Text(
                            text = " - ",
                            style = MaterialTheme.typography.bodySmall,
                            color = glassTheme.textTertiary
                        )
                        Text(
                            text = "${note.pointCount} Punkte",
                            style = MaterialTheme.typography.bodySmall,
                            color = glassTheme.textTertiary
                        )
                    }
                }
            }
            
            // Favorite Button
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (note.isFavorite) "Aus Favoriten entfernen" else "Zu Favoriten hinzufuegen",
                    tint = if (note.isFavorite) FavoriteActive else glassTheme.iconDefault,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// MARK: - Helper Functions
/**
 * Formatiert die Zeit relativ (z.B. "vor 5 Min", "Gestern").
 */
private fun formatRelativeTime(dateTime: LocalDateTime): String {
    val now = LocalDateTime.now()
    val minutes = ChronoUnit.MINUTES.between(dateTime, now)
    val hours = ChronoUnit.HOURS.between(dateTime, now)
    val days = ChronoUnit.DAYS.between(dateTime, now)
    
    return when {
        minutes < 1 -> "Gerade eben"
        minutes < 60 -> "vor $minutes Min"
        hours < 24 -> "vor $hours Std"
        days == 1L -> "Gestern"
        days < 7 -> "vor $days Tagen"
        else -> dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun RecentNotesListLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        RecentNotesList(
            notes = listOf(
                Note(
                    id = 1,
                    title = "Meeting Notes",
                    body = "- Punkt 1\n- Punkt 2",
                    mood = Mood.FOCUSED,
                    isFavorite = true,
                    updatedAt = LocalDateTime.now().minusMinutes(5)
                ),
                Note(
                    id = 2,
                    body = "Neue Idee fuer das Projekt",
                    mood = Mood.CREATIVE,
                    updatedAt = LocalDateTime.now().minusHours(2)
                )
            ),
            onNoteClick = {},
            onFavoriteClick = {},
            onSeeAllClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun RecentNotesListDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        RecentNotesList(
            notes = listOf(
                Note(
                    id = 1,
                    title = "Abendnotiz",
                    body = "Gedanken zum Tag",
                    mood = Mood.STRESSED,
                    isFavorite = true,
                    updatedAt = LocalDateTime.now().minusMinutes(30)
                ),
                Note(
                    id = 2,
                    body = "Kreative Idee",
                    mood = Mood.CREATIVE,
                    updatedAt = LocalDateTime.now().minusHours(1)
                )
            ),
            onNoteClick = {},
            onFavoriteClick = {},
            onSeeAllClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
