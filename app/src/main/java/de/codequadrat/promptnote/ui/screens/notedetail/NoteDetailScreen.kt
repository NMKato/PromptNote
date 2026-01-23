/**
 * NoteDetailScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 21.01.26 - AI Suggestions Integration
 * Updated: 21.01.26 - Layout Fix: Scrollbarer Content
 * Updated: 22.01.26 - Full Screen Scroll bis Safe Area
 *
 * Beschreibung: Detail-Ansicht einer Notiz mit Inline-Bearbeitung.
 * Unterstuetzt Auto-Save, Mood-Aenderung, Favoriten, Loeschen und Add Point.
 * NEU: AI Smart Suggestions mit Privacy-First Anonymisierung.
 */

package de.codequadrat.promptnote.ui.screens.notedetail

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.ui.components.AITriggerButton
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.components.PIIPreviewDialog
import de.codequadrat.promptnote.ui.components.RejectReasonDialog
import de.codequadrat.promptnote.ui.components.ReminderDialog
import de.codequadrat.promptnote.ui.components.SuggestionsList
import de.codequadrat.promptnote.ui.components.SuggestionsListState
import de.codequadrat.promptnote.ui.screens.home.components.MoodChangeDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.AddPointSheet
import de.codequadrat.promptnote.ui.screens.notedetail.components.DeleteConfirmDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.NoteDetailTopBar
import de.codequadrat.promptnote.ui.screens.notedetail.components.NoteEditor
import de.codequadrat.promptnote.ui.screens.notedetail.components.TagInputDialog
import de.codequadrat.promptnote.ui.screens.notedetail.components.TagSection
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.glassColors
import kotlinx.coroutines.launch

// MARK: - NoteDetailScreen
/**
 * Detail-Screen fuer eine Notiz.
 *
 * @param viewModel ViewModel fuer State und Actions
 * @param onNavigateBack Callback zum Zuruecknavigieren
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    viewModel: NoteDetailViewModel,
    onNavigateBack: () -> Unit
) {
    // UI State sammeln
    val uiState by viewModel.uiState.collectAsState()
    
    // Context fuer Clipboard
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Snackbar Host
    val snackbarHostState = remember { SnackbarHostState() }

    // BottomSheet State (AddPoint)
    val addPointSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Back Handler - speichert vor dem Zurueckgehen
    BackHandler {
        viewModel.onBackNavigation()
        onNavigateBack()
    }

    // Navigiere zurueck wenn geloescht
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
    
    // Zeige AI Fehlermeldung als Snackbar
    LaunchedEffect(uiState.aiState.errorMessage) {
        uiState.aiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearAIError()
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
    
    // MARK: - AI Dialoge (NEU)
    
    // PII Preview Dialog
    if (uiState.aiState.showPreviewDialog && uiState.aiState.currentDigest != null) {
        PIIPreviewDialog(
            digest = uiState.aiState.currentDigest!!,
            piiMappings = uiState.aiState.currentMappings,
            onConfirm = viewModel::confirmAndGenerateSuggestions,
            onCancel = viewModel::dismissPreviewDialog
        )
    }
    
    // Reject Reason Dialog
    if (uiState.aiState.showRejectDialog) {
        RejectReasonDialog(
            onConfirm = viewModel::rejectSuggestion,
            onDismiss = viewModel::dismissRejectDialog
        )
    }

    // MARK: - Scaffold

    // App Background mit automatischem Light/Dark Mode
    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            // Deaktiviere Window Insets im Scaffold - wir handlen sie selbst
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                NoteDetailTopBar(
                    mood = uiState.currentMood,
                    isFavorite = uiState.isFavorite,
                    hasReminder = uiState.hasReminder,
                    isSaving = uiState.isSaving,
                    isCompleted = uiState.note?.isCompleted ?: false,
                    onCompletedClick = viewModel::toggleCompleted,

                    onBackClick = {
                        viewModel.onBackNavigation()
                        onNavigateBack()
                    },
                    onMoodClick = viewModel::openMoodDialog,
                    onFavoriteClick = viewModel::toggleFavorite,
                    onReminderClick = viewModel::openReminderDialog,
                    onDeleteClick = viewModel::openDeleteDialog
                )
            },
            floatingActionButton = {
                // FAB nur anzeigen wenn Notiz geladen und nicht neue leere Notiz
                if (!uiState.isLoading && !uiState.isNewNote) {
                    val glassTheme = MaterialTheme.glassColors
                    
                    // Kompakter Glass-FAB mit Navigation Bar Padding
                    Row(
                        modifier = Modifier
                            .navigationBarsPadding()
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
            snackbarHost = { 
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                ) 
            }
        ) { innerPadding ->
            NoteDetailContent(
                uiState = uiState,
                onTitleChange = viewModel::updateTitle,
                onBodyChange = viewModel::updateBody,
                onAddTagClick = viewModel::openTagDialog,
                onRemoveTag = viewModel::removeTagFromNote,
                onRequestAISuggestions = viewModel::requestAISuggestions,
                onAcceptSuggestion = viewModel::acceptSuggestion,
                onRejectSuggestion = viewModel::showRejectDialog,
                onCopyPrompt = { suggestion ->
                    val promptText = viewModel.getPromptTextForCopy(suggestion)
                    copyToClipboard(context, promptText)
                    scope.launch {
                        snackbarHostState.showSnackbar("Prompt in Zwischenablage kopiert")
                    }
                },
                onDeleteSuggestion = viewModel::deleteSuggestion,
                onClearAllSuggestions = viewModel::clearAllSuggestions,
                // Nur Top-Padding von TopBar, nicht Bottom
                modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
            )
        }
    }
}

// MARK: - Helper Function

/**
 * Kopiert Text in die Zwischenablage.
 */
private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("PromptNote Prompt", text)
    clipboard.setPrimaryClip(clip)
}

// MARK: - NoteDetailContent
/**
 * Content fuer den Note Detail Screen.
 * Full Screen Scroll bis zu den System Navigation Buttons.
 */
@Composable
private fun NoteDetailContent(
    uiState: NoteDetailUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onAddTagClick: () -> Unit,
    onRemoveTag: (de.codequadrat.promptnote.domain.model.Tag) -> Unit,
    onRequestAISuggestions: () -> Unit,
    onAcceptSuggestion: (Suggestion) -> Unit,
    onRejectSuggestion: (Suggestion) -> Unit,
    onCopyPrompt: (Suggestion) -> Unit,
    onDeleteSuggestion: (Suggestion) -> Unit,
    onClearAllSuggestions: () -> Unit,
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
    
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding()
    ) {

        // Meta Info (nur wenn nicht neu)
        if (!uiState.isNewNote && uiState.createdAtFormatted.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Zeile 1: Erstellt und Bearbeitet
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                }
                
                // Zeile 2: Punkte (nur wenn vorhanden)
                if (uiState.pointCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${uiState.pointCount} ${if (uiState.pointCount == 1) "Punkt" else "Punkte"}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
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
        
        // MARK: - AI Trigger Button
        AITriggerButton(
            isVisible = uiState.showAITrigger,
            isLoading = uiState.aiState.isLoading,
            isEnabled = !uiState.aiState.isLoading,
            onClick = onRequestAISuggestions,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .align(Alignment.CenterHorizontally)
        )

        // Editor (nutzt natuerliche Hoehe, kein weight)
        NoteEditor(
            title = uiState.title,
            body = uiState.body,
            onTitleChange = onTitleChange,
            onBodyChange = onBodyChange
        )
        
        // MARK: - PromptNote AI Section
        if (uiState.aiState.hasSuggestions || uiState.aiState.isLoading) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Suggestions List mit Swipe-to-Delete
            SuggestionsList(
                state = when {
                    uiState.aiState.isLoading -> SuggestionsListState.Loading
                    uiState.aiState.suggestions.isEmpty() -> SuggestionsListState.Idle
                    else -> SuggestionsListState.Success(uiState.aiState.suggestions)
                },
                onAccept = onAcceptSuggestion,
                onReject = onRejectSuggestion,
                onCopyPrompt = onCopyPrompt,
                onDelete = onDeleteSuggestion,
                onClearAll = onClearAllSuggestions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
        
        // Bottom Spacer - fuer FAB und Navigation Bar
        // Nutze navigationBarsPadding() fuer dynamische Hoehe
        Spacer(
            modifier = Modifier
                .height(80.dp) // Platz fuer FAB
                .navigationBarsPadding() // Plus Navigation Bar
        )
    }
}
