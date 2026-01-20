/**
 * VoiceRecordingButton.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Button für Sprachaufnahme mit Animation.
 * Zeigt Recording-Status und pulsiert während der Aufnahme.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - VoiceRecordingState
/**
 * State für den VoiceRecordingButton.
 */
enum class VoiceRecordingState {
    /**
     * Bereit für Aufnahme.
     */
    IDLE,
    
    /**
     * Aufnahme läuft.
     */
    RECORDING,
    
    /**
     * Verarbeitung läuft.
     */
    PROCESSING,
    
    /**
     * Nicht verfügbar (keine Berechtigung oder nicht unterstützt).
     */
    UNAVAILABLE
}

// MARK: - VoiceRecordingButton
/**
 * Button für Sprachaufnahme mit Animation.
 *
 * Features:
 * - Pulsierender Ring während Aufnahme
 * - Verschiedene Icons je nach State
 * - Anpassbare Größe
 *
 * @param state Aktueller Aufnahme-State
 * @param onClick Callback bei Klick
 * @param modifier Optionaler Modifier
 * @param size Größe des Buttons
 */
@Composable
fun VoiceRecordingButton(
    state: VoiceRecordingState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    // Puls-Animation für Recording
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    // Farben basierend auf State
    val backgroundColor by animateColorAsState(
        targetValue = when (state) {
            VoiceRecordingState.IDLE -> MaterialTheme.colorScheme.surfaceVariant
            VoiceRecordingState.RECORDING -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
            VoiceRecordingState.PROCESSING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            VoiceRecordingState.UNAVAILABLE -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(200),
        label = "backgroundColor"
    )
    
    val borderColor by animateColorAsState(
        targetValue = when (state) {
            VoiceRecordingState.IDLE -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            VoiceRecordingState.RECORDING -> MaterialTheme.colorScheme.error
            VoiceRecordingState.PROCESSING -> MaterialTheme.colorScheme.primary
            VoiceRecordingState.UNAVAILABLE -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "borderColor"
    )
    
    val iconTint by animateColorAsState(
        targetValue = when (state) {
            VoiceRecordingState.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
            VoiceRecordingState.RECORDING -> MaterialTheme.colorScheme.error
            VoiceRecordingState.PROCESSING -> MaterialTheme.colorScheme.primary
            VoiceRecordingState.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(200),
        label = "iconTint"
    )
    
    // Icon basierend auf State
    val icon = when (state) {
        VoiceRecordingState.IDLE -> Icons.Default.Mic
        VoiceRecordingState.RECORDING -> Icons.Default.Stop
        VoiceRecordingState.PROCESSING -> Icons.Default.Mic
        VoiceRecordingState.UNAVAILABLE -> Icons.Default.MicOff
    }
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Pulsierender Ring (nur bei Recording)
        if (state == VoiceRecordingState.RECORDING) {
            Box(
                modifier = Modifier
                    .size(size)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
            )
        }
        
        // Button
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(backgroundColor)
                .border(
                    width = if (state == VoiceRecordingState.RECORDING) 2.dp else 1.dp,
                    color = borderColor,
                    shape = CircleShape
                )
                .clickable(enabled = state != VoiceRecordingState.UNAVAILABLE) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = when (state) {
                    VoiceRecordingState.IDLE -> "Sprachaufnahme starten"
                    VoiceRecordingState.RECORDING -> "Aufnahme stoppen"
                    VoiceRecordingState.PROCESSING -> "Verarbeitung..."
                    VoiceRecordingState.UNAVAILABLE -> "Sprachaufnahme nicht verfügbar"
                },
                tint = iconTint,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true)
@Composable
private fun VoiceRecordingButtonIdlePreview() {
    PromptNoteTheme {
        VoiceRecordingButton(
            state = VoiceRecordingState.IDLE,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VoiceRecordingButtonRecordingPreview() {
    PromptNoteTheme {
        VoiceRecordingButton(
            state = VoiceRecordingState.RECORDING,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VoiceRecordingButtonProcessingPreview() {
    PromptNoteTheme {
        VoiceRecordingButton(
            state = VoiceRecordingState.PROCESSING,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VoiceRecordingButtonUnavailablePreview() {
    PromptNoteTheme {
        VoiceRecordingButton(
            state = VoiceRecordingState.UNAVAILABLE,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VoiceRecordingButtonDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        VoiceRecordingButton(
            state = VoiceRecordingState.RECORDING,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
