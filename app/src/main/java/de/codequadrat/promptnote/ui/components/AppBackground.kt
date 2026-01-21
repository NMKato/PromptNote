/**
 * AppBackground.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: App-Hintergrund Composable mit Theme-abhängigen Bildern.
 * Zeigt background_lightmode.png im Light Mode und background_darkmode.png im Dark Mode.
 * Der Hintergrund wechselt automatisch mit dem System-Theme.
 * Enthält einen subtilen Blur-Overlay für bessere Lesbarkeit.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.R
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - AppBackground Composable
/**
 * App-Hintergrund mit Theme-abhängigem Bild und Blur-Effekt.
 *
 * Zeigt automatisch das richtige Hintergrundbild basierend auf dem aktuellen Theme:
 * - Light Mode: background_lightmode.png
 * - Dark Mode: background_darkmode.png
 *
 * Ein subtiler Blur-Effekt und Overlay sorgen für bessere Lesbarkeit.
 *
 * @param modifier Optionaler Modifier
 * @param blurRadius Stärke des Blur-Effekts (Standard: 8dp)
 * @param overlayAlpha Alpha-Wert des Overlays (Standard: 0.3f für Light, 0.5f für Dark)
 * @param content Der Inhalt, der über dem Hintergrund angezeigt wird
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    blurRadius: Int = 8,
    overlayAlpha: Float? = null,
    content: @Composable () -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    // Wähle das richtige Hintergrundbild basierend auf dem Theme
    val backgroundResId = if (glassTheme.isDark) {
        R.drawable.background_darkmode
    } else {
        R.drawable.background_lightmode
    }
    
    // Standard Overlay-Alpha basierend auf Theme
    val effectiveOverlayAlpha = overlayAlpha ?: if (glassTheme.isDark) 0.5f else 0.3f
    
    // Overlay-Farbe basierend auf Theme
    val overlayColor = if (glassTheme.isDark) {
        Color(0xFF0A0E1A) // Dunkler Hintergrund
    } else {
        Color(0xFFF0F4FF) // Heller Hintergrund
    }
    
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Hintergrundbild mit Blur
        Image(
            painter = painterResource(id = backgroundResId),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(blurRadius.dp),
            contentScale = ContentScale.Crop
        )
        
        // Gradient Overlay für bessere Lesbarkeit
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            overlayColor.copy(alpha = effectiveOverlayAlpha * 0.8f),
                            overlayColor.copy(alpha = effectiveOverlayAlpha),
                            overlayColor.copy(alpha = effectiveOverlayAlpha * 0.9f)
                        )
                    )
                )
        )
        
        // Inhalt über dem Hintergrund
        content()
    }
}

// MARK: - AppBackgroundScaffold Composable
/**
 * Vereinfachte Version für Screens die den Hintergrund nutzen wollen.
 * Kombiniert AppBackground mit einem optionalen Overlay.
 *
 * @param modifier Optionaler Modifier
 * @param blurRadius Stärke des Blur-Effekts
 * @param content Der Inhalt
 */
@Composable
fun AppBackgroundScaffold(
    modifier: Modifier = Modifier,
    blurRadius: Int = 8,
    content: @Composable () -> Unit
) {
    AppBackground(
        modifier = modifier,
        blurRadius = blurRadius,
        content = content
    )
}
