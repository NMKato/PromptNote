package de.codequadrat.promptnote.ui.screens.reminder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.components.NoteCard
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// MARK: - ReminderScreen
/**
 * Screen: Zeigt alle Notizen mit aktiven Remindern an.
 *
 * @param viewModel ReminderViewModel
 * @param onNoteClick Klick auf eine Notiz (öffnet Detail)
 */
@Composable
fun ReminderScreen(
    viewModel: ReminderViewModel,
    onNoteClick: (Long) -> Unit
) {
    val notes by viewModel.notesWithActiveReminders.collectAsState()

    // App Background mit automatischem Light/Dark Mode
    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Reminder",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Notizen mit aktiven Erinnerungen",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (notes.isEmpty()) {
                Text(
                    text = "Keine aktiven Reminder vorhanden.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notes) { note ->
                        ReminderNoteCard(
                            note = note,
                            onClick = { onNoteClick(note.id) }
                        )
                    }
                }
            }
        }
    }
}

// MARK: - UI Helper
/**
 * Baut eine NoteCard für den Reminder Screen.
 */
@Composable
private fun ReminderNoteCard(
    note: Note,
    onClick: () -> Unit
) {
    NoteCard(
        title = note.title,
        body = note.body,
        mood = note.mood,
        timestamp = formatReminderTimestamp(note.reminderAt),
        isFavorite = note.isFavorite,
        hasReminder = note.reminderAt != null && note.reminderAt.isAfter(LocalDateTime.now()),
        tags = note.tags.map { it.name },
        onClick = onClick,
        onFavoriteClick = null // optional: hier könnte man Favorit togglen, wenn gewünscht
    )
}

/**
 * Formatiert den Reminder-Zeitpunkt für die Card.
 */
private fun formatReminderTimestamp(reminderAt: LocalDateTime?): String {
    if (reminderAt == null) return ""
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
    return "⏰ ${reminderAt.format(formatter)}"
}
