/**
 * NoteEditor.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 21.01.26 - Dynamische Höhe, wächst mit Inhalt
 *
 * Beschreibung: Editor-Komponente für Titel und Body einer Notiz.
 * Unterstützt Inline-Bearbeitung mit fokussierbaren Feldern.
 * Der Editor selbst scrollt NICHT - das Parent (NoteDetailContent) scrollt.
 */

package de.codequadrat.promptnote.ui.screens.notedetail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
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

// MARK: - NoteEditorInline
/**
 * Inline Editor für Titel und Body einer Notiz.
 * 
 * WICHTIG: Dieser Editor scrollt NICHT selbst!
 * Das Parent-Layout (NoteDetailContent) ist scrollbar.
 * Der Body hat eine kleine Mindesthöhe und wächst dynamisch mit dem Inhalt.
 *
 * @param title Der aktuelle Titel
 * @param body Der aktuelle Body
 * @param onTitleChange Callback bei Titel-Änderung
 * @param onBodyChange Callback bei Body-Änderung
 * @param modifier Optionaler Modifier
 * @param readOnly Ob der Editor schreibgeschützt ist
 */
@Composable
fun NoteEditorInline(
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
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        // MARK: - Title Field (max 3 Zeilen)
        TextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp, max = 120.dp),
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
        
        // Divider zwischen Titel und Body
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            thickness = 1.dp
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // MARK: - Body Field (Dynamische Höhe - wächst mit Inhalt)
        TextField(
            value = body,
            onValueChange = onBodyChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp), // Kleine Mindesthöhe, wächst automatisch
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5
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
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// MARK: - Legacy NoteEditor (für Kompatibilität)
/**
 * Legacy Editor - leitet an NoteEditorInline weiter.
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
    NoteEditorInline(
        title = title,
        body = body,
        onTitleChange = onTitleChange,
        onBodyChange = onBodyChange,
        modifier = modifier,
        readOnly = readOnly
    )
}

// MARK: - Previews
@Preview(showBackground = true)
@Composable
private fun NoteEditorInlineEmptyPreview() {
    PromptNoteTheme {
        NoteEditorInline(
            title = "",
            body = "",
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoteEditorInlineWithContentPreview() {
    PromptNoteTheme {
        NoteEditorInline(
            title = "PPSK Website",
            body = "Redesign. Alle Seiten übernehmen und umgestalten.\n\n• Mit CMS\n• 3D Animation\n• Responsive Layout",
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1F2E)
@Composable
private fun NoteEditorInlineDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        NoteEditorInline(
            title = "Abendgedanken",
            body = "Ein langer Tag geht zu Ende...\n\n• Meeting am Morgen\n• Projekt-Review",
            onTitleChange = {},
            onBodyChange = {}
        )
    }
}
