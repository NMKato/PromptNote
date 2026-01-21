/**
 * TagInputDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Dialog zum Hinzufuegen und Erstellen von Tags.
 * Features: Eingabefeld, Vorschlaege, schnelles Hinzufuegen.
 */

package de.codequadrat.promptnote.ui.screens.notedetail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Tag

// MARK: - TagInputDialog

/**
 * Dialog zum Hinzufuegen von Tags zu einer Notiz.
 *
 * @param existingTags Bereits vorhandene Tags der Notiz
 * @param allTags Alle verfuegbaren Tags (fuer Vorschlaege)
 * @param onDismiss Callback zum Schliessen
 * @param onAddTag Callback wenn Tag hinzugefuegt wird (Name)
 * @param onRemoveTag Callback wenn Tag entfernt wird
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagInputDialog(
    existingTags: List<Tag>,
    allTags: List<Tag>,
    onDismiss: () -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (Tag) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    
    // Gefilterte Vorschlaege (nicht bereits hinzugefuegt)
    val suggestions = remember(allTags, existingTags, inputText) {
        allTags
            .filter { tag -> 
                existingTags.none { it.id == tag.id } &&
                (inputText.isBlank() || tag.name.contains(inputText.trim().lowercase()))
            }
            .take(10)
    }
    
    // Prueft ob eingegebener Tag neu ist
    val isNewTag = remember(inputText, allTags) {
        inputText.isNotBlank() && 
        allTags.none { it.name.equals(inputText.trim(), ignoreCase = true) }
    }
    
    // Auto-Focus
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.LocalOffer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("Tags verwalten")
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Eingabefeld
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.lowercase() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    placeholder = { Text("Tag eingeben...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        if (inputText.isNotBlank()) {
                            Icon(
                                imageVector = if (isNewTag) Icons.Default.Add else Icons.Default.Check,
                                contentDescription = if (isNewTag) "Neuen Tag erstellen" else "Tag hinzufuegen",
                                modifier = Modifier.clickable {
                                    if (inputText.isNotBlank()) {
                                        onAddTag(inputText.trim())
                                        inputText = ""
                                    }
                                },
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (inputText.isNotBlank()) {
                                onAddTag(inputText.trim())
                                inputText = ""
                            }
                        }
                    )
                )
                
                // Hinweis fuer neuen Tag
                if (isNewTag && inputText.isNotBlank()) {
                    Text(
                        text = "Enter druecken um \"#${inputText.trim()}\" zu erstellen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Aktuelle Tags der Notiz
                if (existingTags.isNotEmpty()) {
                    Text(
                        text = "Aktuelle Tags:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        existingTags.forEach { tag ->
                            FilterChip(
                                selected = true,
                                onClick = { onRemoveTag(tag) },
                                label = { Text("#${tag.name}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Vorschlaege
                if (suggestions.isNotEmpty()) {
                    Text(
                        text = if (inputText.isBlank()) "Vorschlaege:" else "Passende Tags:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestions.forEach { tag ->
                            FilterChip(
                                selected = false,
                                onClick = { 
                                    onAddTag(tag.name)
                                    inputText = ""
                                },
                                label = { Text("#${tag.name}") }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fertig")
            }
        }
    )
}
