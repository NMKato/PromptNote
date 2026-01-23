/**
 * CompletedNotesScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 22.01.26
 * Updated: 23.01.26 - Ultra Thin Glass Design
 *
 * Beschreibung: Screen für erledigte Notizen.
 * Zeigt alle als "completed" markierten Notizen.
 * Features: Multi-Select, Alle löschen, Einzeln löschen.
 */

package de.codequadrat.promptnote.ui.screens.completed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - CompletedNotesScreen
/**
 * Screen fuer erledigte Notizen.
 *
 * @param viewModel ViewModel fuer State und Actions
 * @param onBack Callback fuer Zurueck-Navigation
 * @param onNoteClick Callback wenn auf Notiz geklickt wird
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompletedNotesScreen(
    viewModel: CompletedNotesViewModel,
    onBack: () -> Unit,
    onNoteClick: (Long) -> Unit
) {
    val notes by viewModel.completedNotes.collectAsState()
    val selected by viewModel.selected.collectAsState()
    val selectionMode = selected.isNotEmpty()
    
    // Dialog States
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showDeleteSelectedDialog by remember { mutableStateOf(false) }
    
    val glassTheme = MaterialTheme.glassColors
    
    // Delete All Dialog
    if (showDeleteAllDialog) {
        DeleteAllConfirmDialog(
            count = notes.size,
            onConfirm = {
                viewModel.deleteAllCompleted()
                showDeleteAllDialog = false
            },
            onDismiss = { showDeleteAllDialog = false }
        )
    }
    
    // Delete Selected Dialog
    if (showDeleteSelectedDialog) {
        DeleteSelectedConfirmDialog(
            count = selected.size,
            onConfirm = {
                viewModel.deleteSelected()
                showDeleteSelectedDialog = false
            },
            onDismiss = { showDeleteSelectedDialog = false }
        )
    }
    
    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    title = {
                        if (selectionMode) {
                            Text(
                                text = "${selected.size} ausgewählt",
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Completed Icon
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(GlassSuccess.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = GlassSuccess
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                Column {
                                    Text(
                                        text = "Erledigt",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    if (notes.isNotEmpty()) {
                                        Text(
                                            text = "${notes.size} Notizen",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = glassTheme.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (selectionMode) viewModel.clearSelection() else onBack()
                            }
                        ) {
                            Icon(
                                imageVector = if (selectionMode) Icons.Default.Close else Icons.Default.ArrowBack,
                                contentDescription = if (selectionMode) "Auswahl aufheben" else "Zurück"
                            )
                        }
                    },
                    actions = {
                        if (!selectionMode && notes.isNotEmpty()) {
                            // Alle löschen Button
                            IconButton(onClick = { showDeleteAllDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "Alle löschen",
                                    tint = GlassError
                                )
                            }
                        } else if (selectionMode) {
                            // Alle auswählen
                            IconButton(onClick = { viewModel.selectAll(notes.map { it.id }) }) {
                                Icon(
                                    imageVector = Icons.Default.SelectAll,
                                    contentDescription = "Alle auswählen"
                                )
                            }
                            // Ausgewählte löschen
                            IconButton(onClick = { showDeleteSelectedDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Ausgewählte löschen",
                                    tint = GlassError
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { padding ->
            if (notes.isEmpty()) {
                // Empty State
                EmptyCompletedState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            } else {
                // Notes Liste
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                    
                    items(notes, key = { it.id }) { note ->
                        val isSelected = note.id in selected
                        
                        CompletedNoteCard(
                            note = note,
                            isSelected = isSelected,
                            selectionMode = selectionMode,
                            onClick = {
                                if (selectionMode) {
                                    viewModel.toggleSelection(note.id)
                                } else {
                                    onNoteClick(note.id)
                                }
                            },
                            onLongClick = { viewModel.toggleSelection(note.id) },
                            onCheckboxClick = { viewModel.toggleSelection(note.id) }
                        )
                    }
                    
                    item { 
                        Spacer(
                            modifier = Modifier
                                .height(80.dp)
                                .navigationBarsPadding()
                        ) 
                    }
                }
            }
        }
    }
}

// MARK: - CompletedNoteCard
/**
 * Karte für eine erledigte Notiz.
 * Ultra Thin Glass Design.
 */
@Composable
private fun CompletedNoteCard(
    note: Note,
    isSelected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheckboxClick: () -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    val cardBackground = if (isDarkTheme) {
        Color(0xFF1E2433)
    } else {
        Color.White
    }
    
    val borderColor = if (isSelected) {
        GlassPrimary.copy(alpha = 0.5f)
    } else {
        GlassSuccess.copy(alpha = 0.3f)
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBackground.copy(alpha = 0.9f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        borderColor,
                        borderColor.copy(alpha = 0.5f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox oder Completed Icon
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onCheckboxClick() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = GlassPrimary,
                        uncheckedColor = glassTheme.textSecondary
                    )
                )
            } else {
                // Grüner Check-Kreis
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GlassSuccess.copy(alpha = 0.15f))
                        .border(
                            width = 1.dp,
                            color = GlassSuccess.copy(alpha = 0.3f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = GlassSuccess
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = glassTheme.textPrimary.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = note.bodyPreview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glassTheme.textSecondary.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Completed Timestamp
                note.completedAt?.let { completedAt ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Erledigt: ${formatCompletedDate(completedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassSuccess.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

// MARK: - EmptyCompletedState
/**
 * Empty State wenn keine erledigten Notizen vorhanden.
 */
@Composable
private fun EmptyCompletedState(
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(GlassSuccess.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = GlassSuccess.copy(alpha = 0.5f)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Keine erledigten Notizen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = glassTheme.textPrimary.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Markiere Notizen als erledigt,\num sie hier zu sehen",
                style = MaterialTheme.typography.bodyMedium,
                color = glassTheme.textSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// MARK: - Delete Dialogs

@Composable
private fun DeleteAllConfirmDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val useVerticalLayout = configuration.screenWidthDp < 360
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.DeleteSweep,
                contentDescription = null,
                tint = GlassError,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Alle löschen?",
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = "Möchtest du wirklich alle $count erledigten Notizen unwiderruflich löschen?"
            )
        },
        confirmButton = {
            if (useVerticalLayout) {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = onConfirm) {
                        Text(
                            text = "Alle löschen",
                            color = GlassError,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Abbrechen",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                TextButton(onClick = onConfirm) {
                    Text(
                        text = "Alle löschen",
                        color = GlassError,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        dismissButton = {
            if (!useVerticalLayout) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Abbrechen",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    )
}

@Composable
private fun DeleteSelectedConfirmDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val useVerticalLayout = configuration.screenWidthDp < 360
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = GlassError,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Ausgewählte löschen?",
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = "Möchtest du wirklich $count ausgewählte Notizen unwiderruflich löschen?"
            )
        },
        confirmButton = {
            if (useVerticalLayout) {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = onConfirm) {
                        Text(
                            text = "Löschen",
                            color = GlassError,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Abbrechen",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                TextButton(onClick = onConfirm) {
                    Text(
                        text = "Löschen",
                        color = GlassError,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        dismissButton = {
            if (!useVerticalLayout) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Abbrechen",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    )
}

// MARK: - Helper

private fun formatCompletedDate(dateTime: java.time.LocalDateTime): String {
    val now = java.time.LocalDateTime.now()
    val date = dateTime.toLocalDate()
    val today = now.toLocalDate()
    
    return when {
        date == today -> "Heute um ${dateTime.hour}:${dateTime.minute.toString().padStart(2, '0')}"
        date == today.minusDays(1) -> "Gestern"
        date.isAfter(today.minusDays(7)) -> "${java.time.temporal.ChronoUnit.DAYS.between(date, today)} Tage her"
        else -> "${date.dayOfMonth}.${date.monthValue}.${date.year}"
    }
}
