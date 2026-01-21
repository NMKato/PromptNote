/**
 * AnimatedFab.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Floating Action Button mit Animations-Support.
 * Rotation (45 Grad) verwandelt Plus in X.
 * Scale-Animation beim Druecken.
 * Optimiert fuer 60fps.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.AnimationDuration
import de.codequadrat.promptnote.ui.theme.AnimationRotation
import de.codequadrat.promptnote.ui.theme.AnimationScale

// MARK: - AnimatedFab

/**
 * FAB mit Rotations-Animation.
 *
 * Wenn expanded = true, rotiert das Icon um 45 Grad.
 * Ein Plus-Icon wird so visuell zu einem X.
 *
 * @param onClick Callback beim Klick
 * @param expanded Ob der FAB "expandiert" ist (rotiert)
 * @param modifier Modifier
 * @param icon Icon das angezeigt wird
 * @param contentDescription Beschreibung fuer Accessibility
 * @param containerColor Hintergrundfarbe
 * @param contentColor Icon-Farbe
 */
@Composable
fun AnimatedFab(
    onClick: () -> Unit,
    expanded: Boolean = false,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    // MARK: - Animations
    
    val rotation by animateFloatAsState(
        targetValue = if (expanded) AnimationRotation.FAB_OPEN else AnimationRotation.FAB_CLOSED,
        animationSpec = tween(
            durationMillis = AnimationDuration.fast
        ),
        label = "fab_rotation"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (expanded) AnimationScale.PRESSED else AnimationScale.NORMAL,
        animationSpec = tween(
            durationMillis = AnimationDuration.fast
        ),
        label = "fab_scale"
    )
    
    // MARK: - UI
    
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.scale(scale),
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 6.dp,
            pressedElevation = 12.dp
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier
                .size(24.dp)
                .rotate(rotation)
        )
    }
}

// MARK: - PulsatingFab

/**
 * FAB mit Pulsier-Animation fuer Aufmerksamkeit.
 *
 * Nuetzlich um Nutzer auf eine Aktion hinzuweisen.
 *
 * @param onClick Callback beim Klick
 * @param pulsating Ob die Pulsier-Animation aktiv ist
 * @param modifier Modifier
 * @param icon Icon das angezeigt wird
 * @param contentDescription Beschreibung fuer Accessibility
 */
@Composable
fun PulsatingFab(
    onClick: () -> Unit,
    pulsating: Boolean = false,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (pulsating) 1.1f else 1f,
        animationSpec = tween(
            durationMillis = AnimationDuration.slow
        ),
        label = "fab_pulse"
    )
    
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.scale(scale),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
    }
}

// MARK: - MiniAnimatedFab

/**
 * Kleiner FAB mit Animation fuer sekundaere Aktionen.
 *
 * @param onClick Callback beim Klick
 * @param icon Icon das angezeigt wird
 * @param modifier Modifier
 * @param contentDescription Beschreibung fuer Accessibility
 */
@Composable
fun MiniAnimatedFab(
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}
