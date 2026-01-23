/**
 * MonthCalendarGrid.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 23.01.26
 *
 * Beschreibung: Responsive Monatskalender-Grid mit Glass Design.
 * Zeigt Tage mit Aktivitaets-Indikatoren.
 * Passt sich automatisch an verschiedene Bildschirmgroessen an.
 */

package de.codequadrat.promptnote.ui.screens.calendar.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.screens.calendar.CalendarDay
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// =============================================================================
// MARK: - MonthCalendarGrid
// =============================================================================

/**
 * Responsive Monatskalender-Grid.
 *
 * @param days Liste der CalendarDays (42 Tage fuer 6 Wochen)
 * @param selectedDate Aktuell ausgewaehltes Datum
 * @param onDayClick Callback wenn auf einen Tag geklickt wird
 * @param modifier Optionaler Modifier
 */
@Composable
fun MonthCalendarGrid(
    days: List<CalendarDay>,
    selectedDate: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    
    // Responsive Berechnung
    val isCompact = screenWidth < 360.dp
    val cellPadding = if (isCompact) 2.dp else 4.dp
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Wochentags-Header
        WeekdayHeader(isCompact = isCompact)
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Kalender-Grid (6 Wochen)
        Column(
            verticalArrangement = Arrangement.spacedBy(cellPadding)
        ) {
            for (week in 0 until 6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(cellPadding)
                ) {
                    for (dayIndex in 0 until 7) {
                        val dayPosition = week * 7 + dayIndex
                        if (dayPosition < days.size) {
                            val day = days[dayPosition]
                            CalendarDayCell(
                                day = day,
                                isSelected = day.date == selectedDate,
                                isCompact = isCompact,
                                onClick = { onDayClick(day.date) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// MARK: - WeekdayHeader
// =============================================================================

/**
 * Header mit Wochentagen (Mo, Di, Mi, ...).
 */
@Composable
private fun WeekdayHeader(
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val locale = Locale.GERMAN
    
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Montag bis Sonntag
        DayOfWeek.entries.forEach { dayOfWeek ->
            val dayName = dayOfWeek.getDisplayName(
                if (isCompact) TextStyle.NARROW else TextStyle.SHORT,
                locale
            )
            
            Text(
                text = dayName,
                style = if (isCompact) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.labelMedium
                },
                fontWeight = FontWeight.Medium,
                color = glassTheme.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// =============================================================================
// MARK: - CalendarDayCell
// =============================================================================

/**
 * Einzelne Tages-Zelle im Kalender.
 * Zeigt Tag-Nummer und Aktivitaets-Indikatoren.
 */
@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    isSelected: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    // Animationen
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isSelected -> GlassPrimary.copy(alpha = 0.2f)
            day.isToday -> GlassPrimary.copy(alpha = 0.1f)
            else -> Color.Transparent
        },
        label = "backgroundColor"
    )
    
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> GlassPrimary.copy(alpha = 0.5f)
            day.isToday -> GlassPrimary.copy(alpha = 0.3f)
            else -> Color.Transparent
        },
        label = "borderColor"
    )
    
    // Text-Farbe basierend auf Status
    val textColor = when {
        !day.isCurrentMonth -> glassTheme.textTertiary.copy(alpha = 0.5f)
        day.isToday -> GlassPrimary
        isSelected -> GlassPrimary
        else -> glassTheme.textPrimary
    }
    
    // Zellen-Groesse responsive
    val cellShape = RoundedCornerShape(if (isCompact) 8.dp else 12.dp)
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale)
            .clip(cellShape)
            .background(backgroundColor)
            .then(
                if (isSelected || day.isToday) {
                    Modifier.border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = borderColor,
                        shape = cellShape
                    )
                } else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(if (isCompact) 2.dp else 4.dp)
        ) {
            // Tag-Nummer
            Text(
                text = day.date.dayOfMonth.toString(),
                style = if (isCompact) {
                    MaterialTheme.typography.bodySmall
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = textColor
            )
            
            // Aktivitaets-Indikatoren (nur wenn Platz)
            if (day.hasActivity && !isCompact) {
                Spacer(modifier = Modifier.height(2.dp))
                ActivityIndicators(
                    day = day,
                    size = 4.dp
                )
            } else if (day.hasActivity && isCompact) {
                // Nur ein einzelner Punkt bei kompakter Ansicht
                Spacer(modifier = Modifier.height(1.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                day.deadlines > 0 -> GlassError
                                day.notesCreated > 0 -> GlassPrimary
                                day.completedNotes > 0 -> GlassSuccess
                                else -> glassTheme.textTertiary
                            }
                        )
                )
            }
        }
    }
}

// =============================================================================
// MARK: - ActivityIndicators
// =============================================================================

/**
 * Kleine Punkte die verschiedene Aktivitaeten anzeigen.
 */
@Composable
private fun ActivityIndicators(
    day: CalendarDay,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Erstellt (Blau)
        if (day.notesCreated > 0) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(GlassPrimary)
            )
        }
        
        // Deadline (Rot)
        if (day.deadlines > 0) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(GlassError)
            )
        }
        
        // Erledigt (Gruen)
        if (day.completedNotes > 0) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(GlassSuccess)
            )
        }
        
        // Mood-Farbe (wenn vorhanden und kein anderer Indikator)
        if (day.dominantMood != null && 
            day.notesCreated == 0 && 
            day.deadlines == 0 && 
            day.completedNotes == 0) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(day.dominantMood.color)
            )
        }
    }
}

// =============================================================================
// MARK: - Previews
// =============================================================================

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun MonthCalendarGridDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        val today = LocalDate.now()
        val sampleDays = (1..42).map { index ->
            val date = today.minusDays((21 - index).toLong())
            CalendarDay(
                date = date,
                isCurrentMonth = index in 4..34,
                isToday = index == 21,
                notesCreated = if (index % 3 == 0) 2 else 0,
                deadlines = if (index == 25) 1 else 0,
                completedNotes = if (index % 5 == 0) 1 else 0
            )
        }
        
        MonthCalendarGrid(
            days = sampleDays,
            selectedDate = today,
            onDayClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF, widthDp = 320)
@Composable
private fun MonthCalendarGridCompactPreview() {
    PromptNoteTheme(darkTheme = false) {
        val today = LocalDate.now()
        val sampleDays = (1..42).map { index ->
            val date = today.minusDays((21 - index).toLong())
            CalendarDay(
                date = date,
                isCurrentMonth = index in 4..34,
                isToday = index == 21,
                notesCreated = if (index % 4 == 0) 1 else 0
            )
        }
        
        MonthCalendarGrid(
            days = sampleDays,
            selectedDate = null,
            onDayClick = {},
            modifier = Modifier.padding(8.dp)
        )
    }
}
