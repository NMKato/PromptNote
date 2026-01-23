/**
 * DayDetailSheet.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 23.01.26
 *
 * Beschreibung: Bottom Sheet fuer Tages-Details.
 * Zeigt alle Notizen eines ausgewaehlten Tages.
 * Mit Glass Design und Animationen.
 */

package de.codequadrat.promptnote.ui.screens.calendar.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// =============================================================================
// MARK: - DayDetailSheet
// =============================================================================

/**
 * Bottom Sheet fuer Tages-Details.
 *
 * @param isVisible Ob das Sheet sichtbar ist
 * @param selectedDate Das ausgewaehlte Datum
 * @param notes Notizen fuer diesen Tag
 * @param onDismiss Callback zum Schliessen
 * @param onNoteClick Callback wenn auf Notiz geklickt wird
 */
@Composable
fun DayDetailSheet(
    isVisible: Boolean,
    selectedDate: LocalDate?,
    notes: List<Note>,
    onDismiss: () -> Unit,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    val sheetBackground = if (isDarkTheme) {
        Color(0xFF1A1F2C)
    } else {
        Color.White
    }
    
    AnimatedVisibility(
        visible = isVisible && selectedDate != null,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMedium)
        ) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(sheetBackground)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassPrimary.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
            ) {
                // Handle Bar
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .align(Alignment.CenterHorizontally)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(glassTheme.textTertiary.copy(alpha = 0.3f))
                )
                
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    selectedDate?.let { date ->
                        Column {
                            Text(
                                text = date.dayOfWeek.getDisplayName(
                                    TextStyle.FULL,
                                    Locale.GERMAN
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = glassTheme.textPrimary
                            )
                            Text(
                                text = date.format(
                                    DateTimeFormatter.ofPattern("d. MMMM yyyy", Locale.GERMAN)
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = glassTheme.textSecondary
                            )
                        }
                    }
                    
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Schließen",
                            tint = glassTheme.textSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Notizen-Liste oder Empty State
                if (notes.isEmpty()) {
                    EmptyDayState()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(notes, key = { it.id }) { note ->
                            DayNoteCard(
                                note = note,
                                selectedDate = selectedDate,
                                onClick = { onNoteClick(note.id) }
                            )
                        }
                        
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

// =============================================================================
// MARK: - DayNoteCard
// =============================================================================

/**
 * Notiz-Karte im Tages-Detail.
 */
@Composable
private fun DayNoteCard(
    note: Note,
    selectedDate: LocalDate?,
    onClick: () -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    val cardBackground = if (isDarkTheme) {
        Color(0xFF252B3B)
    } else {
        Color(0xFFF5F7FA)
    }
    
    // Bestimme die Art der Aktivitaet
    val isCreated = note.createdAt.toLocalDate() == selectedDate
    val isDeadline = note.reminderAt?.toLocalDate() == selectedDate
    val isCompleted = note.completedAt?.toLocalDate() == selectedDate
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cardBackground)
            .border(
                width = 1.dp,
                color = when {
                    isDeadline -> GlassError.copy(alpha = 0.3f)
                    isCompleted -> GlassSuccess.copy(alpha = 0.3f)
                    else -> note.mood.color.copy(alpha = 0.3f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top
        ) {
            // Mood Icon
            Image(
                painter = painterResource(id = note.mood.iconResId),
                contentDescription = note.mood.displayName,
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                // Titel
                Text(
                    text = note.displayTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = glassTheme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Preview
                if (note.bodyPreview.isNotBlank()) {
                    Text(
                        text = note.bodyPreview,
                        style = MaterialTheme.typography.bodySmall,
                        color = glassTheme.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Tags/Status
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Aktivitaets-Tag
                    when {
                        isCreated -> {
                            ActivityTag(
                                icon = Icons.Default.Event,
                                text = "Erstellt ${formatTime(note.createdAt)}",
                                color = GlassPrimary
                            )
                        }
                        isCompleted -> {
                            ActivityTag(
                                icon = Icons.Default.CheckCircle,
                                text = "Erledigt",
                                color = GlassSuccess
                            )
                        }
                        isDeadline -> {
                            ActivityTag(
                                icon = Icons.Default.Schedule,
                                text = "Deadline",
                                color = GlassError
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// MARK: - ActivityTag
// =============================================================================

/**
 * Kleines Tag fuer Aktivitaetstyp.
 */
@Composable
private fun ActivityTag(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = color
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

// =============================================================================
// MARK: - EmptyDayState
// =============================================================================

/**
 * Empty State wenn keine Notizen am Tag.
 */
@Composable
private fun EmptyDayState() {
    val glassTheme = MaterialTheme.glassColors
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(GlassPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Event,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = GlassPrimary.copy(alpha = 0.5f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Keine Aktivität",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = glassTheme.textPrimary.copy(alpha = 0.7f)
        )
        
        Text(
            text = "An diesem Tag wurden keine Notizen erstellt",
            style = MaterialTheme.typography.bodySmall,
            color = glassTheme.textSecondary
        )
    }
}

// =============================================================================
// MARK: - Helper
// =============================================================================

private fun formatTime(dateTime: LocalDateTime): String {
    return dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
}

// =============================================================================
// MARK: - Previews
// =============================================================================

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun DayDetailSheetDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        DayDetailSheet(
            isVisible = true,
            selectedDate = LocalDate.now(),
            notes = listOf(
                Note(
                    id = 1,
                    title = "Meeting Notizen",
                    body = "Wichtige Punkte aus dem Meeting",
                    mood = Mood.FOCUSED,
                    createdAt = LocalDateTime.now()
                ),
                Note(
                    id = 2,
                    title = "Projekt Deadline",
                    body = "App fertigstellen",
                    mood = Mood.STRESSED,
                    reminderAt = LocalDateTime.now()
                )
            ),
            onDismiss = {},
            onNoteClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun DayDetailSheetEmptyPreview() {
    PromptNoteTheme(darkTheme = false) {
        DayDetailSheet(
            isVisible = true,
            selectedDate = LocalDate.now(),
            notes = emptyList(),
            onDismiss = {},
            onNoteClick = {}
        )
    }
}
