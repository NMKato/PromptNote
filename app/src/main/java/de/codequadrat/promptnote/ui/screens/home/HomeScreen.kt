/**
 * HomeScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Home-Screen von PromptNote.
 * Zeigt aktuellen Mood, letzte Notizen und Quick-Actions.
 */

package de.codequadrat.promptnote.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.screens.home.components.EmptyState
import de.codequadrat.promptnote.ui.screens.home.components.MoodChangeDialog
import de.codequadrat.promptnote.ui.screens.home.components.MoodHeader
import de.codequadrat.promptnote.ui.screens.home.components.RecentNotesList
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import java.time.LocalDateTime

// MARK: - HomeScreen
/**
 * Home-Screen der App.
 *
 * @param viewModel ViewModel für State und Actions
 * @param onNoteClick Callback wenn auf eine Notiz geklickt wird
 * @param onCreateNoteClick Callback wenn eine neue Notiz erstellt werden soll
 * @param onSeeAllNotesClick Callback wenn auf "Alle anzeigen" geklickt wird
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNoteClick: (Long) -> Unit,
    onCreateNoteClick: () -> Unit,
    onSeeAllNotesClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    HomeContent(
        uiState = uiState,
        onMoodChangeClick = viewModel::openMoodDialog,
        onMoodSelected = viewModel::changeMood,
        onMoodDialogDismiss = viewModel::closeMoodDialog,
        onNoteClick = onNoteClick,
        onFavoriteClick = viewModel::toggleFavorite,
        onCreateNoteClick = onCreateNoteClick,
        onSeeAllNotesClick = onSeeAllNotesClick
    )
}

// MARK: - HomeContent
/**
 * Stateless Content für den Home-Screen.
 */
@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onMoodChangeClick: () -> Unit,
    onMoodSelected: (Mood) -> Unit,
    onMoodDialogDismiss: () -> Unit,
    onNoteClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    onCreateNoteClick: () -> Unit,
    onSeeAllNotesClick: () -> Unit
) {
    // Mood Change Dialog
    if (uiState.showMoodDialog) {
        MoodChangeDialog(
            currentMood = uiState.currentMood,
            onMoodSelected = onMoodSelected,
            onDismiss = onMoodDialogDismiss
        )
    }
    
    // Loading State
    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
        }
        return
    }
    
    // Content
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // Mood Header
        MoodHeader(
            greeting = uiState.greeting,
            currentMood = uiState.currentMood,
            onMoodChangeClick = onMoodChangeClick
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Recent Notes oder Empty State
        if (uiState.recentNotes.isEmpty()) {
            EmptyState(
                onCreateNoteClick = onCreateNoteClick
            )
        } else {
            RecentNotesList(
                notes = uiState.recentNotes,
                onNoteClick = onNoteClick,
                onFavoriteClick = onFavoriteClick,
                onSeeAllClick = onSeeAllNotesClick
            )
        }
        
        // Bottom padding für FAB
        Spacer(modifier = Modifier.height(80.dp))
    }
}

// MARK: - Previews
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    PromptNoteTheme {
        HomeContent(
            uiState = HomeUiState(
                currentMood = Mood.FOCUSED,
                greeting = "Guten Morgen",
                isLoading = false,
                recentNotes = listOf(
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
                        body = "• Einkaufen\n• Sport",
                        mood = Mood.NEUTRAL,
                        updatedAt = LocalDateTime.now().minusDays(1)
                    )
                )
            ),
            onMoodChangeClick = {},
            onMoodSelected = {},
            onMoodDialogDismiss = {},
            onNoteClick = {},
            onFavoriteClick = {},
            onCreateNoteClick = {},
            onSeeAllNotesClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenEmptyPreview() {
    PromptNoteTheme {
        HomeContent(
            uiState = HomeUiState(
                currentMood = Mood.NEUTRAL,
                greeting = "Guten Tag",
                isLoading = false,
                recentNotes = emptyList()
            ),
            onMoodChangeClick = {},
            onMoodSelected = {},
            onMoodDialogDismiss = {},
            onNoteClick = {},
            onFavoriteClick = {},
            onCreateNoteClick = {},
            onSeeAllNotesClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        HomeContent(
            uiState = HomeUiState(
                currentMood = Mood.CREATIVE,
                greeting = "Guten Abend",
                isLoading = false,
                recentNotes = listOf(
                    Note(
                        id = 1,
                        title = "Abendgedanken",
                        body = "Heute war ein guter Tag",
                        mood = Mood.CREATIVE,
                        updatedAt = LocalDateTime.now().minusMinutes(30)
                    )
                )
            ),
            onMoodChangeClick = {},
            onMoodSelected = {},
            onMoodDialogDismiss = {},
            onNoteClick = {},
            onFavoriteClick = {},
            onCreateNoteClick = {},
            onSeeAllNotesClick = {}
        )
    }
}
