/**
 * EmptySearchState.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Leerer Zustand bei 0 Suchergebnissen.
 * Unterscheidet zwischen "keine Notizen" und "keine Treffer".
 */

package de.codequadrat.promptnote.ui.screens.noteslist.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// MARK: - EmptySearchState

/**
 * Anzeige bei 0 Suchergebnissen.
 *
 * @param searchQuery Der aktuelle Suchbegriff
 * @param hasFilters Ob Filter aktiv sind
 * @param onClearFilters Callback zum Zuruecksetzen der Filter
 * @param modifier Modifier fuer das Layout
 */
@Composable
fun EmptySearchState(
    searchQuery: String,
    hasFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon
        Icon(
            imageVector = Icons.Outlined.SearchOff,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Titel
        Text(
            text = "Keine Ergebnisse",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Beschreibung
        Text(
            text = if (searchQuery.isNotBlank()) {
                "Keine Notizen gefunden fuer \"$searchQuery\""
            } else {
                "Keine Notizen mit diesen Filtern gefunden"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center
        )
        
        // Filter zuruecksetzen Button
        if (hasFilters) {
            Spacer(modifier = Modifier.height(24.dp))
            
            TextButton(onClick = onClearFilters) {
                Text("Filter zuruecksetzen")
            }
        }
    }
}
