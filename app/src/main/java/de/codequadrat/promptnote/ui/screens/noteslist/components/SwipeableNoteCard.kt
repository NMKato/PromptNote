/**
 * SwipeableNoteCard.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 21.01.26 - Farbstreifen 20dp, Previews hinzugefuegt
 *
 * Beschreibung: Swipeable Card-Komponente mit animiertem Press-Feedback.
 * Features:
 * - Scale Animation bei Press (96%)
 * - Swipe-Left: Loeschen mit Reveal Animation
 * - Swipe-Right: Favorit Toggle mit Icon Animation
 * - 20dp breiter Mood-Farbstreifen links
 */

package de.codequadrat.promptnote.ui.screens.noteslist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.domain.model.Tag
import de.codequadrat.promptnote.ui.screens.notedetail.components.TagsRow
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// MARK: - Konstanten

private object SwipeAnimScale {
    const val NORMAL = 1f
    const val PRESSED = 0.96f
}

private const val ANIMATION_DURATION_FAST = 150

/** Breite des Mood-Farbstreifens links */
private val MOOD_STRIP_WIDTH = 20.dp

// MARK: - SwipeableNoteCard

/**
 * Swipeable Card mit Press-Feedback und Swipe-Animationen.
 *
 * @param note Die anzuzeigende Notiz
 * @param onNoteClick Callback wenn Notiz getippt wird
 * @param onDelete Callback wenn nach links geswiped (loeschen)
 * @param onToggleFavorite Callback wenn nach rechts geswiped (favorit)
 * @param modifier Modifier fuer die Card
 */
@Composable
fun SwipeableNoteCard(
    note: Note,
    onNoteClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    // MARK: - Swipe State
    
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete()
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    onToggleFavorite()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )
    
    // Reset nach Favorit-Toggle
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
    
    // MARK: - UI
    
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            AnimatedSwipeBackground(
                dismissState = dismissState,
                isFavorite = note.isFavorite
            )
        },
        content = {
            GlassNoteCardContent(
                note = note,
                onClick = onNoteClick,
                modifier = modifier
            )
        },
        modifier = modifier
    )
}

// MARK: - Animated Swipe Background

/**
 * Animierter Hintergrund mit Reveal-Effekt und Icon-Animation.
 */
@Composable
private fun AnimatedSwipeBackground(
    dismissState: SwipeToDismissBoxState,
    isFavorite: Boolean
) {
    val direction = dismissState.dismissDirection
    val progress = dismissState.progress
    
    // Hintergrundfarbe mit Animation
    val backgroundColor by animateColorAsState(
        targetValue = when (direction) {
            SwipeToDismissBoxValue.EndToStart -> GlassError
            SwipeToDismissBoxValue.StartToEnd -> FavoriteActive
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "swipe_bg_color"
    )
    
    // Icon Scale basierend auf Swipe-Progress
    val iconScale by animateFloatAsState(
        targetValue = when {
            dismissState.targetValue == SwipeToDismissBoxValue.Settled -> 0.6f
            progress > 0.3f -> 1.2f
            else -> 0.8f + (progress * 1.3f)
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "swipe_icon_scale"
    )
    
    // Icon Rotation fuer Loeschen
    val iconRotation by animateFloatAsState(
        targetValue = when {
            direction == SwipeToDismissBoxValue.EndToStart && progress > 0.5f -> -15f
            else -> 0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "swipe_icon_rotation"
    )
    
    // Background Alpha basierend auf Progress
    val bgAlpha = when {
        direction == SwipeToDismissBoxValue.Settled -> 0f
        else -> (progress * 1.5f).coerceIn(0f, 0.9f)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor.copy(alpha = bgAlpha))
            .padding(horizontal = 24.dp),
        contentAlignment = when (direction) {
            SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
            else -> Alignment.Center
        }
    ) {
        when (direction) {
            SwipeToDismissBoxValue.EndToStart -> {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Loeschen",
                    tint = Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                            rotationZ = iconRotation
                        }
                )
            }
            SwipeToDismissBoxValue.StartToEnd -> {
                Icon(
                    imageVector = if (isFavorite) Icons.Outlined.StarOutline else Icons.Default.Star,
                    contentDescription = if (isFavorite) "Von Favoriten entfernen" else "Zu Favoriten",
                    tint = Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                            if (progress > 0.5f) {
                                rotationZ = (progress - 0.5f) * 30f
                            }
                        }
                )
            }
            else -> { }
        }
    }
}

// MARK: - Glass Note Card Content

/**
 * Glass Note Card mit Press-Feedback Animation.
 * Design: Weisser/Glass Hintergrund mit 20dp Mood-Farbstreifen links.
 */
@Composable
fun GlassNoteCardContent(
    note: Note,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val cardShape = RoundedCornerShape(16.dp)
    
    // Press State
    var isPressed by remember { mutableStateOf(false) }
    
    // Scale Animation fuer Press-Feedback
    val scale by animateFloatAsState(
        targetValue = if (isPressed) SwipeAnimScale.PRESSED else SwipeAnimScale.NORMAL,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_press_scale"
    )
    
    // Elevation Animation
    val elevation by animateFloatAsState(
        targetValue = if (isPressed) 2f else 6f,
        animationSpec = tween(durationMillis = ANIMATION_DURATION_FAST),
        label = "card_elevation"
    )
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Shadow
            .shadow(
                elevation = elevation.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.1f),
                spotColor = Color.Black.copy(alpha = 0.05f)
            )
            .clip(cardShape)
            // Press Detection
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            }
    ) {
        // MARK: - Mood Accent Strip (20dp breit, volle Hoehe)
        Box(
            modifier = Modifier
                .width(MOOD_STRIP_WIDTH)
                .fillMaxHeight()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            note.mood.color,
                            note.mood.color.copy(alpha = 0.7f)
                        )
                    )
                )
        )
        
        // MARK: - Content Column (weisser/glass Hintergrund)
        Column(
            modifier = Modifier
                .weight(1f)
                .background(glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha))
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // MARK: Header Row (Titel + Favorit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Titel - MEHRZEILIG (max 2 Zeilen)
                Text(
                    text = note.title?.ifEmpty { "Ohne Titel" } ?: "Ohne Titel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = glassTheme.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                // Favorit Icon
                if (note.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Favorit",
                        tint = FavoriteActive,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // MARK: Body Preview
            if (note.body.isNotEmpty()) {
                Text(
                    text = note.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glassTheme.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // MARK: Meta Row (Mood Chip, Tags, Datum)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    GlassMoodChip(mood = note.mood)
                    
                    if (note.tags.isNotEmpty()) {
                        TagsRow(
                            tags = note.tags,
                            maxVisible = 2
                        )
                    }
                }
                
                Text(
                    text = note.updatedAt.format(
                        DateTimeFormatter.ofPattern("dd.MM.yy")
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = glassTheme.textTertiary
                )
            }
        }
    }
}

// MARK: - Glass Mood Chip

@Composable
private fun GlassMoodChip(
    mood: Mood,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(mood.color.copy(alpha = 0.15f))
            .border(
                width = 0.5.dp,
                color = mood.color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Custom Mood Icon (Original PNG mit Details)
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(28.dp),
            contentScale = ContentScale.Fit
        )
        Text(
            text = mood.displayName,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = mood.color
        )
    }
}

// MARK: - Previews

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun GlassNoteCardLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Lange Titel Card - Kreativ
            GlassNoteCardContent(
                note = Note(
                    id = 1,
                    title = "PPSK Website redesign Modern Ultrathin Material Design System",
                    body = "• Mit CMS\n• 3d animation\n• Responsive Design",
                    mood = Mood.CREATIVE,
                    isFavorite = true,
                    updatedAt = LocalDateTime.now()
                ),
                onClick = {}
            )
            
            // Kurze Titel Card - Fokussiert
            GlassNoteCardContent(
                note = Note(
                    id = 2,
                    title = "Meeting Notes",
                    body = "Wichtige Punkte besprochen",
                    mood = Mood.FOCUSED,
                    isFavorite = false,
                    tags = listOf(
                        Tag(id = 1, name = "Arbeit"),
                        Tag(id = 2, name = "Meeting")
                    ),
                    updatedAt = LocalDateTime.now().minusHours(2)
                ),
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun GlassNoteCardDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Gestresste Notiz
            GlassNoteCardContent(
                note = Note(
                    id = 1,
                    title = "Deadline naechste Woche - Projekt muss fertig werden!",
                    body = "Noch viel zu tun:\n• Tests schreiben\n• Dokumentation",
                    mood = Mood.STRESSED,
                    isFavorite = true,
                    tags = listOf(Tag(id = 1, name = "Dringend")),
                    updatedAt = LocalDateTime.now().minusMinutes(30)
                ),
                onClick = {}
            )
            
            // Neutrale Notiz ohne Titel
            GlassNoteCardContent(
                note = Note(
                    id = 2,
                    title = null,
                    body = "Eine schnelle Notiz ohne Titel",
                    mood = Mood.NEUTRAL,
                    updatedAt = LocalDateTime.now().minusDays(1)
                ),
                onClick = {}
            )
        }
    }
}
