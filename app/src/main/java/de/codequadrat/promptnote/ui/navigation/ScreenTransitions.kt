/**
 * ScreenTransitions.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Wiederverwendbare Screen-Transition Animationen.
 * Kombiniert Fade + Slide fuer professionelle Uebergaenge.
 * Optimiert fuer 60fps.
 */

package de.codequadrat.promptnote.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import de.codequadrat.promptnote.ui.theme.AnimationDuration

// MARK: - Standard Screen Transitions

/**
 * Standard Enter-Transition: Fade + Slide von rechts.
 * Verwendet fuer normale Navigation vorwaerts.
 */
fun standardEnterTransition(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    ) + slideInHorizontally(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        ),
        initialOffsetX = { fullWidth -> fullWidth / 4 }
    )
}

/**
 * Standard Exit-Transition: Fade + Slide nach links.
 * Verwendet wenn neuer Screen erscheint.
 */
fun standardExitTransition(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    ) + slideOutHorizontally(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        ),
        targetOffsetX = { fullWidth -> -fullWidth / 4 }
    )
}

/**
 * Standard Pop-Enter-Transition: Fade + Slide von links.
 * Verwendet beim Zuruecknavigieren.
 */
fun standardPopEnterTransition(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    ) + slideInHorizontally(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        ),
        initialOffsetX = { fullWidth -> -fullWidth / 4 }
    )
}

/**
 * Standard Pop-Exit-Transition: Fade + Slide nach rechts.
 * Verwendet wenn zuruecknavigiert wird.
 */
fun standardPopExitTransition(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    ) + slideOutHorizontally(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        ),
        targetOffsetX = { fullWidth -> fullWidth / 4 }
    )
}

// MARK: - Vertical Transitions (Bottom Sheets, Dialogs)

/**
 * Enter von unten: Fade + Slide von unten.
 * Verwendet fuer Bottom Sheets und modale Screens.
 */
fun bottomEnterTransition(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    ) + slideInVertically(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        ),
        initialOffsetY = { fullHeight -> fullHeight / 3 }
    )
}

/**
 * Exit nach unten: Fade + Slide nach unten.
 * Verwendet beim Schliessen von Bottom Sheets.
 */
fun bottomExitTransition(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    ) + slideOutVertically(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        ),
        targetOffsetY = { fullHeight -> fullHeight / 3 }
    )
}

// MARK: - Scale Transitions (FAB, Dialogs)

/**
 * Scale Enter: Fade + Scale von 90% auf 100%.
 * Verwendet fuer Dialogs und Popups.
 */
fun scaleEnterTransition(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = AnimationDuration.fast
        )
    ) + scaleIn(
        animationSpec = tween(
            durationMillis = AnimationDuration.fast
        ),
        initialScale = 0.9f
    )
}

/**
 * Scale Exit: Fade + Scale von 100% auf 90%.
 * Verwendet beim Schliessen von Dialogs.
 */
fun scaleExitTransition(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = AnimationDuration.fast
        )
    ) + scaleOut(
        animationSpec = tween(
            durationMillis = AnimationDuration.fast
        ),
        targetScale = 0.9f
    )
}

// MARK: - Fade Only Transitions

/**
 * Nur Fade-In: Fuer subtile Uebergaenge.
 */
fun fadeOnlyEnterTransition(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    )
}

/**
 * Nur Fade-Out: Fuer subtile Uebergaenge.
 */
fun fadeOnlyExitTransition(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = AnimationDuration.medium
        )
    )
}

// MARK: - No Animation

/**
 * Keine Animation: Fuer sofortige Wechsel.
 */
fun noEnterTransition(): EnterTransition = EnterTransition.None

/**
 * Keine Animation: Fuer sofortige Wechsel.
 */
fun noExitTransition(): ExitTransition = ExitTransition.None
