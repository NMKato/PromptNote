/**
 * SearchBar.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 *
 * Beschreibung: Such-Eingabe Komponente mit Glass Design.
 * Features: Debounce-Ready, Clear-Button, Fokus-Handling.
 */

package de.codequadrat.promptnote.ui.screens.noteslist.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - SearchBar

/**
 * Such-Eingabe fuer die Notizliste mit Glass Design.
 *
 * @param query Aktueller Suchbegriff
 * @param onQueryChange Callback bei Textaenderung
 * @param onClear Callback zum Loeschen des Suchbegriffs
 * @param onFocusChange Callback bei Fokusaenderung
 * @param isActive Ob die Suchleiste fokussiert ist
 * @param modifier Modifier fuer das Layout
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val glassTheme = MaterialTheme.glassColors
    
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                onFocusChange(focusState.isFocused)
            },
        placeholder = {
            Text(
                text = "Notizen durchsuchen...",
                style = MaterialTheme.typography.bodyLarge,
                color = glassTheme.textTertiary
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Suchen",
                tint = if (isActive) GlassPrimary else glassTheme.iconDefault
            )
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Suche loeschen",
                        tint = glassTheme.iconDefault
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            // Glass Style Colors
            focusedBorderColor = GlassPrimary,
            unfocusedBorderColor = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
            focusedContainerColor = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha),
            unfocusedContainerColor = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.5f),
            cursorColor = GlassPrimary,
            focusedTextColor = glassTheme.textPrimary,
            unfocusedTextColor = glassTheme.textPrimary
        ),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
                focusManager.clearFocus()
            }
        )
    )
}
