/**
 * PrimaryButton.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Hauptaktion Button mit vollem Hintergrund.
 * Verwendet die Primary-Farbe des Themes.
 */

package de.codequadrat.promptnote.ui.components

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.ComponentSize
import de.codequadrat.promptnote.ui.theme.IconSize
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - PrimaryButton Composable
/**
 * Hauptaktion Button mit vollem Hintergrund.
 *
 * @param text Button-Text
 * @param onClick Click-Handler
 * @param modifier Modifier für das Layout
 * @param enabled Ob der Button aktiv ist
 * @param isLoading Zeigt Loading-Spinner statt Text
 * @param leadingIcon Optionales Icon vor dem Text
 * @param trailingIcon Optionales Icon nach dem Text
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(ComponentSize.buttonHeight),
        enabled = enabled && !isLoading,
        shape = PromptNoteShapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(
            horizontal = MaterialTheme.spacing.large,
            vertical = MaterialTheme.spacing.medium
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(IconSize.medium),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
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
}

// MARK: - PrimaryButton FullWidth Variante
/**
 * PrimaryButton der die volle Breite einnimmt.
 */
@Composable
fun PrimaryButtonFullWidth(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    PrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        isLoading = isLoading,
        leadingIcon = leadingIcon
    )
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun PrimaryButtonPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryButton(
                text = "Speichern",
                onClick = { }
            )

            PrimaryButton(
                text = "Mit Icon",
                onClick = { },
                leadingIcon = Icons.Default.Check
            )

            PrimaryButton(
                text = "Disabled",
                onClick = { },
                enabled = false
            )

            PrimaryButton(
                text = "Loading",
                onClick = { },
                isLoading = true
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun PrimaryButtonFullWidthPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryButtonFullWidth(
                text = "Weiter",
                onClick = { }
            )

            PrimaryButtonFullWidth(
                text = "Neue Notiz erstellen",
                onClick = { },
                leadingIcon = Icons.Default.Add
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun PrimaryButtonLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryButton(
                text = "Speichern",
                onClick = { }
            )

            PrimaryButtonFullWidth(
                text = "Weiter",
                onClick = { }
            )
        }
    }
}
