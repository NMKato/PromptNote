/**
 * MoodWidget.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Modernes, animiertes Mood-Widget für den Home Screen.
 * Zeigt aktuellen Mood und ermöglicht direktes Wechseln mit Animationen.
 * Kein separater Dialog nötig - alles inline und flüssig.
 */

package de.codequadrat.promptnote.ui.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - MoodWidget
/**
 * Modernes Mood-Widget mit integrierter Auswahl.
 * Expandiert bei Klick um alle Moods anzuzeigen.
 *
 * @param greeting Begrüßungstext
 * @param currentMood Der aktuelle Mood
 * @param onMoodSelected Callback wenn Mood geändert wird
 * @param showGreeting Ob der Greeting-Text angezeigt werden soll
 * @param modifier Optionaler Modifier
 */
@Composable
fun MoodWidget(
    greeting: String,
    currentMood: Mood,
    onMoodSelected: (Mood) -> Unit,
    showGreeting: Boolean = true,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    // Expanded State für Mood-Auswahl
    var isExpanded by remember { mutableStateOf(false) }
    
    // Infinite Transition für Glow-Animation
    val infiniteTransition = rememberInfiniteTransition(label = "moodGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    // Animierte Elevation
    val elevation by animateDpAsState(
        targetValue = if (isExpanded) 16.dp else 8.dp,
        animationSpec = tween(300),
        label = "elevation"
    )
    
    // Animierte Border-Farbe
    val borderColor by animateColorAsState(
        targetValue = currentMood.color.copy(alpha = if (isExpanded) 0.6f else glowAlpha),
        animationSpec = tween(300),
        label = "borderColor"
    )
    
    Column(modifier = modifier.fillMaxWidth()) {
        // MARK: - Greeting (nur wenn showGreeting = true)
        if (showGreeting && greeting.isNotEmpty()) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium,
                color = glassTheme.textSecondary
            )
            
            Text(
                text = "Wie geht's dir heute?",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = glassTheme.textPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // MARK: - Mood Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = elevation,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = currentMood.color.copy(alpha = 0.15f),
                    spotColor = currentMood.color.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(
                    color = if (isDarkTheme) {
                        Color(0xFF1A1F2C)
                    } else {
                        Color.White.copy(alpha = 0.95f)
                    }
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor,
                            if (isDarkTheme) Color.White.copy(alpha = 0.1f) else glassTheme.glassBorder.copy(alpha = 0.2f),
                            borderColor.copy(alpha = 0.5f)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // MARK: - Current Mood Display (klickbar)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { isExpanded = !isExpanded }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Animated Mood Icon
                    AnimatedMoodIcon(
                        mood = currentMood,
                        size = 64.dp,
                        isActive = true
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Mood Info mit Animation
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dein Mood",
                            style = MaterialTheme.typography.labelMedium,
                            color = glassTheme.textTertiary
                        )
                        
                        AnimatedContent(
                            targetState = currentMood,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                            },
                            label = "moodName"
                        ) { mood ->
                            Text(
                                text = mood.displayName,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = mood.color
                            )
                        }
                        
                        AnimatedContent(
                            targetState = currentMood,
                            transitionSpec = {
                                fadeIn(tween(300)) togetherWith fadeOut(tween(200))
                            },
                            label = "moodDesc"
                        ) { mood ->
                            Text(
                                text = mood.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = glassTheme.textSecondary
                            )
                        }
                    }
                    
                    // Expand/Collapse Icon
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Einklappen" else "Mood ändern",
                        tint = glassTheme.textTertiary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                // MARK: - Expandable Mood Selector
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(tween(300)) + fadeIn(tween(300)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Divider
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            glassTheme.glassBorder.copy(alpha = 0.3f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Label
                        Text(
                            text = "Wähle deinen Mood",
                            style = MaterialTheme.typography.labelMedium,
                            color = glassTheme.textTertiary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        // Mood Options Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Mood.entries.forEach { mood ->
                                MoodOptionChip(
                                    mood = mood,
                                    isSelected = mood == currentMood,
                                    onClick = {
                                        onMoodSelected(mood)
                                        isExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// MARK: - AnimatedMoodIcon
/**
 * Animiertes Mood-Icon mit Glow-Effekt.
 */
@Composable
private fun AnimatedMoodIcon(
    mood: Mood,
    size: androidx.compose.ui.unit.Dp,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "iconPulse")
    
    // Sanfter Scale-Puls
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iconScale"
    )
    
    // Glow Puls
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowIntensity"
    )
    
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = mood.color.copy(alpha = glowIntensity),
                spotColor = mood.color.copy(alpha = glowIntensity * 0.7f)
            )
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        mood.color.copy(alpha = 0.2f),
                        mood.color.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        mood.color.copy(alpha = 0.5f),
                        mood.color.copy(alpha = 0.2f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(size * 0.75f),
            contentScale = ContentScale.Fit
        )
    }
}

// MARK: - MoodOptionChip
/**
 * Einzelne Mood-Auswahl-Option als Chip.
 */
@Composable
private fun MoodOptionChip(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    
    // Press State
    var isPressed by remember { mutableStateOf(false) }
    
    // Animationen
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.9f
            isSelected -> 1.05f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chipScale"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) mood.color.copy(alpha = 0.2f) else Color.Transparent,
        animationSpec = tween(200),
        label = "chipBg"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) mood.color.copy(alpha = 0.5f) else glassTheme.glassBorder.copy(alpha = 0.2f),
        animationSpec = tween(200),
        label = "chipBorder"
    )
    
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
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
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mini Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(mood.color.copy(alpha = if (isSelected) 0.15f else 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = mood.iconResId),
                contentDescription = mood.displayName,
                modifier = Modifier.size(32.dp),
                contentScale = ContentScale.Fit
            )
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        // Label
        Text(
            text = mood.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) mood.color else glassTheme.textSecondary
        )
    }
}

// MARK: - Previews

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun MoodWidgetLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        MoodWidget(
            greeting = "Guten Morgen",
            currentMood = Mood.FOCUSED,
            onMoodSelected = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun MoodWidgetDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        MoodWidget(
            greeting = "Guten Abend",
            currentMood = Mood.CREATIVE,
            onMoodSelected = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun MoodWidgetExpandedPreview() {
    PromptNoteTheme(darkTheme = true) {
        var mood by remember { mutableStateOf(Mood.STRESSED) }
        MoodWidget(
            greeting = "Nachmittag",
            currentMood = mood,
            onMoodSelected = { mood = it },
            modifier = Modifier.padding(16.dp)
        )
    }
}
