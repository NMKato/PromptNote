/**
 * AITriggerButton.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 * Updated: 21.01.26 - Subtile Puls-Animation für Aufmerksamkeit
 *
 * Beschreibung: Trigger-Button für manuelle AI Suggestion-Anfrage.
 * Erscheint bei >= 50 Zeichen Notiz-Inhalt.
 * Großes PromptNote Logo mit 3D-Effekt und sanfter Puls-Animation.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.R
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.MoodCreative
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - Minimum Content Length
/**
 * Minimale Zeichenanzahl bevor der AI-Button erscheint.
 */
const val AI_TRIGGER_MIN_CHARS = 50

// MARK: - AITriggerButton (PromptNote Logo Button)
/**
 * Großer PromptNote Logo Button mit 3D-Effekt und Puls-Animation.
 * Logo 80x80, Text "PromptNote" darunter.
 * Subtile Animation zieht Aufmerksamkeit auf den Button.
 *
 * @param isVisible Ob der Button sichtbar sein soll (basierend auf Textlänge)
 * @param isLoading Ob gerade eine Analyse läuft
 * @param isEnabled Ob der Button klickbar ist
 * @param onClick Callback bei Klick
 * @param modifier Modifier für den Button
 */
@Composable
fun AITriggerButton(
    isVisible: Boolean,
    isLoading: Boolean,
    isEnabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    // Logo Auswahl: Im Light Mode das Light Logo, im Dark Mode das Dark Logo
    val logoRes = if (isDarkTheme) {
        R.drawable.promptnote_logo_lightmode  // Helles Logo für dunklen Hintergrund
    } else {
        R.drawable.promptnote_logo_darkmode   // Dunkles Logo für hellen Hintergrund
    }
    
    // Text Farbe (besser lesbar)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1A1F2E)
    
    // Interaction State für 3D Press-Effekt
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    // MARK: - Puls-Animation (nur wenn nicht Loading und Enabled)
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    
    // Sanfter Glow-Puls (Border Alpha)
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    // Sanfter Scale-Puls (sehr subtil)
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    // 3D Effekt Animationen (für Press)
    val scale by animateFloatAsState(
        targetValue = when {
            isLoading -> 0.95f
            isPressed -> 0.92f
            else -> pulseScale // Pulsierender Scale
        },
        animationSpec = tween(150),
        label = "scale"
    )
    
    val translationY by animateFloatAsState(
        targetValue = if (isPressed) 4f else 0f,
        animationSpec = tween(150),
        label = "translationY"
    )
    
    // Border Alpha (animiert oder statisch bei Loading)
    val borderAlpha = if (isLoading) 0.3f else glowAlpha
    
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(300)) + scaleIn(tween(300)),
        exit = fadeOut(tween(200)) + scaleOut(tween(200)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            // MARK: - Logo Button mit Puls (ohne Shadow = transparent)
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.translationY = translationY
                    }
                    .size(80.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                GlassPrimary.copy(alpha = borderAlpha),
                                MoodCreative.copy(alpha = borderAlpha * 0.7f),
                                GlassPrimary.copy(alpha = borderAlpha * 0.5f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .then(
                        if (isEnabled && !isLoading) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onClick
                            )
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    // Loading Spinner
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        strokeWidth = 3.dp,
                        color = GlassPrimary
                    )
                } else {
                    // PromptNote Logo (größer im Kreis)
                    Image(
                        painter = painterResource(id = logoRes),
                        contentDescription = "PromptNote AI",
                        modifier = Modifier
                            .size(68.dp)
                            .padding(2.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // MARK: - Text Label
            Text(
                text = if (isLoading) "Analysiere..." else "PromptNote",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = if (isEnabled || isLoading) textColor else textColor.copy(alpha = 0.4f)
            )
        }
    }
}

// MARK: - Helper Function
/**
 * Prüft ob der AI-Button basierend auf Textlänge sichtbar sein sollte.
 */
fun shouldShowAITrigger(textLength: Int): Boolean {
    return textLength >= AI_TRIGGER_MIN_CHARS
}

// MARK: - Previews

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FC)
@Composable
private fun AITriggerButtonLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        AITriggerButton(
            isVisible = true,
            isLoading = false,
            isEnabled = true,
            onClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1F2E)
@Composable
private fun AITriggerButtonDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        AITriggerButton(
            isVisible = true,
            isLoading = false,
            isEnabled = true,
            onClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1F2E)
@Composable
private fun AITriggerButtonLoadingPreview() {
    PromptNoteTheme(darkTheme = true) {
        AITriggerButton(
            isVisible = true,
            isLoading = true,
            isEnabled = true,
            onClick = {}
        )
    }
}
