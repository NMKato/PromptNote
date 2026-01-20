/**
 * Color.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Farb-Definitionen für PromptNote.
 * Enthält Mood-Farben, Glass-Effekt Farben und Material 3 Theme Farben.
 */

package de.codequadrat.promptnote.ui.theme

import androidx.compose.ui.graphics.Color

// MARK: - Mood Colors
/**
 * Mood-Farben für die verschiedenen Stimmungen.
 * Creative (#08415C) ist verbindlich laut Spec.
 */
val MoodCreative = Color(0xFF08415C)    // Blau-Grün (verbindlich)
val MoodFocused = Color(0xFF6B4EE6)     // Lila
val MoodStressed = Color(0xFFE6734E)    // Orange-Rot
val MoodNeutral = Color(0xFF6B7280)     // Grau

// MARK: - Mood Color Variants
val MoodCreativeLight = Color(0xFF0A6E8A)
val MoodCreativeDark = Color(0xFF062F42)
val MoodFocusedLight = Color(0xFF8B72FF)
val MoodFocusedDark = Color(0xFF4A3AA0)
val MoodStressedLight = Color(0xFFFF8A6B)
val MoodStressedDark = Color(0xFFB85A3D)
val MoodNeutralLight = Color(0xFF9CA3AF)
val MoodNeutralDark = Color(0xFF4B5563)

// MARK: - Background Colors
val BackgroundDark = Color(0xFF0F0F1A)
val BackgroundLight = Color(0xFFF8F9FC)
val SurfaceDark = Color(0xFF1A1A2E)
val SurfaceLight = Color(0xFFFFFFFF)

// MARK: - Glass Effect Colors
val GlassWhite = Color(0xFFFFFFFF)
val GlassBlack = Color(0xFF000000)
const val GlassBackgroundAlpha = 0.08f
const val GlassBorderAlpha = 0.12f
const val GlassBackgroundAlphaLight = 0.6f
const val GlassBorderAlphaLight = 0.2f

// MARK: - Text Colors
val TextPrimaryDark = Color(0xFFFFFFFF)
val TextSecondaryDark = Color(0xFFB0B0B0)
val TextTertiaryDark = Color(0xFF808080)
val TextPrimaryLight = Color(0xFF1A1A2E)
val TextSecondaryLight = Color(0xFF6B7280)
val TextTertiaryLight = Color(0xFF9CA3AF)

// MARK: - Accent Colors
val AccentSuccess = Color(0xFF4CAF50)
val AccentSuccessLight = Color(0xFF81C784)
val AccentWarning = Color(0xFFFF9800)
val AccentWarningLight = Color(0xFFFFB74D)
val AccentError = Color(0xFFE53935)
val AccentErrorLight = Color(0xFFEF5350)
val AccentInfo = Color(0xFF2196F3)
val AccentInfoLight = Color(0xFF64B5F6)

// MARK: - Favorite Color
val FavoriteActive = Color(0xFFFFD700)
val FavoriteInactive = Color(0xFF9CA3AF)

// MARK: - Reminder Color
val ReminderActive = Color(0xFF2196F3)  // Blau fuer aktive Reminder
val ReminderInactive = Color(0xFF9CA3AF)

// MARK: - Material 3 Theme Colors (Dark)
val PrimaryDark = MoodCreative
val OnPrimaryDark = Color.White
val PrimaryContainerDark = MoodCreativeDark
val OnPrimaryContainerDark = Color.White

val SecondaryDark = MoodFocused
val OnSecondaryDark = Color.White
val SecondaryContainerDark = MoodFocusedDark
val OnSecondaryContainerDark = Color.White

val TertiaryDark = MoodStressed
val OnTertiaryDark = Color.White
val TertiaryContainerDark = MoodStressedDark
val OnTertiaryContainerDark = Color.White

// MARK: - Material 3 Theme Colors (Light)
val PrimaryLight = MoodCreative
val OnPrimaryLight = Color.White
val PrimaryContainerLight = Color(0xFFD0E8F0)
val OnPrimaryContainerLight = MoodCreative

val SecondaryLight = MoodFocused
val OnSecondaryLight = Color.White
val SecondaryContainerLight = Color(0xFFE8E0FF)
val OnSecondaryContainerLight = MoodFocused

val TertiaryLight = MoodStressed
val OnTertiaryLight = Color.White
val TertiaryContainerLight = Color(0xFFFFE0D6)
val OnTertiaryContainerLight = MoodStressed

// MARK: - Divider & Border Colors
val DividerDark = Color.White.copy(alpha = 0.12f)
val DividerLight = Color.Black.copy(alpha = 0.12f)

// MARK: - Scrim & Overlay
val ScrimDark = Color.Black.copy(alpha = 0.6f)
val ScrimLight = Color.Black.copy(alpha = 0.4f)
