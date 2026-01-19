/**
 * PromptNoteFAB.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Floating Action Button mit Glass-Effekt.
 * Zentrale Quick-Capture Aktion für neue Notizen.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.AnimationDuration
import de.codequadrat.promptnote.ui.theme.BorderWidth
import de.codequadrat.promptnote.ui.theme.ComponentSize
import de.codequadrat.promptnote.ui.theme.Elevation
import de.codequadrat.promptnote.ui.theme.GlassBackgroundAlpha
import de.codequadrat.promptnote.ui.theme.GlassBorderAlpha
import de.codequadrat.promptnote.ui.theme.GlassWhite
import de.codequadrat.promptnote.ui.theme.IconSize
import de.codequadrat.promptnote.ui.theme.PromptNoteShapes
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.spacing

// MARK: - PromptNoteFAB Composable
/**
 * Haupt-FAB für Quick Capture.
 *
 * @param onClick Click-Handler
 * @param modifier Modifier für das Layout
 * @param icon Icon im FAB (Standard: Add)
 * @param contentDescription Beschreibung für Accessibility
 */
@Composable
fun PromptNoteFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String = "Neue Notiz"
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.size(ComponentSize.fab),
        shape = PromptNoteShapes.fab,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = Elevation.fab,
            pressedElevation = Elevation.extraLarge
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(IconSize.large)
        )
    }
}

// MARK: - GlassFAB Composable
/**
 * FAB mit Glassmorphism-Effekt.
 */
@Composable
fun GlassFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String = "Neue Notiz"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(AnimationDuration.extraFast),
        label = "scale"
    )

    Box(
        modifier = modifier
            .size(ComponentSize.fab)
            .scale(scale)
            .clip(PromptNoteShapes.fab)
            .background(GlassWhite.copy(alpha = GlassBackgroundAlpha))
            .border(
                width = BorderWidth.thin,
                color = GlassWhite.copy(alpha = GlassBorderAlpha),
                shape = PromptNoteShapes.fab
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(IconSize.large),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

// MARK: - Extended FAB Composable
/**
 * Erweiterter FAB mit Text.
 */
@Composable
fun PromptNoteFABExtended(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        shape = PromptNoteShapes.fab,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = Elevation.fab,
            pressedElevation = Elevation.extraLarge
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(IconSize.medium)
            )
            Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

// MARK: - Small FAB Composable
/**
 * Kleine FAB Variante.
 */
@Composable
fun PromptNoteFABSmall(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String = "Aktion"
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.size(ComponentSize.fabSmall),
        shape = PromptNoteShapes.fab,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = Elevation.medium,
            pressedElevation = Elevation.large
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(IconSize.medium)
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun PromptNoteFABPreview() {
    PromptNoteTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PromptNoteFAB(onClick = { })
            PromptNoteFABSmall(onClick = { })
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun GlassFABPreview() {
    PromptNoteTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassFAB(onClick = { })
            GlassFAB(onClick = { }, icon = Icons.Default.Mic)
            GlassFAB(onClick = { }, icon = Icons.Default.Edit)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun PromptNoteFABExtendedPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PromptNoteFABExtended(
                text = "Neue Notiz",
                onClick = { }
            )
            PromptNoteFABExtended(
                text = "Spracheingabe",
                onClick = { },
                icon = Icons.Default.Mic
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun PromptNoteFABLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PromptNoteFAB(onClick = { })
            GlassFAB(onClick = { })
            PromptNoteFABSmall(onClick = { })
        }
    }
}
