/**
 * PromptNoteTextField.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Styled TextField für Notiz-Eingabe.
 * Konsistenter Input-Stil mit Glass-Effekt und Mood-Farben.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.BorderWidth
import de.codequadrat.promptnote.ui.theme.GlassBackgroundAlpha
import de.codequadrat.promptnote.ui.theme.GlassBorderAlpha
import de.codequadrat.promptnote.ui.theme.GlassWhite
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - PromptNoteTextField Composable
/**
 * Standard TextField mit PromptNote-Styling.
 *
 * @param value Aktueller Text-Wert
 * @param onValueChange Callback bei Textänderung
 * @param modifier Modifier für das Layout
 * @param placeholder Platzhalter-Text
 * @param label Label über dem Feld
 * @param singleLine Ob nur einzeilig
 * @param maxLines Maximale Zeilenanzahl
 * @param enabled Ob das Feld aktiv ist
 * @param isError Ob ein Fehler vorliegt
 * @param keyboardOptions Tastatur-Optionen
 * @param keyboardActions Tastatur-Aktionen
 */
@Composable
fun PromptNoteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default.copy(
        capitalization = KeyboardCapitalization.Sentences
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = singleLine,
        maxLines = maxLines,
        isError = isError,
        label = label?.let { { Text(text = it) } },
        placeholder = { 
            Text(
                text = placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            ) 
        },
        shape = PromptNoteShapes.textField,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            errorBorderColor = MaterialTheme.colorScheme.error,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions
    )
}

// MARK: - GlassTextField Composable
/**
 * TextField mit Glassmorphism-Effekt.
 */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default.copy(
        capitalization = KeyboardCapitalization.Sentences
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(PromptNoteShapes.textField)
            .background(GlassWhite.copy(alpha = GlassBackgroundAlpha))
            .border(
                width = BorderWidth.thin,
                color = GlassWhite.copy(alpha = GlassBorderAlpha),
                shape = PromptNoteShapes.textField
            )
            .padding(MaterialTheme.spacing.medium)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = singleLine,
            maxLines = maxLines,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
                innerTextField()
            }
        )
    }
}

// MARK: - TitleTextField Composable
/**
 * TextField für Notiz-Titel (größere Schrift, ohne Border).
 */
@Composable
fun TitleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Titel (optional)",
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default.copy(
        capitalization = KeyboardCapitalization.Sentences,
        imeAction = ImeAction.Next
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        textStyle = MaterialTheme.typography.headlineSmall.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
            innerTextField()
        }
    )
}

// MARK: - BodyTextField Composable
/**
 * TextField für Notiz-Body (mehrzeilig, ohne Border).
 */
@Composable
fun BodyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Was denkst du gerade?",
    enabled: Boolean = true,
    minLines: Int = 5,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default.copy(
        capitalization = KeyboardCapitalization.Sentences
    )
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = keyboardOptions,
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.padding(vertical = MaterialTheme.spacing.small)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                innerTextField()
            }
        }
    )
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun PromptNoteTextFieldPreview() {
    PromptNoteTheme(darkTheme = true) {
        var text by remember { mutableStateOf("") }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PromptNoteTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = "Gib etwas ein...",
                label = "Label"
            )

            PromptNoteTextField(
                value = "Mit Text",
                onValueChange = { },
                label = "Mit Inhalt"
            )

            PromptNoteTextField(
                value = "",
                onValueChange = { },
                placeholder = "Fehler-Zustand",
                isError = true
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun GlassTextFieldPreview() {
    PromptNoteTheme(darkTheme = true) {
        var text by remember { mutableStateOf("") }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = "Glass TextField..."
            )

            GlassTextField(
                value = "Mit Inhalt",
                onValueChange = { }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun TitleBodyTextFieldPreview() {
    PromptNoteTheme(darkTheme = true) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TitleTextField(
                value = title,
                onValueChange = { title = it }
            )

            BodyTextField(
                value = body,
                onValueChange = { body = it }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun PromptNoteTextFieldLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PromptNoteTextField(
                value = "",
                onValueChange = { },
                placeholder = "Light Mode",
                label = "Label"
            )

            GlassTextField(
                value = "",
                onValueChange = { },
                placeholder = "Glass TextField"
            )
        }
    }
}
