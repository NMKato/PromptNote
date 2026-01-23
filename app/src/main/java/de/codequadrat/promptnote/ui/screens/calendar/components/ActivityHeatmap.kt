/**
 * ActivityHeatmap.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 23.01.26
 *
 * Beschreibung: GitHub-Style Aktivitaets-Heatmap.
 * Zeigt die Aktivitaet der letzten Wochen als farbiges Grid.
 * Responsive fuer verschiedene Bildschirmgroessen.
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// =============================================================================
// MARK: - ActivityHeatmap
// =============================================================================

/**
 * GitHub-Style Aktivitaets-Heatmap.
 * Zeigt Aktivitaet der letzten Wochen.
 *
 * @param notes Alle Notizen fuer die Heatmap
 * @param weeks Anzahl der anzuzeigenden Wochen
 * @param modifier Optionaler Modifier
 */
@Composable
fun ActivityHeatmap(
    notes: List<Note>,
    weeks: Int = 12,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    
    // Responsive Anpassungen
    val isCompact = screenWidth < 360.dp
    val displayWeeks = if (isCompact) minOf(weeks, 8) else weeks
    val cellSize = if (isCompact) 10.dp else 14.dp
    val cellGap = if (isCompact) 2.dp else 3.dp
    
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    // Heatmap-Daten berechnen
    val heatmapData = remember(notes, displayWeeks) {
        calculateHeatmapData(notes, displayWeeks)
    }
    
    // Container mit Glass Design
    val containerBackground = if (isDarkTheme) {
        Color(0xFF1A1F2C)
    } else {
        Color.White.copy(alpha = 0.9f)
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(containerBackground)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassPrimary.copy(alpha = 0.3f),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        // Titel
        Text(
            text = "Aktivität",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = glassTheme.textPrimary
        )
        
        Text(
            text = "Letzte $displayWeeks Wochen",
            style = MaterialTheme.typography.bodySmall,
            color = glassTheme.textSecondary
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Heatmap Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Wochentags-Labels (nur wenn Platz)
            if (!isCompact) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(cellGap)
                ) {
                    // Leer fuer Alignment
                    Spacer(modifier = Modifier.height(cellSize))
                    
                    listOf("Mo", "", "Mi", "", "Fr", "", "").forEachIndexed { index, label ->
                        if (label.isNotEmpty()) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = glassTheme.textTertiary,
                                modifier = Modifier
                                    .height(cellSize)
                                    .padding(end = 4.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(cellSize))
                        }
                    }
                }
            }
            
            // Wochen-Spalten
            Row(
                horizontalArrangement = Arrangement.spacedBy(cellGap),
                modifier = Modifier.weight(1f)
            ) {
                heatmapData.forEachIndexed { weekIndex, weekData ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(cellGap)
                    ) {
                        // Monats-Label (nur bei erster Woche eines Monats)
                        val firstDayOfWeek = weekData.firstOrNull()?.first
                        val showMonthLabel = firstDayOfWeek?.dayOfMonth in 1..7
                        
                        if (showMonthLabel && firstDayOfWeek != null && !isCompact) {
                            Text(
                                text = firstDayOfWeek.month.getDisplayName(
                                    TextStyle.SHORT,
                                    Locale.GERMAN
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = glassTheme.textTertiary,
                                modifier = Modifier.height(cellSize)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(if (isCompact) 0.dp else cellSize))
                        }
                        
                        // Tages-Zellen
                        weekData.forEach { (date, count) ->
                            HeatmapCell(
                                activityCount = count,
                                maxCount = heatmapData.flatten().maxOfOrNull { it.second } ?: 1,
                                size = cellSize,
                                isDarkTheme = isDarkTheme
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Legende
        HeatmapLegend(
            cellSize = cellSize - 4.dp,
            isDarkTheme = isDarkTheme
        )
    }
}

// =============================================================================
// MARK: - HeatmapCell
// =============================================================================

/**
 * Einzelne Zelle in der Heatmap.
 */
@Composable
private fun HeatmapCell(
    activityCount: Int,
    maxCount: Int,
    size: Dp,
    isDarkTheme: Boolean
) {
    // Intensitaet berechnen (0-4 Level)
    val intensity = when {
        activityCount == 0 -> 0
        activityCount == 1 -> 1
        activityCount <= 3 -> 2
        activityCount <= 5 -> 3
        else -> 4
    }
    
    // Animierte Opacity
    val alpha by animateFloatAsState(
        targetValue = when (intensity) {
            0 -> 0.1f
            1 -> 0.3f
            2 -> 0.5f
            3 -> 0.7f
            else -> 1f
        },
        animationSpec = tween(300),
        label = "alpha"
    )
    
    // Farbe basierend auf Theme
    val cellColor = GlassPrimary.copy(alpha = alpha)
    val emptyColor = if (isDarkTheme) {
        Color(0xFF252B3B)
    } else {
        Color(0xFFE8ECF4)
    }
    
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(3.dp))
            .background(if (intensity == 0) emptyColor else cellColor)
    )
}

// =============================================================================
// MARK: - HeatmapLegend
// =============================================================================

/**
 * Legende fuer die Heatmap.
 */
@Composable
private fun HeatmapLegend(
    cellSize: Dp,
    isDarkTheme: Boolean
) {
    val glassTheme = MaterialTheme.glassColors
    val emptyColor = if (isDarkTheme) Color(0xFF252B3B) else Color(0xFFE8ECF4)
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Weniger",
            style = MaterialTheme.typography.labelSmall,
            color = glassTheme.textTertiary
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Level 0-4
        listOf(0.1f, 0.3f, 0.5f, 0.7f, 1f).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(cellSize)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (alpha == 0.1f) emptyColor
                        else GlassPrimary.copy(alpha = alpha)
                    )
            )
            Spacer(modifier = Modifier.width(2.dp))
        }
        
        Spacer(modifier = Modifier.width(4.dp))
        
        Text(
            text = "Mehr",
            style = MaterialTheme.typography.labelSmall,
            color = glassTheme.textTertiary
        )
    }
}

// =============================================================================
// MARK: - Helper Functions
// =============================================================================

/**
 * Berechnet die Heatmap-Daten aus den Notizen.
 * Gibt eine Liste von Wochen zurueck, jede Woche enthaelt 7 Tage mit Aktivitaetszahl.
 */
private fun calculateHeatmapData(
    notes: List<Note>,
    weeks: Int
): List<List<Pair<LocalDate, Int>>> {
    val today = LocalDate.now()
    val result = mutableListOf<List<Pair<LocalDate, Int>>>()
    
    // Aktivitaet pro Tag zaehlen
    val activityMap = mutableMapOf<LocalDate, Int>()
    notes.forEach { note ->
        val createdDate = note.createdAt.toLocalDate()
        activityMap[createdDate] = (activityMap[createdDate] ?: 0) + 1
        
        val updatedDate = note.updatedAt.toLocalDate()
        if (updatedDate != createdDate) {
            activityMap[updatedDate] = (activityMap[updatedDate] ?: 0) + 1
        }
    }
    
    // Wochen generieren (rueckwaerts von heute)
    val startOfCurrentWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
    
    for (weekOffset in (weeks - 1) downTo 0) {
        val weekStart = startOfCurrentWeek.minusWeeks(weekOffset.toLong())
        val weekDays = (0 until 7).map { dayOffset ->
            val date = weekStart.plusDays(dayOffset.toLong())
            date to (activityMap[date] ?: 0)
        }
        result.add(weekDays)
    }
    
    return result
}

// =============================================================================
// MARK: - Previews
// =============================================================================

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun ActivityHeatmapDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        ActivityHeatmap(
            notes = emptyList(),
            weeks = 12,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF, widthDp = 320)
@Composable
private fun ActivityHeatmapCompactPreview() {
    PromptNoteTheme(darkTheme = false) {
        ActivityHeatmap(
            notes = emptyList(),
            weeks = 8,
            modifier = Modifier.padding(8.dp)
        )
    }
}
