/**
 * Dimensions.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Dimension-Konstanten für Icons, Elevations und andere Größen.
 */

package de.codequadrat.promptnote.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// MARK: - Icon Sizes
object IconSize {
    val extraSmall: Dp = 16.dp
    val small: Dp = 20.dp
    val medium: Dp = 24.dp
    val large: Dp = 28.dp
    val extraLarge: Dp = 32.dp
    val hero: Dp = 40.dp
    val onboarding: Dp = 48.dp
    val moodSelector: Dp = 64.dp
}

// MARK: - Elevation
object Elevation {
    val none: Dp = 0.dp
    val extraSmall: Dp = 1.dp
    val small: Dp = 2.dp
    val medium: Dp = 4.dp
    val large: Dp = 6.dp
    val extraLarge: Dp = 8.dp
    val fab: Dp = 12.dp
    val modal: Dp = 16.dp
}

// MARK: - Border Width
object BorderWidth {
    val hairline: Dp = 0.5.dp
    val thin: Dp = 1.dp
    val medium: Dp = 1.5.dp
    val thick: Dp = 2.dp
    val moodAccent: Dp = 3.dp
}

// MARK: - Component Sizes
object ComponentSize {
    val minTouchTarget: Dp = 48.dp
    val buttonHeight: Dp = 56.dp
    val buttonHeightSmall: Dp = 40.dp
    val fab: Dp = 56.dp
    val fabSmall: Dp = 40.dp
    val fabExtendedMinWidth: Dp = 96.dp
    val cardMinHeight: Dp = 120.dp
    val moodCardSize: Dp = 160.dp
    val bottomNavHeight: Dp = 80.dp
    val topAppBarHeight: Dp = 64.dp
    val chipHeight: Dp = 32.dp
    val chipHeightLarge: Dp = 40.dp
    val avatar: Dp = 40.dp
    val avatarLarge: Dp = 56.dp
    val divider: Dp = 1.dp
}

// MARK: - Animation Durations
object AnimationDuration {
    const val extraFast: Int = 150
    const val fast: Int = 200
    const val medium: Int = 300
    const val slow: Int = 400
    const val extraSlow: Int = 500
}

// MARK: - Glass Effect Constants
object GlassEffect {
    const val backgroundAlpha: Float = 0.08f
    const val borderAlpha: Float = 0.12f
    val blurRadius: Dp = 16.dp
    const val darkOverlayAlpha: Float = 0.20f
    const val patternAlpha: Float = 0.04f
}
