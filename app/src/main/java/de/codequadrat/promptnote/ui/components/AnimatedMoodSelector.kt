/**
 * AnimatedMoodSelector.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 21.01.26 - Custom Icons statt Emojis
 *
 * Beschreibung: Mood-Selector mit Auswahl-Animationen.
 * Scale + Bounce Effekt bei Auswahl.
 * Smooth Transitions zwischen Moods.
 * Verwendet Custom Icons aus drawable.
 * Optimiert fuer 60fps.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood

// MARK: - Konstanten

private const val ANIMATION_DURATION_FAST = 150

// MARK: - AnimatedMoodSelector

/**
 * Mood-Selector mit animierten Mood-Buttons.
 *
 * Jeder Mood hat eine eigene Farbe und ein Custom Icon.
 * Bei Auswahl animiert der Button mit Scale + Bounce.
 *
 * @param selectedMood Aktuell ausgewaehlter Mood (oder null)
 * @param onMoodSelected Callback wenn Mood ausgewaehlt wird
 * @param modifier Modifier
 */
@Composable
fun AnimatedMoodSelector(
    selectedMood: Mood?,
    onMoodSelected: (Mood) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Mood.entries.forEach { mood ->
            AnimatedMoodButton(
                mood = mood,
                isSelected = selectedMood == mood,
                onClick = { onMoodSelected(mood) }
            )
        }
    }
}

// MARK: - AnimatedMoodButton

/**
 * Einzelner Mood-Button mit Animationen.
 * Verwendet Custom Icon aus drawable.
 *
 * @param mood Der Mood den dieser Button repraesentiert
 * @param isSelected Ob dieser Mood ausgewaehlt ist
 * @param onClick Callback beim Klick
 * @param modifier Modifier
 */
@Composable
fun AnimatedMoodButton(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // MARK: - Animations
    
    // Scale mit Spring-Animation fuer Bounce-Effekt
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "mood_scale"
    )
    
    // Hintergrundfarbe animiert
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.2f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "mood_bg_color"
    )
    
    // Border-Farbe animiert
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "mood_border_color"
    )
    
    // Text-Farbe animiert
    val textColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "mood_text_color"
    )
    
    // Icon-Farbe animiert
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color
        } else {
            mood.color.copy(alpha = 0.6f)
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "mood_icon_color"
    )
    
    // MARK: - UI
    
    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = 2.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Custom Mood Icon (Original PNG mit Details)
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(48.dp),
            contentScale = ContentScale.Fit
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Label
        Text(
            text = mood.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

// MARK: - MoodChip (Kompakte Version)

/**
 * Kompakter Mood-Chip fuer Listen und Cards.
 * Verwendet Custom Icon aus drawable.
 *
 * @param mood Der anzuzeigende Mood
 * @param isSelected Ob dieser Mood ausgewaehlt ist
 * @param onClick Callback beim Klick (optional)
 * @param modifier Modifier
 */
@Composable
fun AnimatedMoodChip(
    mood: Mood,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chip_scale"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "chip_bg"
    )
    
    Row(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Custom Icon im Kreis
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(mood.color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = mood.iconResId),
                contentDescription = mood.displayName,
                modifier = Modifier.size(28.dp),
                contentScale = ContentScale.Fit
            )
        }
        
        // Label
        Text(
            text = mood.displayName,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) mood.color else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
