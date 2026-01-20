/**
 * DeleteConfirmDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Bestätigungs-Dialog für das Löschen einer Notiz.
 */

package de.codequadrat.promptnote.ui.screens.notedetail.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - DeleteConfirmDialog
/**
 * Dialog zur Bestätigung des Löschens einer Notiz.
 *
 * @param noteTitle Titel der zu löschenden Notiz (optional)
 * @param onConfirm Callback bei Bestätigung
 * @param onDismiss Callback bei Abbruch
 */
@Composable
fun DeleteConfirmDialog(
    noteTitle: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(
                text = "Notiz löschen?",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
        },
        text = {
            Text(
                text = if (noteTitle.isNullOrBlank()) {
                    "Möchtest du diese Notiz wirklich löschen? Diese Aktion kann nicht rückgängig gemacht werden."
                } else {
                    "Möchtest du \"$noteTitle\" wirklich löschen? Diese Aktion kann nicht rückgängig gemacht werden."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = "Löschen",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Abbrechen",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

// MARK: - Previews
@Preview(showBackground = true)
@Composable
private fun DeleteConfirmDialogWithTitlePreview() {
    PromptNoteTheme {
        DeleteConfirmDialog(
            noteTitle = "Meeting Notes",
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeleteConfirmDialogWithoutTitlePreview() {
    PromptNoteTheme {
        DeleteConfirmDialog(
            noteTitle = null,
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeleteConfirmDialogDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        DeleteConfirmDialog(
            noteTitle = "Wichtige Idee",
            onConfirm = {},
            onDismiss = {}
        )
    }
}
