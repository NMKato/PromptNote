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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.components.ReminderDialog
import de.codequadrat.promptnote.ui.screens.home.components.MoodChangeDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.AddPointSheet
import de.codequadrat.promptnote.ui.screens.notedetail.components.DeleteConfirmDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.NoteDetailTopBar
import de.codequadrat.promptnote.ui.screens.notedetail.components.NoteEditor
import de.codequadrat.promptnote.ui.screens.notedetail.components.TagInputDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.TagSection
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - NoteDetailScreen
/**
 * Detail-Screen für eine Notiz.
 *
 * @param viewModel ViewModel für State und Actions
 * @param onNavigateBack Callback zum Zurücknavigieren
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    viewModel: NoteDetailViewModel,
    onNavigateBack: () -> Unit
) {
    // UI State sammeln
    val uiState by viewModel.uiState.collectAsState()

    // Snackbar Host
    val snackbarHostState = remember { SnackbarHostState() }

    // BottomSheet State (AddPoint)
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

    // Zeige Fehlermeldung als Snackbar
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    // MARK: - Dialoge

    // Delete Dialog
    if (uiState.showDeleteDialog) {
        DeleteConfirmDialog(
            noteTitle = uiState.title.ifBlank { null },
            onConfirm = viewModel::deleteNote,
            onDismiss = viewModel::closeDeleteDialog
        )
    }

    // Mood Dialog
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

    // Reminder Dialog (T-017)
    if (uiState.showReminderDialog) {
        ReminderDialog(
            initialReminder = uiState.note?.reminderAt,
            onDismiss = viewModel::closeReminderDialog,
            onSave = viewModel::saveReminder,
            onDelete = if (uiState.hasReminder) viewModel::deleteReminder else null
        )
    }
    
    // Tag Dialog (T-016)
    if (uiState.showTagDialog) {
        TagInputDialog(
            existingTags = uiState.tags,
            allTags = uiState.allTags,
            onDismiss = viewModel::closeTagDialog,
            onAddTag = viewModel::addTagToNote,
            onRemoveTag = viewModel::removeTagFromNote
        )
    }

    // MARK: - Scaffold

    // App Background mit automatischem Light/Dark Mode
    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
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

                // ✅ Reminder Button öffnet den Dialog im ViewModel
                onReminderClick = viewModel::openReminderDialog,

                onDeleteClick = viewModel::openDeleteDialog
            )
        },
        floatingActionButton = {
            // FAB nur anzeigen wenn Notiz geladen und nicht neue leere Notiz
            if (!uiState.isLoading && !uiState.isNewNote) {
                val glassTheme = MaterialTheme.glassColors
                
                // Kompakter Glass-FAB
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
                        )
                        .border(
                            width = 1.dp,
                            color = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clickable { viewModel.openAddPointSheet() }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = GlassPrimary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Punkt",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = GlassPrimary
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
            onAddTagClick = viewModel::openTagDialog,
            onRemoveTag = viewModel::removeTagFromNote,
            modifier = Modifier.padding(innerPadding)
        )
    }
    }
}

// MARK: - NoteDetailContent
/**
 * Content fuer den Note Detail Screen.
 */
@Composable
private fun NoteDetailContent(
    uiState: NoteDetailUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onAddTagClick: () -> Unit,
    onRemoveTag: (de.codequadrat.promptnote.domain.model.Tag) -> Unit,
    modifier: Modifier = Modifier
) {
    // Loading State
    if (uiState.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {

        // Meta Info (nur wenn nicht neu)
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
        
        // Tag Section (T-016)
        TagSection(
            tags = uiState.tags,
            onAddTagClick = onAddTagClick,
            onRemoveTag = onRemoveTag
        )
        
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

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