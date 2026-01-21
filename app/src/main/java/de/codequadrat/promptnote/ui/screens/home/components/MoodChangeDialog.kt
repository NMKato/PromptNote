/**
 * MoodChangeDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 20.01.26 - T-019 Animierte MoodSelector
 *
 * Beschreibung: Dialog zum Aendern des aktuellen Moods.
 * Features:
 * - Glass Design
 * - Scale + Bounce Animation bei Auswahl
 * - Smooth Color Transitions
 */

package de.codequadrat.promptnote.ui.screens.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - Lokale Animation Konstanten

private const val ANIMATION_DURATION_FAST = 150
private const val ANIMATION_DURATION_STANDARD = 300

// MARK: - MoodChangeDialog
/**
 * Dialog zum Aendern des aktuellen Moods mit Animationen.
 *
 * @param currentMood Der aktuell ausgewaehlte Mood
 * @param onMoodSelected Callback wenn ein Mood ausgewaehlt wird
 * @param onDismiss Callback wenn der Dialog geschlossen wird
 */
@Composable
fun MoodChangeDialog(
    currentMood: Mood,
    onMoodSelected: (Mood) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMood by remember { mutableStateOf(currentMood) }
    val glassTheme = MaterialTheme.glassColors
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = glassTheme.glassBackground.copy(alpha = 0.95f),
            tonalElevation = 0.dp,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                                glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Title
                    Text(
                        text = "Wie fuehlst du dich?",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = glassTheme.textPrimary
                    )
                    
                    Text(
                        text = "Waehle deinen aktuellen Mood",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glassTheme.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Mood Grid (2x2) mit Animationen
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AnimatedMoodOption(
                                mood = Mood.FOCUSED,
                                isSelected = selectedMood == Mood.FOCUSED,
                                onClick = { selectedMood = Mood.FOCUSED },
                                modifier = Modifier.weight(1f)
                            )
                            AnimatedMoodOption(
                                mood = Mood.CREATIVE,
                                isSelected = selectedMood == Mood.CREATIVE,
                                onClick = { selectedMood = Mood.CREATIVE },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AnimatedMoodOption(
                                mood = Mood.STRESSED,
                                isSelected = selectedMood == Mood.STRESSED,
                                onClick = { selectedMood = Mood.STRESSED },
                                modifier = Modifier.weight(1f)
                            )
                            AnimatedMoodOption(
                                mood = Mood.NEUTRAL,
                                isSelected = selectedMood == Mood.NEUTRAL,
                                onClick = { selectedMood = Mood.NEUTRAL },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = "Abbrechen",
                                color = glassTheme.textSecondary
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        TextButton(
                            onClick = { onMoodSelected(selectedMood) }
                        ) {
                            Text(
                                text = "Speichern",
                                color = GlassPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// MARK: - AnimatedMoodOption
/**
 * Einzelne Mood-Option mit Scale + Bounce Animation.
 */
@Composable
private fun AnimatedMoodOption(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val cardShape = RoundedCornerShape(16.dp)
    
    // Press State
    var isPressed by remember { mutableStateOf(false) }
    
    // Scale Animation mit Bounce
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.92f
            isSelected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mood_scale"
    )
    
    // Background Color Animation
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.15f)
        } else {
            glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.5f)
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_STANDARD),
        label = "mood_bg"
    )
    
    // Border Color Animation
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.5f)
        } else {
            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.3f)
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_STANDARD),
        label = "mood_border"
    )
    
    // Border Width Animation
    val borderWidth by animateFloatAsState(
        targetValue = if (isSelected) 2f else 1f,
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "mood_border_width"
    )
    
    // Glow Animation
    val glowAlpha by animateFloatAsState(
        targetValue = if (isSelected) 0.3f else 0f,
        animationSpec = tween(durationMillis = ANIMATION_DURATION_STANDARD),
        label = "mood_glow"
    )
    
    // Icon Scale Animation
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mood_icon_scale"
    )
    
    Box(
        modifier = modifier
            .height(90.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Glow bei Selection
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = cardShape,
                        ambientColor = mood.color.copy(alpha = glowAlpha),
                        spotColor = mood.color.copy(alpha = glowAlpha * 0.7f)
                    )
                } else Modifier
            )
            .clip(cardShape)
            .background(backgroundColor)
            .border(
                width = borderWidth.dp,
                color = borderColor,
                shape = cardShape
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animiertes Custom Icon (Original PNG mit Details)
            Image(
                painter = painterResource(id = mood.iconResId),
                contentDescription = mood.displayName,
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Label
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) mood.color else glassTheme.textPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun MoodChangeDialogDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        MoodChangeDialog(
            currentMood = Mood.CREATIVE,
            onMoodSelected = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun MoodChangeDialogLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        MoodChangeDialog(
            currentMood = Mood.FOCUSED,
            onMoodSelected = {},
            onDismiss = {}
        )
    }
}
