/**
 * NotesListScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 * Updated: 21.01.26 - Back-Button fuer Navigation von Home
 *
 * Beschreibung: Vollstaendige Notizliste mit Suche, Filter und Swipe-Gesten.
 * Features:
 * - Volltextsuche mit Debounce 300ms
 * - Filter nach Mood und Favoriten
 * - LazyColumn fuer Performance bei 100+ Notizen
 * - Swipe-Left: Loeschen mit Undo
 * - Swipe-Right: Favorit Toggle
 * - Optionaler Back-Button (wenn von Home navigiert)
 */

package de.codequadrat.promptnote.ui.screens.noteslist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.screens.noteslist.components.EmptyNotesState
import de.codequadrat.promptnote.ui.screens.noteslist.components.EmptySearchState
import de.codequadrat.promptnote.ui.screens.noteslist.components.FilterChipsRow
import de.codequadrat.promptnote.ui.screens.noteslist.components.SearchBar
import de.codequadrat.promptnote.ui.screens.noteslist.components.SwipeableNoteCard
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - NotesListScreen

/**
 * Hauptscreen fuer die Notizliste mit Suche und Filter.
 *
 * @param viewModel ViewModel fuer State und Actions
 * @param onNoteClick Callback wenn eine Notiz getippt wird
 * @param onNavigateBack Optional: Callback fuer Zurueck-Navigation (zeigt Back-Button wenn nicht null)
 * @param modifier Modifier fuer das Layout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    viewModel: NotesListViewModel,
    onNoteClick: (Long) -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // MARK: - State
    
    val notes by viewModel.notes.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val glassTheme = MaterialTheme.glassColors
    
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
    
    // App Background mit automatischem Light/Dark Mode
    AppBackground {
        Scaffold(
            modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            topBar = {
                NotesListTopBar(
                    noteCount = notes.size,
                    hasFilters = filterState.hasActiveFilters,
                    onNavigateBack = onNavigateBack,
                    scrollBehavior = scrollBehavior
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // MARK: - Search Bar
            
            SearchBar(
                query = filterState.searchQuery,
                onQueryChange = viewModel::updateSearchQuery,
                onClear = viewModel::clearSearch,
                onFocusChange = viewModel::setSearchActive,
                isActive = uiState.isSearchActive
            )
            
            // MARK: - Filter Chips
            
            FilterChipsRow(
                selectedMood = filterState.moodFilter,
                favoritesOnly = filterState.favoritesOnly,
                onMoodClick = viewModel::toggleMoodFilter,
                onFavoritesClick = viewModel::toggleFavoritesFilter
            )
            
            // MARK: - Content
            
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    // Keine Notizen und keine Filter
                    notes.isEmpty() && !filterState.hasActiveFilters -> {
                        EmptyNotesState()
                    }
                    
                    // Keine Ergebnisse mit Filter
                    notes.isEmpty() && filterState.hasActiveFilters -> {
                        EmptySearchState(
                            searchQuery = filterState.searchQuery,
                            hasFilters = filterState.hasActiveFilters,
                            onClearFilters = viewModel::clearAllFilters
                        )
                    }
                    
                    // Notizliste
                    else -> {
                        NotesLazyColumn(
                            notes = notes,
                            onNoteClick = onNoteClick,
                            onDelete = viewModel::deleteNote,
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }
                }
            }
        }
        }
    }
}

// MARK: - TopBar

/**
 * TopBar mit Titel, Notiz-Anzahl und optionalem Back-Button (Glass Design).
 *
 * @param noteCount Anzahl der angezeigten Notizen
 * @param hasFilters Ob Filter aktiv sind
 * @param onNavigateBack Optional: Callback fuer Zurueck-Button
 * @param scrollBehavior Scroll-Verhalten fuer Collapse-Effekt
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesListTopBar(
    noteCount: Int,
    hasFilters: Boolean,
    onNavigateBack: (() -> Unit)?,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior
) {
    val glassTheme = MaterialTheme.glassColors
    
    TopAppBar(
        navigationIcon = {
            // Zeige Back-Button nur wenn onNavigateBack nicht null ist
            if (onNavigateBack != null) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Zurueck",
                        tint = glassTheme.textPrimary
                    )
                }
            }
        },
        title = {
            Column {
                Text(
                    text = "Notizen",
                    fontWeight = FontWeight.Bold,
                    color = glassTheme.textPrimary
                )
                if (hasFilters) {
                    Text(
                        text = "$noteCount Ergebnis${if (noteCount != 1) "se" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glassTheme.textTertiary
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
        ),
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
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 88.dp
        ),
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
