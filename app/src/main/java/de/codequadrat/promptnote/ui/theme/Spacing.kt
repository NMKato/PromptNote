/**
 * Spacing.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Spacing-System basierend auf 8dp Grid.
 */

package de.codequadrat.promptnote.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// MARK: - Spacing Data Class
data class Spacing(
    val extraSmall2: Dp = 2.dp,
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val smallMedium: Dp = 12.dp,
    val medium: Dp = 16.dp,
    val mediumLarge: Dp = 20.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp,
    val extraLarge2: Dp = 40.dp,
    val extraLarge3: Dp = 48.dp,
    val fab: Dp = 56.dp,
    val header: Dp = 64.dp,
    val bottomNav: Dp = 80.dp
)

// MARK: - CompositionLocal
val LocalSpacing = staticCompositionLocalOf { Spacing() }

// MARK: - Extension Property
val androidx.compose.material3.MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current
