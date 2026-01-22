package de.codequadrat.promptnote.ui.screens.completed.components


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CompletedNotesScreen(
    viewModel: CompletedNotesViewModel,
    onBack: () -> Unit,
    onNoteClick: (Long) -> Unit
) {
    val notes by viewModel.completedNotes.collectAsState()
    val selected by viewModel.selected.collectAsState()

    val selectionMode = selected.isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectionMode) "${selected.size} ausgewählt" else "Erledigt") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectionMode) viewModel.clearSelection() else onBack()
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (!selectionMode) {
                        IconButton(onClick = { viewModel.deleteAllCompleted() }) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Alle löschen")
                        }
                    } else {
                        IconButton(onClick = { viewModel.selectAll(notes.map { it.id }) }) {
                            Icon(Icons.Filled.SelectAll, contentDescription = "Alle auswählen")
                        }
                        IconButton(onClick = { viewModel.deleteSelected() }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Ausgewählte löschen")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (notes.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Noch keine erledigten Notizen")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(notes, key = { it.id }) { note ->
                    val isSelected = note.id in selected

                    // Long-press startet Multi-Select
                    ListItem(
                        headlineContent = { Text(note.displayTitle) },
                        supportingContent = { Text(note.bodyPreview) },
                        leadingContent = {
                            if (selectionMode) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { viewModel.toggleSelection(note.id) }
                                )
                            } else {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (selectionMode) viewModel.toggleSelection(note.id)
                                    else onNoteClick(note.id)
                                },
                                onLongClick = { viewModel.toggleSelection(note.id) }
                            )
                    )
                    Divider()
                }
            }
        }
    }
}