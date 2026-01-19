/**
 * SecondaryButton.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Sekundärer Button mit Outline-Stil.
 * Für weniger prominente Aktionen wie Abbrechen, Zurück, etc.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.BorderWidth
import de.codequadrat.promptnote.ui.theme.ComponentSize
import de.codequadrat.promptnote.ui.theme.IconSize
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - SecondaryButton Composable
/**
 * Sekundärer Button mit Outline-Stil.
 *
 * @param text Button-Text
 * @param onClick Click-Handler
 * @param modifier Modifier für das Layout
 * @param enabled Ob der Button aktiv ist
 * @param leadingIcon Optionales Icon vor dem Text
 * @param trailingIcon Optionales Icon nach dem Text
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .height(ComponentSize.buttonHeight),
        enabled = enabled,
        shape = PromptNoteShapes.button,
        border = BorderStroke(
            width = BorderWidth.thin,
            color = if (enabled) {
                MaterialTheme.colorScheme.outline
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        ),
        contentPadding = PaddingValues(
            horizontal = MaterialTheme.spacing.large,
            vertical = MaterialTheme.spacing.medium
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Leading Icon
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.medium)
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
            }

            // Text
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )

            // Trailing Icon
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.medium)
                )
            }
        }
    }
}

// MARK: - SecondaryButton FullWidth Variante
/**
 * SecondaryButton der die volle Breite einnimmt.
 */
@Composable
fun SecondaryButtonFullWidth(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    SecondaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        leadingIcon = leadingIcon
    )
}

// MARK: - TextButton Variante
/**
 * Text-only Button ohne Border.
 */
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun SecondaryButtonPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryButton(
                text = "Abbrechen",
                onClick = { }
            )

            SecondaryButton(
                text = "Zurück",
                onClick = { },
                leadingIcon = Icons.AutoMirrored.Filled.ArrowBack
            )

            SecondaryButton(
                text = "Schließen",
                onClick = { },
                trailingIcon = Icons.Default.Close
            )

            SecondaryButton(
                text = "Disabled",
                onClick = { },
                enabled = false
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun SecondaryButtonFullWidthPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryButtonFullWidth(
                text = "Überspringen",
                onClick = { }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun TextButtonPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                text = "Mehr erfahren",
                onClick = { }
            )

            TextButton(
                text = "Disabled",
                onClick = { },
                enabled = false
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun SecondaryButtonLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryButton(
                text = "Abbrechen",
                onClick = { }
            )

            SecondaryButtonFullWidth(
                text = "Überspringen",
                onClick = { }
            )

            TextButton(
                text = "Mehr erfahren",
                onClick = { }
            )
        }
    }
}
