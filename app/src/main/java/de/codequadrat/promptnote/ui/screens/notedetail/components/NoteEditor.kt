/**
 * NoteEditor.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 21.01.26 - Titel mehrzeilig, Body ohne Titel-Dopplung
 * Updated: 21.01.26 - TextField statt BasicTextField für Umlaut-Support
 *
 * Beschreibung: Editor-Komponente für Titel und Body einer Notiz.
 * Unterstützt Inline-Bearbeitung mit fokussierbaren Feldern.
 */

package de.codequadrat.promptnote.ui.screens.notedetail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - NoteEditor
/**
 * Editor für Titel und Body einer Notiz.
 *
 * @param title Der aktuelle Titel
 * @param body Der aktuelle Body
 * @param onTitleChange Callback bei Titel-Änderung
 * @param onBodyChange Callback bei Body-Änderung
 * @param modifier Optionaler Modifier
 * @param readOnly Ob der Editor schreibgeschützt ist
 */
@Composable
fun NoteEditor(
    title: String,
    body: String,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false
) {
    // Transparente Farben für TextField ohne Hintergrund
    val transparentColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        cursorColor = MaterialTheme.colorScheme.primary
    )
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        // MARK: - Title Field
        // Mehrzeilig erlaubt (max 3 Zeilen)
        TextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            placeholder = {
                Text(
                    text = "Titel (optional)",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
                autoCorrect = false
            ),
            readOnly = readOnly,
            singleLine = false,
            maxLines = 3,
            colors = transparentColors
        )
        
        // Divider
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            thickness = 1.dp
        )
        
        // Spacer für Wortvorschläge
        Spacer(modifier = Modifier.height(48.dp))
        
        // MARK: - Body Field
        TextField(
            value = body,
            onValueChange = onBodyChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.4
            ),
            placeholder = {
                Text(
                    text = "Schreibe deine Gedanken...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Default,
                autoCorrect = false
            ),
            readOnly = readOnly,
            colors = transparentColors
        )
        
        // Bottom padding für Keyboard
        Spacer(modifier = Modifier.height(100.dp))
    }
}

// MARK: - Previews
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteEditorEmptyPreview() {
    PromptNoteTheme {
        NoteEditor(
            title = "",
            body = "",
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteEditorWithContentPreview() {
    PromptNoteTheme {
        NoteEditor(
            title = "Meeting Notes",
            body = "Heute haben wir über folgende Themen gesprochen:\n\n• Projekt-Timeline\n• Budget-Planung\n• Team-Aufstellung\n\nNächste Schritte:\n1. Kick-off Meeting planen\n2. Requirements dokumentieren",
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteEditorLongTitlePreview() {
    PromptNoteTheme {
        NoteEditor(
            title = "PPSK Website redesign Modern Ultrathin Material Design",
            body = "• Mit CMS\n• 3d animation",
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteEditorDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        NoteEditor(
            title = "Abendgedanken",
            body = "Ein langer Tag geht zu Ende...",
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}
