/**
 * CalendarScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 23.01.26
 *
 * Beschreibung: Kalender-Dashboard Screen.
 * Zeigt Monatskalender, Aktivitaets-Heatmap und Statistiken.
 * Vollstaendig responsive fuer verschiedene Bildschirmgroessen.
 */

package de.codequadrat.promptnote.ui.screens.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.screens.calendar.components.ActivityHeatmap
import de.codequadrat.promptnote.ui.screens.calendar.components.DayDetailSheet
import de.codequadrat.promptnote.ui.screens.calendar.components.MonthCalendarGrid
import de.codequadrat.promptnote.ui.screens.calendar.components.StatisticsCards
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// =============================================================================
// MARK: - CalendarScreen
// =============================================================================

/**
 * Kalender-Dashboard Screen.
 *
 * @param viewModel ViewModel fuer State und Actions
 * @param onNavigateBack Callback fuer Zurueck-Navigation
 * @param onNoteClick Callback wenn auf eine Notiz geklickt wird
 */
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onNavigateBack: () -> Unit,
    onNoteClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    CalendarContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onTodayClick = viewModel::goToToday,
        onDayClick = viewModel::selectDate,
        onViewModeChange = viewModel::setViewMode,
        onDismissDetail = viewModel::closeDateDetail,
        onNoteClick = onNoteClick
    )
}

// =============================================================================
// MARK: - CalendarContent
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    onNavigateBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTodayClick: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onDismissDetail: () -> Unit,
    onNoteClick: (Long) -> Unit
) {
    val configuration = LocalConfiguration.current
    val isCompact = configuration.screenWidthDp < 360
    
    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    CalendarTopBar(
                        currentMonth = uiState.currentMonth,
                        isCompact = isCompact,
                        onNavigateBack = onNavigateBack,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onTodayClick = onTodayClick
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = if (isCompact) 12.dp else 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Kalender-Grid mit Animation
                    AnimatedContent(
                        targetState = uiState.currentMonth,
                        transitionSpec = {
                            val direction = if (targetState > initialState) 1 else -1
                            (slideInHorizontally { direction * it / 3 } + fadeIn())
                                .togetherWith(slideOutHorizontally { -direction * it / 3 } + fadeOut())
                        },
                        label = "monthTransition"
                    ) { _ ->
                        CalendarCard(
                            days = uiState.calendarDays,
                            selectedDate = uiState.selectedDate,
                            onDayClick = onDayClick,
                            isCompact = isCompact
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Legende
                    CalendarLegend(isCompact = isCompact)
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Aktivitaets-Heatmap
                    ActivityHeatmap(
                        notes = uiState.allNotes,
                        weeks = if (isCompact) 8 else 12
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Statistik-Karten
                    StatisticsCards(
                        statistics = uiState.statistics
                    )
                    
                    // Bottom Padding
                    Spacer(
                        modifier = Modifier
                            .height(100.dp)
                            .navigationBarsPadding()
                    )
                }
            }
            
            // Day Detail Bottom Sheet
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                DayDetailSheet(
                    isVisible = uiState.showDateDetail,
                    selectedDate = uiState.selectedDate,
                    notes = uiState.notesForSelectedDate,
                    onDismiss = onDismissDetail,
                    onNoteClick = onNoteClick
                )
            }
        }
    }
}

// =============================================================================
// MARK: - CalendarTopBar
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarTopBar(
    currentMonth: YearMonth,
    isCompact: Boolean,
    onNavigateBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTodayClick: () -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kalender Icon
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GlassPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = GlassPrimary
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = "Kalender",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = glassTheme.textPrimary
                    )
                    Text(
                        text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.GERMAN)} ${currentMonth.year}",
                        style = MaterialTheme.typography.bodySmall,
                        color = glassTheme.textSecondary
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    tint = glassTheme.textPrimary
                )
            }
        },
        actions = {
            // Today Button
            IconButton(onClick = onTodayClick) {
                Icon(
                    imageVector = Icons.Default.Today,
                    contentDescription = "Heute",
                    tint = GlassPrimary
                )
            }
            
            // Monat Navigation
            IconButton(onClick = onPreviousMonth) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Vorheriger Monat",
                    tint = glassTheme.textPrimary
                )
            }
            
            IconButton(onClick = onNextMonth) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Nächster Monat",
                    tint = glassTheme.textPrimary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        )
    )
}

// =============================================================================
// MARK: - CalendarCard
// =============================================================================

@Composable
private fun CalendarCard(
    days: List<CalendarDay>,
    selectedDate: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
    isCompact: Boolean
) {
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    val cardBackground = if (isDarkTheme) {
        Color(0xFF1A1F2C)
    } else {
        Color.White.copy(alpha = 0.95f)
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBackground)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassPrimary.copy(alpha = 0.3f),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(if (isCompact) 12.dp else 16.dp)
    ) {
        MonthCalendarGrid(
            days = days,
            selectedDate = selectedDate,
            onDayClick = onDayClick
        )
    }
}

// =============================================================================
// MARK: - CalendarLegend
// =============================================================================

@Composable
private fun CalendarLegend(
    isCompact: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isCompact) {
            Arrangement.SpaceEvenly
        } else {
            Arrangement.Center
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(
            color = GlassPrimary,
            label = if (isCompact) "Erstellt" else "Notiz erstellt"
        )
        
        if (!isCompact) {
            Spacer(modifier = Modifier.width(24.dp))
        }
        
        LegendItem(
            color = GlassError,
            label = "Deadline"
        )
        
        if (!isCompact) {
            Spacer(modifier = Modifier.width(24.dp))
        }
        
        LegendItem(
            color = GlassSuccess,
            label = "Erledigt"
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String
) {
    val glassTheme = MaterialTheme.glassColors
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glassTheme.textSecondary
        )
    }
}
