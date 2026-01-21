/**
 * PromptNoteFAB.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 20.01.26 - T-019 FAB mit Rotation Animation
 *
 * Beschreibung: Floating Action Button mit Glass Design.
 * Features:
 * - Press Scale Animation
 * - 45 Grad Rotation bei Expand
 * - Glow Effekt mit Pulsieren
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - Lokale Animation Konstanten

private object FabAnimScale {
    const val NORMAL = 1f
    const val PRESSED = 0.92f
    const val EXPANDED = 1.05f
    const val FAB_ROTATION = 45f
}

private const val ANIMATION_DURATION_FAST = 150

// MARK: - PromptNoteFAB
/**
 * Haupt-FAB mit Press-Feedback und Rotation Animation.
 *
 * @param onClick Click-Handler
 * @param modifier Modifier fuer das Layout
 * @param icon Icon im FAB (Standard: Add)
 * @param isExpanded Ob FAB expandiert ist (fuer 45 Grad Rotation)
 * @param contentDescription Beschreibung fuer Accessibility
 */
@Composable
fun PromptNoteFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    isExpanded: Boolean = false,
    contentDescription: String = "Neue Notiz"
) {
    val fabShape = RoundedCornerShape(20.dp)
    
    // Press State
    var isPressed by remember { mutableStateOf(false) }
    
    // Scale Animation
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> FabAnimScale.PRESSED
            isExpanded -> FabAnimScale.EXPANDED
            else -> FabAnimScale.NORMAL
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fab_scale"
    )
    
    // Rotation Animation (45 Grad bei Expand = "X" aus "+")
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) FabAnimScale.FAB_ROTATION else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fab_rotation"
    )
    
    // Glow Intensity
    val glowAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.5f
            isExpanded -> 0.6f
            else -> 0.4f
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "fab_glow"
    )
    
    Box(
        modifier = modifier
            .size(60.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Dynamic Glow Effekt
            .shadow(
                elevation = 12.dp,
                shape = fabShape,
                ambientColor = GlassPrimary.copy(alpha = glowAlpha),
                spotColor = GlassPrimary.copy(alpha = glowAlpha * 0.75f)
            )
            .clip(fabShape)
            // Gradient Background
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassPrimary,
                        GlassPrimary.copy(alpha = 0.85f)
                    )
                )
            )
            // Inner border highlight
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.1f)
                    )
                ),
                shape = fabShape
            )
            // Press Detection
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer {
                    rotationZ = rotation
                },
            tint = Color.White
        )
    }
}

// MARK: - Animated FAB Extended
/**
 * Erweiterter FAB mit Animation.
 */
@Composable
fun AnimatedFABExtended(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    isExpanded: Boolean = false
) {
    val fabShape = RoundedCornerShape(20.dp)
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) FabAnimScale.PRESSED else FabAnimScale.NORMAL,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fab_ext_scale"
    )
    
    val iconRotation by animateFloatAsState(
        targetValue = if (isExpanded) FabAnimScale.FAB_ROTATION else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fab_ext_rotation"
    )
    
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 10.dp,
                shape = fabShape,
                ambientColor = GlassPrimary.copy(alpha = 0.3f),
                spotColor = GlassPrimary.copy(alpha = 0.2f)
            )
            .clip(fabShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassPrimary,
                        GlassPrimary.copy(alpha = 0.85f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.1f)
                    )
                ),
                shape = fabShape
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
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { rotationZ = iconRotation },
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

// MARK: - Glass FAB Small
/**
 * Kleine FAB Variante mit Animation.
 */
@Composable
fun GlassFABSmall(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String = "Aktion"
) {
    val glassTheme = MaterialTheme.glassColors
    val fabShape = RoundedCornerShape(14.dp)
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fab_small_scale"
    )
    
    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 6.dp,
                shape = fabShape,
                ambientColor = glassTheme.glassGlow.copy(alpha = 0.2f),
                spotColor = glassTheme.glassGlow.copy(alpha = 0.1f)
            )
            .clip(fabShape)
            .background(
                color = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
            )
            .border(
                width = 1.dp,
                color = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                shape = fabShape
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
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = GlassPrimary
        )
    }
}

// =============================================================================
// MARK: - LEGACY SUPPORT
// =============================================================================

/**
 * Legacy Extended FAB (ohne isExpanded Parameter).
 */
@Composable
fun GlassFABExtended(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add
) {
    AnimatedFABExtended(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        isExpanded = false
    )
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun PromptNoteFABDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PromptNoteFAB(onClick = { })
            PromptNoteFAB(onClick = { }, isExpanded = true)
            GlassFABSmall(onClick = { })
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun GlassFABExtendedDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        GlassFABExtended(
            text = "Neue Notiz",
            onClick = { },
            modifier = Modifier.padding(24.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun PromptNoteFABLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PromptNoteFAB(onClick = { })
            GlassFABSmall(onClick = { })
        }
    }
}
