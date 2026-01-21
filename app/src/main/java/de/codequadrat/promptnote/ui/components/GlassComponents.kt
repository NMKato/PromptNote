/**
 * GlassComponents.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Wiederverwendbare Glass-Design Komponenten.
 * Ultra Thin Glass Design mit Blur, Glow und subtilen Borders.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.glassColors

// =============================================================================
// MARK: - GLASS SURFACE
// =============================================================================

/**
 * Glass Surface - Hauptkomponente fuer Glass-Effekt.
 *
 * @param modifier Modifier
 * @param shape Form der Surface
 * @param glowEnabled Ob Glow-Effekt aktiviert ist
 * @param borderEnabled Ob Border sichtbar ist
 * @param content Inhalt der Surface
 */
@Composable
fun GlassSurfaceBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    glowEnabled: Boolean = true,
    borderEnabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    Box(
        modifier = modifier
            .then(
                if (glowEnabled) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = shape,
                        ambientColor = glassTheme.glassGlow.copy(alpha = glassTheme.glassGlowAlpha),
                        spotColor = glassTheme.glassGlow.copy(alpha = glassTheme.glassGlowAlpha)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(
                color = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
            )
            .then(
                if (borderEnabled) {
                    Modifier.border(
                        width = 1.dp,
                        color = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        shape = shape
                    )
                } else Modifier
            ),
        content = content
    )
}

/**
 * Glass Container - Speziell fuer Karten mit Content.
 */
@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    GlassSurfaceBox(
        modifier = modifier,
        shape = shape,
        content = content
    )
}

// =============================================================================
// MARK: - GLASS NAVIGATION BAR
// =============================================================================

/**
 * Glass Navigation Bar Background.
 */
@Composable
fun GlassNavBarBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        glassTheme.glassBackground.copy(alpha = 0.8f),
                        glassTheme.glassBackground.copy(alpha = 0.95f)
                    )
                )
            )
            .border(
                width = 0.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ),
        content = content
    )
}

// =============================================================================
// MARK: - GLASS TOP BAR
// =============================================================================

/**
 * Glass Top Bar Background.
 */
@Composable
fun GlassTopBarBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        glassTheme.glassBackground.copy(alpha = 0.95f),
                        glassTheme.glassBackground.copy(alpha = 0.8f),
                        Color.Transparent
                    )
                )
            )
            .border(
                width = 0.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha)
                    )
                ),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            ),
        content = content
    )
}

// =============================================================================
// MARK: - GLASS CHIP
// =============================================================================

/**
 * Glass Chip - Fuer Tags, Filter, etc.
 */
@Composable
fun GlassFilterChip(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    val backgroundColor = if (selected) {
        accentColor.copy(alpha = 0.2f)
    } else {
        glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.5f)
    }
    
    val borderColor = if (selected) {
        accentColor.copy(alpha = 0.5f)
    } else {
        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f)
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        content = content
    )
}

// =============================================================================
// MARK: - GLASS BUTTON
// =============================================================================

/**
 * Glass Icon Button Background.
 */
@Composable
fun GlassIconButtonBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.7f)
            )
            .border(
                width = 1.dp,
                color = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f),
                shape = RoundedCornerShape(12.dp)
            ),
        content = content
    )
}

// =============================================================================
// MARK: - GLASS DIVIDER
// =============================================================================

/**
 * Glass Divider - Subtile Trennlinie.
 */
@Composable
fun GlassDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp
) {
    val glassTheme = MaterialTheme.glassColors
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        Color.Transparent
                    )
                )
            )
            .padding(vertical = thickness / 2)
    )
}
