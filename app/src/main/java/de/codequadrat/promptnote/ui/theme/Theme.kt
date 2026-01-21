/**
 * Theme.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 *
 * Beschreibung: Material 3 Theme fuer PromptNote.
 * Ultra Thin Glass Design mit modernem Glasmorphismus-Look.
 */

package de.codequadrat.promptnote.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// =============================================================================
// MARK: - GLASS THEME CONFIGURATION
// =============================================================================

/**
 * Glass Theme Konfiguration fuer einfachen Zugriff auf Glass-spezifische Farben.
 */
data class GlassThemeColors(
    val glassBackground: Color,
    val glassBackgroundAlpha: Float,
    val glassBorder: Color,
    val glassBorderAlpha: Float,
    val glassGlow: Color,
    val glassGlowAlpha: Float,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val iconDefault: Color,
    val iconActive: Color,
    val isDark: Boolean
)

val LocalGlassTheme = staticCompositionLocalOf {
    GlassThemeColors(
        glassBackground = GlassSurface.darkBackground,
        glassBackgroundAlpha = GlassSurface.darkBackgroundAlpha,
        glassBorder = GlassSurface.darkBorder,
        glassBorderAlpha = GlassSurface.darkBorderAlpha,
        glassGlow = GlassSurface.darkGlow,
        glassGlowAlpha = GlassSurface.darkGlowAlpha,
        textPrimary = GlassTextPrimaryDark,
        textSecondary = GlassTextSecondaryDark,
        textTertiary = GlassTextTertiaryDark,
        iconDefault = GlassIconDark,
        iconActive = GlassIconActive,
        isDark = true
    )
}

// MARK: - Dark Glass Theme
private val DarkGlassTheme = GlassThemeColors(
    glassBackground = GlassSurface.darkBackground,
    glassBackgroundAlpha = GlassSurface.darkBackgroundAlpha,
    glassBorder = GlassSurface.darkBorder,
    glassBorderAlpha = GlassSurface.darkBorderAlpha,
    glassGlow = GlassSurface.darkGlow,
    glassGlowAlpha = GlassSurface.darkGlowAlpha,
    textPrimary = GlassTextPrimaryDark,
    textSecondary = GlassTextSecondaryDark,
    textTertiary = GlassTextTertiaryDark,
    iconDefault = GlassIconDark,
    iconActive = GlassIconActive,
    isDark = true
)

// MARK: - Light Glass Theme
private val LightGlassTheme = GlassThemeColors(
    glassBackground = GlassSurface.lightBackground,
    glassBackgroundAlpha = GlassSurface.lightBackgroundAlpha,
    glassBorder = GlassSurface.lightBorder,
    glassBorderAlpha = GlassSurface.lightBorderAlpha,
    glassGlow = GlassSurface.lightGlow,
    glassGlowAlpha = GlassSurface.lightGlowAlpha,
    textPrimary = GlassTextPrimaryLight,
    textSecondary = GlassTextSecondaryLight,
    textTertiary = GlassTextTertiaryLight,
    iconDefault = GlassIconLight,
    iconActive = GlassIconActive,
    isDark = false
)

// =============================================================================
// MARK: - MATERIAL 3 COLOR SCHEMES
// =============================================================================

// MARK: - Dark Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    error = GlassError,
    onError = Color.White,
    errorContainer = GlassError.copy(alpha = 0.2f),
    onErrorContainer = GlassErrorLight,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    scrim = ScrimDark,
    inverseSurface = SurfaceLight,
    inverseOnSurface = OnSurfaceLight,
    inversePrimary = PrimaryLight
)

// MARK: - Light Color Scheme
private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    error = GlassError,
    onError = Color.White,
    errorContainer = GlassError.copy(alpha = 0.1f),
    onErrorContainer = GlassErrorLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    scrim = ScrimLight,
    inverseSurface = SurfaceDark,
    inverseOnSurface = OnSurfaceDark,
    inversePrimary = PrimaryDark
)

// =============================================================================
// MARK: - THEME COMPOSABLE
// =============================================================================

@Composable
fun PromptNoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,  // Deaktiviert fuer konsistentes Glass Design
    content: @Composable () -> Unit
) {
    // Material Color Scheme
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    // Glass Theme
    val glassTheme = if (darkTheme) DarkGlassTheme else LightGlassTheme

    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalGlassTheme provides glassTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

// =============================================================================
// MARK: - THEME EXTENSIONS
// =============================================================================

/**
 * Einfacher Zugriff auf Glass Theme Farben.
 */
val MaterialTheme.glassColors: GlassThemeColors
    @Composable
    get() = LocalGlassTheme.current

/**
 * Prueft ob Dark Theme aktiv ist.
 */
val MaterialTheme.isDarkTheme: Boolean
    @Composable
    get() = isSystemInDarkTheme()
