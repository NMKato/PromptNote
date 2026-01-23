/**
 * StatisticsCards.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 23.01.26
 *
 * Beschreibung: Statistik-Karten fuer den Calendar Screen.
 * Zeigt wichtige Metriken wie Notizen-Anzahl, Streaks, etc.
 * Responsive Grid-Layout fuer verschiedene Bildschirmgroessen.
 */

package de.codequadrat.promptnote.ui.screens.calendar.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.screens.calendar.CalendarStatistics
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

// =============================================================================
// MARK: - StatisticsCards
// =============================================================================

/**
 * Grid von Statistik-Karten.
 * 2 Spalten auf normalen Bildschirmen, 1 Spalte auf schmalen.
 *
 * @param statistics Die Statistik-Daten
 * @param modifier Optionaler Modifier
 */
@Composable
fun StatisticsCards(
    statistics: CalendarStatistics,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val isCompact = screenWidth < 360.dp
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isCompact) {
            // Einspaltiges Layout fuer schmale Bildschirme
            StatCard(
                icon = Icons.Default.Description,
                iconColor = GlassPrimary,
                title = "Gesamt",
                value = statistics.totalNotes.toString(),
                subtitle = "Notizen"
            )
            
            StatCard(
                icon = Icons.Default.LocalFireDepartment,
                iconColor = FavoriteActive,
                title = "Streak",
                value = "${statistics.streakDays} Tage",
                subtitle = "in Folge aktiv"
            )
            
            StatCard(
                icon = Icons.Default.TrendingUp,
                iconColor = GlassSuccess,
                title = "Diese Woche",
                value = statistics.notesThisWeek.toString(),
                subtitle = "neue Notizen"
            )
            
            if (statistics.openDeadlines > 0 || statistics.overdueDeadlines > 0) {
                StatCard(
                    icon = Icons.Default.Schedule,
                    iconColor = if (statistics.overdueDeadlines > 0) GlassError else GlassPrimary,
                    title = "Deadlines",
                    value = statistics.openDeadlines.toString(),
                    subtitle = if (statistics.overdueDeadlines > 0) {
                        "${statistics.overdueDeadlines} überfällig!"
                    } else "offen"
                )
            }
        } else {
            // Zweispaltiges Layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.Default.Description,
                    iconColor = GlassPrimary,
                    title = "Gesamt",
                    value = statistics.totalNotes.toString(),
                    subtitle = "Notizen",
                    modifier = Modifier.weight(1f)
                )
                
                StatCard(
                    icon = Icons.Default.LocalFireDepartment,
                    iconColor = FavoriteActive,
                    title = "Streak",
                    value = "${statistics.streakDays}",
                    subtitle = "Tage aktiv",
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.Default.TrendingUp,
                    iconColor = GlassSuccess,
                    title = "Diese Woche",
                    value = statistics.notesThisWeek.toString(),
                    subtitle = "Notizen",
                    modifier = Modifier.weight(1f)
                )
                
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    iconColor = GlassSuccess,
                    title = "Erledigt",
                    value = statistics.completedNotes.toString(),
                    subtitle = "Notizen",
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Deadlines Row (nur wenn vorhanden)
            if (statistics.openDeadlines > 0 || statistics.overdueDeadlines > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.Schedule,
                        iconColor = GlassPrimary,
                        title = "Offen",
                        value = statistics.openDeadlines.toString(),
                        subtitle = "Deadlines",
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (statistics.overdueDeadlines > 0) {
                        StatCard(
                            icon = Icons.Default.Warning,
                            iconColor = GlassError,
                            title = "Überfällig",
                            value = statistics.overdueDeadlines.toString(),
                            subtitle = "Deadlines!",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Produktivster Tag
                        StatCard(
                            icon = Icons.Default.Star,
                            iconColor = FavoriteActive,
                            title = "Bester Tag",
                            value = statistics.mostProductiveDay?.getDisplayName(
                                TextStyle.SHORT,
                                Locale.GERMAN
                            ) ?: "-",
                            subtitle = "produktivster",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// MARK: - StatCard
// =============================================================================

/**
 * Einzelne Statistik-Karte mit Glass Design.
 */
@Composable
private fun StatCard(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    val cardBackground = if (isDarkTheme) {
        Color(0xFF1A1F2C)
    } else {
        Color.White.copy(alpha = 0.95f)
    }
    
    // Animierter Wert
    val animatedScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(300),
        label = "scale"
    )
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBackground)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        iconColor.copy(alpha = 0.3f),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon mit Hintergrund
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = iconColor
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = glassTheme.textSecondary
                )
                
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = iconColor
                )
                
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glassTheme.textTertiary
                )
            }
        }
    }
}

// =============================================================================
// MARK: - Previews
// =============================================================================

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun StatisticsCardsDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        StatisticsCards(
            statistics = CalendarStatistics(
                totalNotes = 47,
                notesThisWeek = 12,
                notesThisMonth = 28,
                completedNotes = 15,
                openDeadlines = 3,
                overdueDeadlines = 1,
                mostProductiveDay = DayOfWeek.WEDNESDAY,
                streakDays = 7
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF, widthDp = 320)
@Composable
private fun StatisticsCardsCompactPreview() {
    PromptNoteTheme(darkTheme = false) {
        StatisticsCards(
            statistics = CalendarStatistics(
                totalNotes = 23,
                notesThisWeek = 5,
                completedNotes = 8,
                streakDays = 3
            ),
            modifier = Modifier.padding(8.dp)
        )
    }
}
