/**
 * NotesListScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Vollstaendige Notizliste mit Swipe-Gesten.
 * Features:
 * - LazyColumn fuer Performance bei 100+ Notizen
 * - Swipe-Left: Loeschen mit Undo
 * - Swipe-Right: Favorit Toggle
 * - Sortierung nach updatedAt (neueste zuerst)
 */

package de.codequadrat.promptnote.ui.screens.noteslist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.screens.noteslist.components.EmptyNotesState
import de.codequadrat.promptnote.ui.screens.noteslist.components.SwipeableNoteCard

// MARK: - NotesListScreen

/**
 * Hauptscreen fuer die Notizliste.
 *
 * @param viewModel ViewModel fuer State und Actions
 * @param onNoteClick Callback wenn eine Notiz getippt wird
 * @param modifier Modifier fuer das Layout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    viewModel: NotesListViewModel,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    // MARK: - State
    
    val notes by viewModel.notes.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    
    // MARK: - Undo Snackbar Effect
    
    LaunchedEffect(uiState.showUndoSnackbar) {
        if (uiState.showUndoSnackbar) {
            val result = snackbarHostState.showSnackbar(
                message = "Notiz geloescht",
                actionLabel = "Rueckgaengig",
                duration = SnackbarDuration.Short
            )
            when (result) {
                SnackbarResult.ActionPerformed -> viewModel.undoDelete()
                SnackbarResult.Dismissed -> viewModel.dismissSnackbar()
            }
        }
    }
    
    // MARK: - UI
    
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            NotesListTopBar(
                noteCount = notes.size,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (notes.isEmpty()) {
                // Leerer Zustand
                EmptyNotesState()
            } else {
                // Notizliste
                NotesLazyColumn(
                    notes = notes,
                    onNoteClick = onNoteClick,
                    onDelete = { note -> viewModel.deleteNote(note) },
                    onToggleFavorite = { note -> viewModel.toggleFavorite(note) }
                )
            }
        }
    }
}

// MARK: - TopBar

/**
 * TopBar mit Titel und Notiz-Anzahl.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesListTopBar(
    noteCount: Int,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior
) {
    TopAppBar(
        title = {
            Text(
                text = if (noteCount > 0) "Notizen ($noteCount)" else "Notizen",
                fontWeight = FontWeight.Bold
            )
        },
        scrollBehavior = scrollBehavior
    )
}

// MARK: - Notes LazyColumn

/**
 * Performante Liste mit LazyColumn.
 * Key-basiert fuer smooth animations bei Aenderungen.
 */
@Composable
private fun NotesLazyColumn(
    notes: List<de.codequadrat.promptnote.domain.model.Note>,
    onNoteClick: (Long) -> Unit,
    onDelete: (de.codequadrat.promptnote.domain.model.Note) -> Unit,
    onToggleFavorite: (de.codequadrat.promptnote.domain.model.Note) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = notes,
            key = { note -> note.id }
        ) { note ->
            SwipeableNoteCard(
                note = note,
                onNoteClick = { onNoteClick(note.id) },
                onDelete = { onDelete(note) },
                onToggleFavorite = { onToggleFavorite(note) }
            )
        }
    }
}
