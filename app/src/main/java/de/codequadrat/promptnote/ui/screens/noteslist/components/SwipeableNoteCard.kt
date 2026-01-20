/**
 * SwipeableNoteCard.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Swipeable Card-Komponente fuer Notizen.
 * Swipe-Left: Loeschen (rot)
 * Swipe-Right: Favorit Toggle (gelb)
 */

package de.codequadrat.promptnote.ui.screens.noteslist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.screens.notedetail.components.TagsRow
import de.codequadrat.promptnote.ui.theme.MoodCreative
import de.codequadrat.promptnote.ui.theme.MoodFocused
import de.codequadrat.promptnote.ui.theme.MoodNeutral
import de.codequadrat.promptnote.ui.theme.MoodStressed
import java.time.format.DateTimeFormatter

// MARK: - SwipeableNoteCard

/**
 * Swipeable Card fuer Notizen mit Loeschen und Favorit Gesten.
 *
 * @param note Die anzuzeigende Notiz
 * @param onNoteClick Callback wenn Notiz getippt wird
 * @param onDelete Callback wenn nach links geswiped (loeschen)
 * @param onToggleFavorite Callback wenn nach rechts geswiped (favorit)
 * @param modifier Modifier fuer die Card
 */
@Composable
fun SwipeableNoteCard(
    note: Note,
    onNoteClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    // MARK: - Swipe State
    
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.EndToStart -> {
                    // Swipe nach links = Loeschen
                    onDelete()
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    // Swipe nach rechts = Favorit Toggle
                    onToggleFavorite()
                    false // Karte bleibt, nur Status aendert sich
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )
    
    // Reset nach Favorit-Toggle
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
    
    // MARK: - UI
    
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            SwipeBackground(
                dismissState = dismissState,
                isFavorite = note.isFavorite
            )
        },
        content = {
            NoteCardContent(
                note = note,
                onClick = onNoteClick,
                modifier = modifier
            )
        },
        modifier = modifier
    )
}

// MARK: - Swipe Background

/**
 * Hintergrund der Swipe-Geste mit Icons und Farben.
 */
@Composable
private fun SwipeBackground(
    dismissState: SwipeToDismissBoxState,
    isFavorite: Boolean
) {
    val direction = dismissState.dismissDirection
    
    // Hintergrundfarbe je nach Richtung
    val color by animateColorAsState(
        targetValue = when (direction) {
            SwipeToDismissBoxValue.EndToStart -> Color(0xFFFF5252) // Rot fuer Loeschen
            SwipeToDismissBoxValue.StartToEnd -> Color(0xFFFFB300) // Gelb fuer Favorit
            else -> Color.Transparent
        },
        label = "swipe_background_color"
    )
    
    // Icon Skalierung
    val scale by animateFloatAsState(
        targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.Settled) 0.75f else 1f,
        label = "swipe_icon_scale"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .padding(horizontal = 20.dp),
        contentAlignment = when (direction) {
            SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
            else -> Alignment.Center
        }
    ) {
        when (direction) {
            SwipeToDismissBoxValue.EndToStart -> {
                // Loeschen Icon
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Loeschen",
                    tint = Color.White,
                    modifier = Modifier.scale(scale)
                )
            }
            SwipeToDismissBoxValue.StartToEnd -> {
                // Favorit Icon
                Icon(
                    imageVector = if (isFavorite) Icons.Outlined.StarOutline else Icons.Default.Star,
                    contentDescription = if (isFavorite) "Von Favoriten entfernen" else "Zu Favoriten",
                    tint = Color.White,
                    modifier = Modifier.scale(scale)
                )
            }
            else -> { }
        }
    }
}

// MARK: - Note Card Content

/**
 * Inhalt der Notiz-Card.
 */
@Composable
private fun NoteCardContent(
    note: Note,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // MARK: Header Row (Titel + Favorit)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Titel
                Text(
                    text = note.title?.ifEmpty { "Ohne Titel" } ?: "Ohne Titel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                // Favorit Icon
                if (note.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Favorit",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // MARK: Body Preview
            
            if (note.body.isNotEmpty()) {
                Text(
                    text = note.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // MARK: Meta Row (Mood + Tags + Datum)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mood Chip + Tags
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    MoodChip(mood = note.mood)
                    
                    // Tags anzeigen (max 2)
                    if (note.tags.isNotEmpty()) {
                        TagsRow(
                            tags = note.tags,
                            maxVisible = 2
                        )
                    }
                }
                
                // Datum
                Text(
                    text = note.updatedAt.format(
                        DateTimeFormatter.ofPattern("dd.MM.yy")
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// MARK: - Mood Chip

/**
 * Kleiner Chip fuer die Mood-Anzeige.
 */
@Composable
private fun MoodChip(
    mood: Mood,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, emoji) = when (mood) {
        Mood.FOCUSED -> MoodFocused.copy(alpha = 0.15f) to "🎯"
        Mood.CREATIVE -> MoodCreative.copy(alpha = 0.15f) to "💡"
        Mood.STRESSED -> MoodStressed.copy(alpha = 0.15f) to "⚡"
        Mood.NEUTRAL -> MoodNeutral.copy(alpha = 0.15f) to "😌"
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$emoji ${mood.displayName}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )
    }
}
