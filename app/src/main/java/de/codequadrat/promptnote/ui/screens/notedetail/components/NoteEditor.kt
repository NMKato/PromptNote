/**
 * NoteEditor.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // MARK: - Title Field
        BasicTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            readOnly = readOnly,
            singleLine = true,
            decorationBox = { innerTextField ->
                if (title.isEmpty()) {
                    Text(
                        text = "Titel (optional)",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                innerTextField()
            }
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Divider
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            thickness = 1.dp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // MARK: - Body Field
        BasicTextField(
            value = body,
            onValueChange = onBodyChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.4
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            readOnly = readOnly,
            decorationBox = { innerTextField ->
                if (body.isEmpty()) {
                    Text(
                        text = "Schreibe deine Gedanken...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                innerTextField()
            }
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
