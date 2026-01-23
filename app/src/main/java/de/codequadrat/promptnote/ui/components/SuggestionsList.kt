/**
 * SuggestionsList.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 * Updated: 21.01.26 - Alle löschen mit Sicherheits-Dialog
 *
 * Beschreibung: Liste von Suggestion Cards mit Loading/Empty States.
 * Features: Swipe-to-Delete für einzelne, "Alle löschen" mit Bestätigung.
 * Design: Moderne Cards mit farbigem Streifen.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary

// MARK: - SuggestionsListState
/**
 * State für die Suggestions Liste.
 */
sealed class SuggestionsListState {
    data object Idle : SuggestionsListState()
    data object Loading : SuggestionsListState()
    data class Success(val suggestions: List<Suggestion>) : SuggestionsListState()
    data class Error(val message: String) : SuggestionsListState()
}

// MARK: - SuggestionsList
/**
 * Liste von Suggestion Cards mit Swipe-to-Delete.
 *
 * @param state Aktueller State der Liste
 * @param onAccept Callback wenn User Suggestion akzeptiert
 * @param onReject Callback wenn User Suggestion ablehnt
 * @param onCopyPrompt Callback wenn User Prompt kopiert
 * @param onDelete Callback wenn User einzelne Suggestion löscht (Swipe)
 * @param onClearAll Callback zum Löschen aller Suggestions (mit Dialog)
 * @param modifier Modifier für die Liste
 */
@Composable
fun SuggestionsList(
    state: SuggestionsListState,
    onAccept: (Suggestion) -> Unit,
    onReject: (Suggestion) -> Unit,
    onCopyPrompt: (Suggestion) -> Unit,
    onDelete: ((Suggestion) -> Unit)? = null,
    onClearAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // State für Sicherheits-Dialog
    var showClearAllDialog by remember { mutableStateOf(false) }
    
    // Anzahl der Suggestions für Dialog
    val suggestionCount = when (state) {
        is SuggestionsListState.Success -> state.suggestions.size
        else -> 0
    }
    
    // Sicherheits-Dialog für "Alle löschen"
    if (showClearAllDialog && onClearAll != null) {
        ClearAllConfirmDialog(
            count = suggestionCount,
            onConfirm = {
                onClearAll()
                showClearAllDialog = false
            },
            onDismiss = { showClearAllDialog = false }
        )
    }
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Header
        SuggestionsHeader(
            isLoading = state is SuggestionsListState.Loading,
            count = when (state) {
                is SuggestionsListState.Success -> state.suggestions.count { it.isNew }
                else -> 0
            },
            showClearButton = state is SuggestionsListState.Success && 
                (state as SuggestionsListState.Success).suggestions.isNotEmpty(),
            onClearAllClick = { showClearAllDialog = true }
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Content
        when (state) {
            is SuggestionsListState.Idle -> {
                // Nichts anzeigen
            }
            
            is SuggestionsListState.Loading -> {
                SuggestionsLoadingState()
            }
            
            is SuggestionsListState.Success -> {
                if (state.suggestions.isEmpty()) {
                    SuggestionsEmptyState()
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.suggestions.forEach { suggestion ->
                            SuggestionCard(
                                suggestion = suggestion,
                                onAccept = { onAccept(suggestion) },
                                onReject = { onReject(suggestion) },
                                onCopyPrompt = { onCopyPrompt(suggestion) },
                                onDelete = onDelete?.let { { it(suggestion) } }
                            )
                        }
                    }
                }
            }
            
            is SuggestionsListState.Error -> {
                SuggestionsErrorState(message = state.message)
            }
        }
    }
}

// MARK: - ClearAllConfirmDialog
/**
 * Sicherheits-Dialog zum Bestätigen des Löschens aller Suggestions.
 * Responsive Buttons ohne Textumbruch.
 */
@Composable
private fun ClearAllConfirmDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val useVerticalLayout = screenWidth < 360
    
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
                text = "Alle Vorschläge löschen?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = "Möchtest du wirklich alle $count AI-Vorschläge unwiderruflich löschen?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            if (useVerticalLayout) {
                // Vertikales Layout für kleine Bildschirme
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    TextButton(onClick = onConfirm) {
                        Text(
                            text = "Alle löschen",
                            color = GlassError,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Abbrechen",
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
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
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
        },
        dismissButton = {
            // Nur bei horizontalem Layout
            if (!useVerticalLayout) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Abbrechen",
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
        }
    )
}

// MARK: - SuggestionsHeader

@Composable
private fun SuggestionsHeader(
    isLoading: Boolean,
    count: Int,
    showClearButton: Boolean,
    onClearAllClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Linke Seite: Icon + Titel
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = GlassPrimary
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = "PromptNote AI",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        // Rechte Seite: Status oder Clear Button
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = GlassPrimary
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = "Analysiere...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            } else {
                // "Neu" Badge
                if (count > 0) {
                    Surface(
                        color = GlassPrimary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "$count neu",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                }
                
                // Clear Button (öffnet Dialog)
                if (showClearButton) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onClearAllClick() },
                        color = GlassError.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Alle löschen",
                                modifier = Modifier.size(14.dp),
                                tint = GlassError
                            )
                            
                            Spacer(modifier = Modifier.width(4.dp))
                            
                            Text(
                                text = "Alle löschen",
                                style = MaterialTheme.typography.labelSmall,
                                color = GlassError
                            )
                        }
                    }
                }
            }
        }
    }
}

// MARK: - Loading State

@Composable
private fun SuggestionsLoadingState() {
    val isDarkTheme = isSystemInDarkTheme()
    val cardBackground = if (isDarkTheme) Color(0xFF1E2433).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.8f)
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        color = cardBackground,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = GlassPrimary,
                strokeWidth = 3.dp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "AI analysiert deine Notiz...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Persönliche Daten werden lokal anonymisiert",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

// MARK: - Empty State

@Composable
private fun SuggestionsEmptyState() {
    val isDarkTheme = isSystemInDarkTheme()
    val cardBackground = if (isDarkTheme) Color(0xFF1E2433).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.8f)
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        color = cardBackground,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Keine Vorschläge verfügbar",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Schreibe mehr als 50 Zeichen und tippe auf das PromptNote-Logo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// MARK: - Error State

@Composable
private fun SuggestionsErrorState(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Fehler bei der Analyse",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}
