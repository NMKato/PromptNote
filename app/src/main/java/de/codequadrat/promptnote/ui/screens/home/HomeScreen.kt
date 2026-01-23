/**
 * HomeScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 21.01.26 - Neues MoodWidget mit integrierter Auswahl
 * Updated: 23.01.26 - Quick Stats mit Completed/Favoriten Buttons
 * Updated: 23.01.26 - Kalender-Button in Header
 *
 * Beschreibung: Home-Screen von PromptNote mit Glass Design.
 * Zeigt aktuellen Mood (mit Widget), Quick Stats, letzte Notizen und Quick-Actions.
 */

package de.codequadrat.promptnote.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.screens.home.components.EmptyState
import de.codequadrat.promptnote.ui.screens.home.components.MoodWidget
import de.codequadrat.promptnote.ui.screens.home.components.RecentNotesList
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.LocalDateTime

// MARK: - HomeScreen
/**
 * Home-Screen der App mit Glass Design.
 *
 * @param viewModel ViewModel für State und Actions
 * @param onNoteClick Callback wenn auf eine Notiz geklickt wird
 * @param onCreateNoteClick Callback wenn eine neue Notiz erstellt werden soll
 * @param onSeeAllNotesClick Callback wenn auf "Alle anzeigen" geklickt wird
 * @param onCompletedClick Callback wenn auf "Erledigt" geklickt wird
 * @param onFavoritesClick Callback wenn auf "Favoriten" geklickt wird (optional)
 * @param onCalendarClick Callback wenn auf Kalender geklickt wird
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNoteClick: (Long) -> Unit,
    onCreateNoteClick: () -> Unit,
    onSeeAllNotesClick: () -> Unit,
    onCompletedClick: (() -> Unit)? = null,
    onFavoritesClick: (() -> Unit)? = null,
    onCalendarClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    
    HomeContent(
        uiState = uiState,
        onMoodSelected = viewModel::changeMood,
        onNoteClick = onNoteClick,
        onFavoriteClick = viewModel::toggleFavorite,
        onCreateNoteClick = onCreateNoteClick,
        onSeeAllNotesClick = onSeeAllNotesClick,
        onCompletedClick = onCompletedClick,
        onFavoritesClick = onFavoritesClick,
        onCalendarClick = onCalendarClick
    )
}

// MARK: - HomeContent
/**
 * Stateless Content für den Home-Screen.
 */
@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onMoodSelected: (Mood) -> Unit,
    onNoteClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    onCreateNoteClick: () -> Unit,
    onSeeAllNotesClick: () -> Unit,
    onCompletedClick: (() -> Unit)?,
    onFavoritesClick: (() -> Unit)?,
    onCalendarClick: (() -> Unit)?
) {
    val glassTheme = MaterialTheme.glassColors
    
    // App Background mit automatischem Light/Dark Mode
    AppBackground {
        // Loading State
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = GlassPrimary
                )
            }
            return@AppBackground
        }
        
        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // MARK: - Header mit Kalender-Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Titel-Bereich
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.greeting,
                        style = MaterialTheme.typography.titleMedium,
                        color = glassTheme.textSecondary
                    )
                    Text(
                        text = "Wie geht's dir heute?",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = glassTheme.textPrimary
                    )
                }
                
                // Kalender-Button
                if (onCalendarClick != null) {
                    CalendarButton(onClick = onCalendarClick)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // MARK: - Mood Widget (ohne Greeting - jetzt im Header)
            MoodWidgetCompact(
                currentMood = uiState.currentMood,
                onMoodSelected = onMoodSelected
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // MARK: - Quick Stats (Erledigt + Favoriten)
            if (uiState.completedCount > 0 || uiState.favoriteCount > 0) {
                QuickStatsRow(
                    completedCount = uiState.completedCount,
                    favoriteCount = uiState.favoriteCount,
                    onCompletedClick = onCompletedClick,
                    onFavoritesClick = onFavoritesClick
                )
                
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Recent Notes oder Empty State
            if (uiState.recentNotes.isEmpty()) {
                EmptyState(
                    onCreateNoteClick = onCreateNoteClick
                )
            } else {
                RecentNotesList(
                    notes = uiState.recentNotes,
                    onNoteClick = onNoteClick,
                    onFavoriteClick = onFavoriteClick,
                    onSeeAllClick = onSeeAllNotesClick
                )
            }
            
            // Bottom padding für FAB
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

// MARK: - CalendarButton
/**
 * Kalender-Button mit Glass Design.
 */
@Composable
private fun CalendarButton(
    onClick: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val glassTheme = MaterialTheme.glassColors
    
    val buttonBackground = if (isDarkTheme) {
        Color(0xFF1E2433)
    } else {
        Color.White
    }
    
    Box(
        modifier = Modifier
            .size(48.dp)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = GlassPrimary.copy(alpha = 0.2f),
                spotColor = GlassPrimary.copy(alpha = 0.15f)
            )
            .clip(CircleShape)
            .background(buttonBackground)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassPrimary.copy(alpha = 0.4f),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = "Kalender öffnen",
            modifier = Modifier.size(24.dp),
            tint = GlassPrimary
        )
    }
}

// MARK: - MoodWidgetCompact
/**
 * Kompakte Version des MoodWidgets (ohne Greeting Text).
 */
@Composable
private fun MoodWidgetCompact(
    currentMood: Mood,
    onMoodSelected: (Mood) -> Unit
) {
    // Delegiere an das Original MoodWidget mit leerem Greeting
    MoodWidget(
        greeting = "",  // Leer, da Greeting jetzt im Header ist
        currentMood = currentMood,
        onMoodSelected = onMoodSelected,
        showGreeting = false
    )
}

// MARK: - QuickStatsRow
/**
 * Quick Stats Zeile mit Erledigt und Favoriten Buttons.
 */
@Composable
private fun QuickStatsRow(
    completedCount: Int,
    favoriteCount: Int,
    onCompletedClick: (() -> Unit)?,
    onFavoritesClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Completed Button
        if (completedCount > 0 && onCompletedClick != null) {
            QuickStatButton(
                icon = Icons.Default.CheckCircle,
                label = "Erledigt",
                count = completedCount,
                color = GlassSuccess,
                onClick = onCompletedClick,
                modifier = Modifier.weight(1f)
            )
        }
        
        // Favoriten Button
        if (favoriteCount > 0 && onFavoritesClick != null) {
            QuickStatButton(
                icon = Icons.Default.Star,
                label = "Favoriten",
                count = favoriteCount,
                color = FavoriteActive,
                onClick = onFavoritesClick,
                modifier = Modifier.weight(1f)
            )
        } else if (completedCount > 0 && onCompletedClick != null) {
            // Spacer um Layout auszugleichen
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

// MARK: - QuickStatButton
/**
 * Einzelner Quick Stat Button mit Glass Design.
 */
@Composable
private fun QuickStatButton(
    icon: ImageVector,
    label: String,
    count: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val glassTheme = MaterialTheme.glassColors
    
    val cardBackground = if (isDarkTheme) {
        Color(0xFF1E2433)
    } else {
        Color.White
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBackground.copy(alpha = 0.9f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        color.copy(alpha = 0.4f),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        color.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon mit Hintergrund
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = color
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = glassTheme.textSecondary
                )
            }
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    PromptNoteTheme {
        HomeContent(
            uiState = HomeUiState(
                currentMood = Mood.FOCUSED,
                greeting = "Guten Morgen",
                isLoading = false,
                completedCount = 5,
                favoriteCount = 3,
                recentNotes = listOf(
                    Note(
                        id = 1,
                        title = "Meeting Notes",
                        body = "- Punkt 1\n- Punkt 2",
                        mood = Mood.FOCUSED,
                        isFavorite = true,
                        updatedAt = LocalDateTime.now().minusMinutes(5)
                    ),
                    Note(
                        id = 2,
                        body = "Neue Idee für das Projekt",
                        mood = Mood.CREATIVE,
                        updatedAt = LocalDateTime.now().minusHours(2)
                    )
                )
            ),
            onMoodSelected = {},
            onNoteClick = {},
            onFavoriteClick = {},
            onCreateNoteClick = {},
            onSeeAllNotesClick = {},
            onCompletedClick = {},
            onFavoritesClick = {},
            onCalendarClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        HomeContent(
            uiState = HomeUiState(
                currentMood = Mood.CREATIVE,
                greeting = "Guten Abend",
                isLoading = false,
                completedCount = 12,
                favoriteCount = 0,
                recentNotes = listOf(
                    Note(
                        id = 1,
                        title = "Abendgedanken",
                        body = "Heute war ein guter Tag",
                        mood = Mood.CREATIVE,
                        updatedAt = LocalDateTime.now().minusMinutes(30)
                    )
                )
            ),
            onMoodSelected = {},
            onNoteClick = {},
            onFavoriteClick = {},
            onCreateNoteClick = {},
            onSeeAllNotesClick = {},
            onCompletedClick = {},
            onFavoritesClick = null,
            onCalendarClick = {}
        )
    }
}
