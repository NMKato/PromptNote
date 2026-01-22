/**
 * NoteDetailTopBar.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Top App Bar für den Note Detail Screen.
 * Enthält Back-Button und Action-Icons für Mood, Favorit, Reminder, Löschen.
 */

package de.codequadrat.promptnote.ui.screens.notedetail.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.FavoriteInactive
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.ReminderActive

// MARK: - NoteDetailTopBar
/**
 * Top App Bar für den Note Detail Screen.
 *
 * @param mood Aktueller Mood der Notiz
 * @param isFavorite Ob die Notiz ein Favorit ist
 * @param hasReminder Ob die Notiz einen Reminder hat
 * @param isSaving Ob gerade gespeichert wird
 * @param onBackClick Callback für Zurück-Button
 * @param onMoodClick Callback für Mood-Button
 * @param onFavoriteClick Callback für Favorit-Button
 * @param onReminderClick Callback für Reminder-Button
 * @param onDeleteClick Callback für Löschen-Button
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailTopBar(
    mood: Mood,
    isFavorite: Boolean,
    hasReminder: Boolean,
    isSaving: Boolean,

    // completed State + action
    isCompleted: Boolean,
    onCompletedClick: () -> Unit,

    onBackClick: () -> Unit,
    onMoodClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onReminderClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    TopAppBar(
        title = {
            // Saving Indicator
            if (isSaving) {
                Text(
                    text = "Speichern...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            IconButton(onClick = onCompletedClick) {
                Icon(
                    imageVector = if (isCompleted)
                        Icons.Filled.CheckCircle
                    else
                        Icons.Filled.Done,
                    contentDescription = if (isCompleted) "Erledigt" else "Als erledigt markieren"
                )
            }
            // Mood Chip
            MoodChipSmall(
                mood = mood,
                onClick = onMoodClick
            )
            
            Spacer(modifier = Modifier.width(4.dp))
            
            // Favorite Button
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "Aus Favoriten entfernen" else "Zu Favoriten hinzufügen",
                    tint = if (isFavorite) FavoriteActive else FavoriteInactive
                )
            }
            
            // Reminder Button
            IconButton(onClick = onReminderClick) {
                Icon(
                    imageVector = if (hasReminder) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                    contentDescription = if (hasReminder) "Reminder bearbeiten" else "Reminder setzen",
                    tint = if (hasReminder) ReminderActive else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Delete Button
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Notiz löschen",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// MARK: - MoodChipSmall
/**
 * Kleiner Mood-Chip für die Top Bar.
 */
@Composable
private fun MoodChipSmall(
    mood: Mood,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = mood.color.copy(alpha = 0.15f),
        animationSpec = tween(200),
        label = "backgroundColor"
    )
    
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = mood.color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Custom Mood Icon (Original PNG mit Details)
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(32.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = mood.displayName,
            style = MaterialTheme.typography.labelMedium,
            color = mood.color
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true)
@Composable
private fun NoteDetailTopBarPreview() {
    PromptNoteTheme {
        NoteDetailTopBar(
            mood = Mood.FOCUSED,
            isFavorite = true,
            hasReminder = false,
            isSaving = false,
            isCompleted = true,
            onCompletedClick = {},
            onBackClick = {},
            onMoodClick = {},
            onFavoriteClick = {},
            onReminderClick = {},
            onDeleteClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoteDetailTopBarSavingPreview() {
    PromptNoteTheme {
        NoteDetailTopBar(
            mood = Mood.CREATIVE,
            isFavorite = false,
            hasReminder = true,
            isSaving = true,
            isCompleted = true,
            onCompletedClick = {},
            onBackClick = {},
            onMoodClick = {},
            onFavoriteClick = {},
            onReminderClick = {},
            onDeleteClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoteDetailTopBarDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        NoteDetailTopBar(
            mood = Mood.STRESSED,
            isFavorite = true,
            hasReminder = true,
            isSaving = false,
            isCompleted = true,
            onCompletedClick = {},
            onBackClick = {},
            onMoodClick = {},
            onFavoriteClick = {},
            onReminderClick = {},
            onDeleteClick = {}
        )
    }
}
