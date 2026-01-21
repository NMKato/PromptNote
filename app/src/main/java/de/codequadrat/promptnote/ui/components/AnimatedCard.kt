/**
 * AnimatedCard.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Wiederverwendbare Card-Komponente mit
 * Press-Feedback durch Scale-Animation. Optimiert fuer 60fps.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.AnimationDuration
import de.codequadrat.promptnote.ui.theme.AnimationScale

// MARK: - Konstanten

private const val ANIMATION_DURATION_FAST = 150

// MARK: - AnimatedCard Composable

/**
 * Card mit Press-Feedback Animation.
 *
 * Beim Druecken skaliert die Card leicht nach unten (97%),
 * beim Loslassen zurueck auf 100%. Die Animation ist fluessig
 * und gibt taktiles Feedback.
 *
 * @param onClick Callback beim Klick
 * @param modifier Modifier fuer die Card
 * @param enabled Ob die Card klickbar ist
 * @param shape Form der Card
 * @param content Inhalt der Card
 */
@Composable
fun AnimatedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CardDefaults.shape,
    content: @Composable BoxScope.() -> Unit
) {
    // MARK: - State
    
    var isPressed by remember { mutableStateOf(false) }
    
    // MARK: - Animation
    
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> AnimationScale.NORMAL
            isPressed -> AnimationScale.PRESSED
            else -> AnimationScale.NORMAL
        },
        animationSpec = tween(
            durationMillis = ANIMATION_DURATION_FAST
        ),
        label = "card_scale_animation"
    )
    
    // MARK: - UI
    
    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            try {
                                awaitRelease()
                            } finally {
                                isPressed = false
                            }
                        },
                        onTap = {
                            onClick()
                        }
                    )
                }
            },
        shape = shape
    ) {
        Box(content = content)
    }
}

// MARK: - AnimatedElevatedCard Composable

/**
 * Elevated Card mit Press-Feedback Animation.
 *
 * Wie AnimatedCard, aber mit Elevation fuer mehr Tiefe.
 *
 * @param onClick Callback beim Klick
 * @param modifier Modifier fuer die Card
 * @param enabled Ob die Card klickbar ist
 * @param content Inhalt der Card
 */
@Composable
fun AnimatedElevatedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    // MARK: - State
    
    var isPressed by remember { mutableStateOf(false) }
    
    // MARK: - Animation
    
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> AnimationScale.NORMAL
            isPressed -> AnimationScale.PRESSED
            else -> AnimationScale.NORMAL
        },
        animationSpec = tween(
            durationMillis = ANIMATION_DURATION_FAST
        ),
        label = "elevated_card_scale_animation"
    )
    
    // MARK: - UI
    
    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            try {
                                awaitRelease()
                            } finally {
                                isPressed = false
                            }
                        },
                        onTap = {
                            onClick()
                        }
                    )
                }
            },
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Box(content = content)
    }
}
