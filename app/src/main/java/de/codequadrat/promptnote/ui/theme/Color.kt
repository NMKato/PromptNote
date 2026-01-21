/**
 * Color.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 *
 * Beschreibung: Farb-Definitionen fuer PromptNote.
 * Ultra Thin Glass Design mit modernem Glasmorphismus-Look.
 */

package de.codequadrat.promptnote.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// MARK: - GLASS DESIGN SYSTEM
// =============================================================================

// MARK: - Primary Brand Colors
/**
 * Haupt-Akzentfarbe - Leuchtendes Blau passend zum Logo
 */
val GlassPrimary = Color(0xFF4A9FFF)           // Leuchtendes Blau
val GlassPrimaryLight = Color(0xFF7AB8FF)      // Helleres Blau
val GlassPrimaryDark = Color(0xFF2563EB)       // Kraeftigeres Blau

// MARK: - Background Colors (Deep & Clean)
/**
 * Dark Mode: Tiefes Dunkelblau wie im Logo
 * Light Mode: Helles Eisblau/Weiss
 */
val GlassBackgroundDark = Color(0xFF0A0E1A)    // Tiefes Dunkelblau
val GlassBackgroundLight = Color(0xFFF0F4FF)   // Helles Eisblau

val GlassSurfaceDark = Color(0xFF0F1424)       // Etwas heller fuer Cards
val GlassSurfaceLight = Color(0xFFFAFCFF)      // Fast Weiss

// MARK: - Glass Surface Colors
/**
 * Semi-transparente Oberflaechen fuer den Glass-Effekt
 */
object GlassSurface {
    // Dark Mode Glass
    val darkBackground = Color(0xFF1A1F35)
    val darkBackgroundAlpha = 0.6f
    val darkBorder = Color(0xFF4A9FFF)
    val darkBorderAlpha = 0.2f
    val darkGlow = Color(0xFF4A9FFF)
    val darkGlowAlpha = 0.15f
    
    // Light Mode Glass
    val lightBackground = Color(0xFFFFFFFF)
    val lightBackgroundAlpha = 0.7f
    val lightBorder = Color(0xFFCCDDFF)
    val lightBorderAlpha = 0.5f
    val lightGlow = Color(0xFFFFFFFF)
    val lightGlowAlpha = 0.8f
}

// MARK: - Text Colors (High Contrast)
/**
 * Text-Farben mit hohem Kontrast fuer gute Lesbarkeit
 */
val GlassTextPrimaryDark = Color(0xFFFFFFFF)       // Reines Weiss
val GlassTextSecondaryDark = Color(0xFFB8C5E0)     // Helles Blaugrau
val GlassTextTertiaryDark = Color(0xFF7A8AA8)      // Gedaempftes Blaugrau

val GlassTextPrimaryLight = Color(0xFF0A0E1A)      // Tiefes Dunkelblau
val GlassTextSecondaryLight = Color(0xFF3D4A66)    // Mittleres Blaugrau
val GlassTextTertiaryLight = Color(0xFF6B7A99)     // Helles Blaugrau

// MARK: - Icon/Button Colors
/**
 * Farben fuer Icons und Buttons
 */
val GlassIconDark = Color(0xFFB8C5E0)
val GlassIconLight = Color(0xFF3D4A66)
val GlassIconActive = Color(0xFF4A9FFF)

// =============================================================================
// MARK: - MOOD COLORS (Updated for Glass Design)
// =============================================================================

/**
 * Mood-Farben - Leuchtend fuer Glass Design
 * - Fokussiert: Gruenlich (Produktivitaet)
 * - Kreativ: Orange (Inspiration)
 * - Gestresst: Roetlich (Dringlichkeit)
 * - Neutral: Babyblau Neon Glass (Ausgeglichen)
 */
val MoodFocused = Color(0xFF10B981)       // Smaragdgruen - Produktiv
val MoodCreative = Color(0xFFFF9500)      // Orange - Inspiriert
val MoodStressed = Color(0xFFFF6B6B)      // Korallrot - Unter Druck
val MoodNeutral = Color(0xFF64D2FF)       // Babyblau Neon - Ausgeglichen

// Mood Variants fuer Gradients/Highlights
val MoodFocusedLight = Color(0xFF34D399)   // Helles Smaragdgruen
val MoodFocusedDark = Color(0xFF059669)    // Dunkles Smaragdgruen
val MoodCreativeLight = Color(0xFFFFAC33)  // Helles Orange
val MoodCreativeDark = Color(0xFFE68600)   // Dunkles Orange
val MoodStressedLight = Color(0xFFFF8A8A)  // Helles Rot
val MoodStressedDark = Color(0xFFDC2626)   // Dunkles Rot
val MoodNeutralLight = Color(0xFF8ADDFF)   // Helles Babyblau
val MoodNeutralDark = Color(0xFF40C4FF)    // Kraeftiges Babyblau

// Mood Container Colors (fuer Chips/Tags)
val MoodFocusedContainer = Color(0xFF10B981).copy(alpha = 0.15f)
val MoodCreativeContainer = Color(0xFFFF9500).copy(alpha = 0.15f)
val MoodStressedContainer = Color(0xFFFF6B6B).copy(alpha = 0.15f)
val MoodNeutralContainer = Color(0xFF64D2FF).copy(alpha = 0.15f)

// =============================================================================
// MARK: - SEMANTIC COLORS
// =============================================================================

// MARK: - Status Colors
val GlassSuccess = Color(0xFF10B981)           // Smaragdgruen
val GlassSuccessLight = Color(0xFF34D399)
val GlassWarning = Color(0xFFF59E0B)           // Bernstein
val GlassWarningLight = Color(0xFFFBBF24)
val GlassError = Color(0xFFEF4444)             // Rot
val GlassErrorLight = Color(0xFFF87171)
val GlassInfo = Color(0xFF4A9FFF)              // Info = Primary

// MARK: - Favorite Color
val FavoriteActive = Color(0xFFFFD700)         // Gold
val FavoriteInactive = Color(0xFF6B7A99)

// MARK: - Reminder Color
val ReminderActive = Color(0xFF4A9FFF)         // Blau
val ReminderInactive = Color(0xFF6B7A99)

// =============================================================================
// MARK: - MATERIAL 3 THEME MAPPING
// =============================================================================

// MARK: - Dark Theme
val PrimaryDark = GlassPrimary
val OnPrimaryDark = Color.White
val PrimaryContainerDark = GlassPrimaryDark.copy(alpha = 0.3f)
val OnPrimaryContainerDark = GlassPrimaryLight

val SecondaryDark = MoodFocused
val OnSecondaryDark = Color.White
val SecondaryContainerDark = MoodFocusedDark.copy(alpha = 0.3f)
val OnSecondaryContainerDark = MoodFocusedLight

val TertiaryDark = MoodStressed
val OnTertiaryDark = Color.White
val TertiaryContainerDark = MoodStressedDark.copy(alpha = 0.3f)
val OnTertiaryContainerDark = MoodStressedLight

val BackgroundDark = GlassBackgroundDark
val OnBackgroundDark = GlassTextPrimaryDark
val SurfaceDark = GlassSurfaceDark
val OnSurfaceDark = GlassTextPrimaryDark
val SurfaceVariantDark = Color(0xFF1A1F35)
val OnSurfaceVariantDark = GlassTextSecondaryDark

val OutlineDark = GlassSurface.darkBorder.copy(alpha = 0.3f)
val OutlineVariantDark = GlassSurface.darkBorder.copy(alpha = 0.15f)

// MARK: - Light Theme
val PrimaryLight = GlassPrimaryDark
val OnPrimaryLight = Color.White
val PrimaryContainerLight = GlassPrimary.copy(alpha = 0.15f)
val OnPrimaryContainerLight = GlassPrimaryDark

val SecondaryLight = MoodFocusedDark
val OnSecondaryLight = Color.White
val SecondaryContainerLight = MoodFocused.copy(alpha = 0.15f)
val OnSecondaryContainerLight = MoodFocusedDark

val TertiaryLight = MoodStressedDark
val OnTertiaryLight = Color.White
val TertiaryContainerLight = MoodStressed.copy(alpha = 0.15f)
val OnTertiaryContainerLight = MoodStressedDark

val BackgroundLight = GlassBackgroundLight
val OnBackgroundLight = GlassTextPrimaryLight
val SurfaceLight = GlassSurfaceLight
val OnSurfaceLight = GlassTextPrimaryLight
val SurfaceVariantLight = Color(0xFFE8EEFF)
val OnSurfaceVariantLight = GlassTextSecondaryLight

val OutlineLight = GlassSurface.lightBorder
val OutlineVariantLight = GlassSurface.lightBorder.copy(alpha = 0.5f)

// =============================================================================
// MARK: - LEGACY SUPPORT (fuer bestehenden Code)
// =============================================================================

// Glass Effect Colors (Legacy)
val GlassWhite = Color(0xFFFFFFFF)
val GlassBlack = Color(0xFF000000)
const val GlassBackgroundAlpha = 0.08f
const val GlassBorderAlpha = 0.12f
const val GlassBackgroundAlphaLight = 0.6f
const val GlassBorderAlphaLight = 0.2f

// Text Colors (Legacy)
val TextPrimaryDark = GlassTextPrimaryDark
val TextSecondaryDark = GlassTextSecondaryDark
val TextTertiaryDark = GlassTextTertiaryDark
val TextPrimaryLight = GlassTextPrimaryLight
val TextSecondaryLight = GlassTextSecondaryLight
val TextTertiaryLight = GlassTextTertiaryLight

// Accent Colors (Legacy)
val AccentSuccess = GlassSuccess
val AccentSuccessLight = GlassSuccessLight
val AccentWarning = GlassWarning
val AccentWarningLight = GlassWarningLight
val AccentError = GlassError
val AccentErrorLight = GlassErrorLight
val AccentInfo = GlassInfo
val AccentInfoLight = GlassPrimaryLight

// Divider & Border Colors
val DividerDark = GlassSurface.darkBorder.copy(alpha = 0.2f)
val DividerLight = GlassSurface.lightBorder.copy(alpha = 0.3f)

// Scrim & Overlay
val ScrimDark = Color.Black.copy(alpha = 0.6f)
val ScrimLight = Color.Black.copy(alpha = 0.4f)
