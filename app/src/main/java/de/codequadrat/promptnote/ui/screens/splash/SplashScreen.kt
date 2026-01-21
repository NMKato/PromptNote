/**
 * SplashScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Splash Screen mit App-Logo.
 * Zeigt das Logo basierend auf dem aktuellen Theme (Light/Dark).
 * Mit Fade-In Animation und automatischer Navigation nach Delay.
 */

package de.codequadrat.promptnote.ui.screens.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.R
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import kotlinx.coroutines.delay

// MARK: - SplashScreen
/**
 * Splash Screen mit animiertem Logo.
 *
 * @param onSplashComplete Callback wenn Splash fertig ist
 * @param splashDuration Dauer des Splash Screens in Millisekunden
 */
@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit,
    splashDuration: Long = 3000L
) {
    var startAnimation by remember { mutableStateOf(false) }
    
    // Starte Animation nach kurzer Verzögerung
    LaunchedEffect(Unit) {
        startAnimation = true
        delay(splashDuration)
        onSplashComplete()
    }
    
    SplashContent(
        isAnimated = startAnimation
    )
}

// MARK: - SplashContent
/**
 * Stateless Content für den Splash Screen.
 */
@Composable
private fun SplashContent(
    isAnimated: Boolean
) {
    val glassTheme = MaterialTheme.glassColors
    
    // Wähle das richtige Logo basierend auf dem Theme
    val logoResId = if (glassTheme.isDark) {
        R.drawable.promptnote_logo_darkmode
    } else {
        R.drawable.promptnote_logo_lightmode
    }
    
    // Fade-In Animation
    val alpha by animateFloatAsState(
        targetValue = if (isAnimated) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "splash_alpha"
    )
    
    // Scale Animation
    val scale by animateFloatAsState(
        targetValue = if (isAnimated) 1f else 0.8f,
        animationSpec = tween(durationMillis = 800),
        label = "splash_scale"
    )
    
    // App Background mit stärkerem Blur für Splash
    AppBackground(
        blurRadius = 12,
        overlayAlpha = if (glassTheme.isDark) 0.7f else 0.5f
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.alpha(alpha)
            ) {
                // App Logo
                Image(
                    painter = painterResource(id = logoResId),
                    contentDescription = "PromptNote Logo",
                    modifier = Modifier.size((180 * scale).dp),
                    contentScale = ContentScale.Fit
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // App Name
                Text(
                    text = "PromptNote",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPrimary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Tagline
                Text(
                    text = "Deine Gedanken, dein Mood",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glassTheme.textSecondary
                )
            }
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SplashScreenLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        SplashContent(isAnimated = true)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SplashScreenDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        SplashContent(isAnimated = true)
    }
}
