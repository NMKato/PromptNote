/**
 * ShimmerEffect.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Shimmer-Effekt fuer Loading-States.
 * Zeigt animierte Platzhalter waehrend Daten geladen werden.
 * Optimiert fuer 60fps mit Infinite-Animation.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// MARK: - Shimmer Brush

/**
 * Erstellt einen animierten Shimmer-Brush.
 *
 * Der Brush bewegt sich horizontal ueber das Element
 * und erzeugt einen Glanz-Effekt.
 *
 * @param shimmerColors Liste der Farben fuer den Shimmer
 * @return Animierter Brush
 */
@Composable
fun shimmerBrush(
    shimmerColors: List<Color> = listOf(
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    )
): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    
    val translateAnimation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )
    
    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnimation - 500f, 0f),
        end = Offset(translateAnimation, 0f)
    )
}

// MARK: - ShimmerBox

/**
 * Einfache Box mit Shimmer-Effekt.
 *
 * @param modifier Modifier fuer die Box
 * @param height Hoehe der Box
 * @param width Breite der Box (null fuer fillMaxWidth)
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    width: Dp? = null
) {
    val brush = shimmerBrush()
    
    Box(
        modifier = modifier
            .then(
                if (width != null) {
                    Modifier.width(width)
                } else {
                    Modifier.fillMaxWidth()
                }
            )
            .height(height)
            .clip(RoundedCornerShape(4.dp))
            .background(brush)
    )
}

// MARK: - ShimmerCircle

/**
 * Kreis mit Shimmer-Effekt (fuer Avatare, Icons).
 *
 * @param modifier Modifier
 * @param size Groesse des Kreises
 */
@Composable
fun ShimmerCircle(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val brush = shimmerBrush()
    
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(brush)
    )
}

// MARK: - ShimmerNoteCard

/**
 * Shimmer-Platzhalter fuer eine NoteCard.
 *
 * Zeigt die ungefaehre Struktur einer Notiz-Karte
 * mit animiertem Shimmer-Effekt.
 */
@Composable
fun ShimmerNoteCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: Mood-Icon + Titel
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mood-Icon Platzhalter
                ShimmerCircle(size = 32.dp)
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Titel Platzhalter
                ShimmerBox(
                    height = 20.dp,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Body Preview (2 Zeilen)
            ShimmerBox(height = 14.dp)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ShimmerBox(
                height = 14.dp,
                width = 200.dp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Footer: Tags + Datum
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tags Platzhalter
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShimmerBox(height = 24.dp, width = 60.dp)
                    ShimmerBox(height = 24.dp, width = 50.dp)
                }
                
                // Datum Platzhalter
                ShimmerBox(height = 12.dp, width = 80.dp)
            }
        }
    }
}

// MARK: - ShimmerNoteList

/**
 * Liste von Shimmer-NoteCards fuer Loading-State.
 *
 * @param itemCount Anzahl der Platzhalter
 * @param modifier Modifier
 */
@Composable
fun ShimmerNoteList(
    itemCount: Int = 5,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(itemCount) {
            ShimmerNoteCard()
        }
    }
}
