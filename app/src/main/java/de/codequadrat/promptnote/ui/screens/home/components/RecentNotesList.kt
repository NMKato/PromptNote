/**
 * RecentNotesList.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Liste der zuletzt bearbeiteten Notizen für den Home-Screen.
 */

package de.codequadrat.promptnote.ui.screens.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.FavoriteInactive
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

// MARK: - RecentNotesList
/**
 * Liste der zuletzt bearbeiteten Notizen.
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
                color = MaterialTheme.colorScheme.onBackground
            )
            
            TextButton(onClick = onSeeAllClick) {
                Text(
                    text = "Alle anzeigen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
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
                RecentNoteCard(
                    note = note,
                    onClick = { onNoteClick(note.id) },
                    onFavoriteClick = { onFavoriteClick(note.id) }
                )
            }
        }
    }
}

// MARK: - RecentNoteCard
/**
 * Karte für eine einzelne Notiz in der Liste.
 */
@Composable
private fun RecentNoteCard(
    note: Note,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mood Indicator
            Text(
                text = note.mood.icon,
                fontSize = 24.sp
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = note.displayTitle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRelativeTime(note.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    if (note.hasTags) {
                        Text(
                            text = " · ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${note.tags.size} Tags",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    if (note.pointCount > 0) {
                        Text(
                            text = " · ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${note.pointCount} Punkte",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    contentDescription = if (note.isFavorite) "Aus Favoriten entfernen" else "Zu Favoriten hinzufügen",
                    tint = if (note.isFavorite) FavoriteActive else FavoriteInactive,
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
@Preview(showBackground = true)
@Composable
private fun RecentNotesListPreview() {
    PromptNoteTheme {
        RecentNotesList(
            notes = listOf(
                Note(
                    id = 1,
                    title = "Meeting Notes",
                    body = "• Punkt 1\n• Punkt 2",
                    mood = Mood.FOCUSED,
                    isFavorite = true,
                    updatedAt = LocalDateTime.now().minusMinutes(5)
                ),
                Note(
                    id = 2,
                    body = "Neue Idee für das Projekt",
                    mood = Mood.CREATIVE,
                    updatedAt = LocalDateTime.now().minusHours(2)
                ),
                Note(
                    id = 3,
                    title = "TODO Liste",
                    body = "• Einkaufen\n• Sport\n• Lernen",
                    mood = Mood.NEUTRAL,
                    updatedAt = LocalDateTime.now().minusDays(1)
                )
            ),
            onNoteClick = {},
            onFavoriteClick = {},
            onSeeAllClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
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
                    updatedAt = LocalDateTime.now().minusMinutes(30)
                )
            ),
            onNoteClick = {},
            onFavoriteClick = {},
            onSeeAllClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
