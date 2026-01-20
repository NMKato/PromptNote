/**
 * NoteDetailScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Detail-Ansicht einer Notiz mit Inline-Bearbeitung.
 * Unterstützt Auto-Save, Mood-Änderung, Favoriten, Löschen und Add Point.
 */

package de.codequadrat.promptnote.ui.screens.notedetail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.screens.home.components.MoodChangeDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.AddPointSheet
import de.codequadrat.promptnote.ui.screens.notedetail.components.DeleteConfirmDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.NoteDetailTopBar
import de.codequadrat.promptnote.ui.screens.notedetail.components.NoteEditor
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import java.time.LocalDateTime

// MARK: - NoteDetailScreen
/**
 * Detail-Screen für eine Notiz.
 *
 * @param viewModel ViewModel für State und Actions
 * @param onNavigateBack Callback zum Zurücknavigieren
 * @param onReminderClick Callback für Reminder-Button
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    viewModel: NoteDetailViewModel,
    onNavigateBack: () -> Unit,
    onReminderClick: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val addPointSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    // Back Handler - speichert vor dem Zurückgehen
    BackHandler {
        viewModel.onBackNavigation()
        onNavigateBack()
    }
    
    // Navigiere zurück wenn gelöscht
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onNavigateBack()
        }
    }
    
    // Zeige Fehlermeldung
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }
    
    // Dialoge
    if (uiState.showDeleteDialog) {
        DeleteConfirmDialog(
            noteTitle = uiState.title.ifBlank { null },
            onConfirm = viewModel::deleteNote,
            onDismiss = viewModel::closeDeleteDialog
        )
    }
    
    if (uiState.showMoodDialog) {
        MoodChangeDialog(
            currentMood = uiState.currentMood,
            onMoodSelected = viewModel::changeMood,
            onDismiss = viewModel::closeMoodDialog
        )
    }
    
    // Add Point Sheet
    if (uiState.showAddPointSheet) {
        AddPointSheet(
            onAddPoint = viewModel::addPoint,
            onDismiss = viewModel::closeAddPointSheet,
            sheetState = addPointSheetState
        )
    }
    
    Scaffold(
        topBar = {
            NoteDetailTopBar(
                mood = uiState.currentMood,
                isFavorite = uiState.isFavorite,
                hasReminder = uiState.hasReminder,
                isSaving = uiState.isSaving,
                onBackClick = {
                    viewModel.onBackNavigation()
                    onNavigateBack()
                },
                onMoodClick = viewModel::openMoodDialog,
                onFavoriteClick = viewModel::toggleFavorite,
                onReminderClick = {
                    uiState.note?.id?.let { noteId ->
                        if (noteId != 0L) {
                            onReminderClick(noteId)
                        }
                    }
                },
                onDeleteClick = viewModel::openDeleteDialog
            )
        },
        floatingActionButton = {
            // FAB nur anzeigen wenn Notiz geladen und nicht neue leere Notiz
            if (!uiState.isLoading && !uiState.isNewNote) {
                ExtendedFloatingActionButton(
                    onClick = viewModel::openAddPointSheet,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Punkt hinzufügen",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NoteDetailContent(
            uiState = uiState,
            onTitleChange = viewModel::updateTitle,
            onBodyChange = viewModel::updateBody,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// MARK: - NoteDetailContent
/**
 * Content für den Note Detail Screen.
 */
@Composable
private fun NoteDetailContent(
    uiState: NoteDetailUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Loading State
    if (uiState.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
        }
        return
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Meta Info
        if (!uiState.isNewNote && uiState.createdAtFormatted.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Erstellt: ${uiState.createdAtFormatted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                if (uiState.updatedAtFormatted != uiState.createdAtFormatted) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Bearbeitet: ${uiState.updatedAtFormatted}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Punkt-Anzahl anzeigen wenn > 0
                if (uiState.pointCount > 0) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "${uiState.pointCount} Punkte",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        
        // Editor
        NoteEditor(
            title = uiState.title,
            body = uiState.body,
            onTitleChange = onTitleChange,
            onBodyChange = onBodyChange,
            modifier = Modifier.weight(1f)
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteDetailScreenPreview() {
    PromptNoteTheme {
        NoteDetailContent(
            uiState = NoteDetailUiState(
                isLoading = false,
                note = Note(
                    id = 1,
                    title = "Meeting Notes",
                    body = "• Projekt-Timeline besprechen\n• Budget-Planung\n• Team-Aufstellung klären",
                    mood = Mood.FOCUSED,
                    isFavorite = true,
                    createdAt = LocalDateTime.now().minusDays(2),
                    updatedAt = LocalDateTime.now().minusHours(1)
                ),
                title = "Meeting Notes",
                body = "• Projekt-Timeline besprechen\n• Budget-Planung\n• Team-Aufstellung klären"
            ),
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteDetailScreenWithPointsPreview() {
    PromptNoteTheme {
        NoteDetailContent(
            uiState = NoteDetailUiState(
                isLoading = false,
                note = Note(
                    id = 1,
                    title = "Ideen für das Wochenende",
                    body = "• Wandern gehen\n• Neues Restaurant ausprobieren\n• Buch fertig lesen\n• Freunde treffen\n• Kochen lernen",
                    mood = Mood.CREATIVE,
                    createdAt = LocalDateTime.now().minusDays(1),
                    updatedAt = LocalDateTime.now()
                ),
                title = "Ideen für das Wochenende",
                body = "• Wandern gehen\n• Neues Restaurant ausprobieren\n• Buch fertig lesen\n• Freunde treffen\n• Kochen lernen"
            ),
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteDetailScreenDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        NoteDetailContent(
            uiState = NoteDetailUiState(
                isLoading = false,
                note = Note(
                    id = 1,
                    title = "Abendgedanken",
                    body = "• Tag war produktiv\n• Morgen früh aufstehen",
                    mood = Mood.NEUTRAL,
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now()
                ),
                title = "Abendgedanken",
                body = "• Tag war produktiv\n• Morgen früh aufstehen"
            ),
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}
