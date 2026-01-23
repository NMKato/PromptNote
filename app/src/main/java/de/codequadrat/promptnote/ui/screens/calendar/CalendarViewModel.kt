/**
 * CalendarViewModel.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 23.01.26
 *
 * Beschreibung: ViewModel fuer den Calendar Screen.
 * Verwaltet Kalender-Daten, Statistiken und Ansichtsmodi.
 * Unterstuetzt Monats-, Wochen- und Tagesansicht.
 */

package de.codequadrat.promptnote.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.codequadrat.promptnote.data.repository.NoteRepository
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.domain.model.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

// =============================================================================
// MARK: - Enums
// =============================================================================

/**
 * Ansichtsmodus fuer den Kalender.
 */
enum class CalendarViewMode {
    MONTH,      // Monatsansicht (Standard)
    WEEK,       // Wochenansicht
    YEAR        // Jahresuebersicht (Heatmap)
}

// =============================================================================
// MARK: - Data Classes
// =============================================================================

/**
 * Daten fuer einen einzelnen Tag im Kalender.
 */
data class CalendarDay(
    val date: LocalDate,
    val isCurrentMonth: Boolean = true,
    val isToday: Boolean = false,
    val notesCreated: Int = 0,
    val notesUpdated: Int = 0,
    val deadlines: Int = 0,
    val completedNotes: Int = 0,
    val dominantMood: Mood? = null,
    val notes: List<Note> = emptyList()
) {
    /**
     * Gesamtaktivitaet des Tages (fuer Heatmap).
     */
    val activityLevel: Int
        get() = notesCreated + notesUpdated + completedNotes
    
    /**
     * Ob der Tag Aktivitaet hat.
     */
    val hasActivity: Boolean
        get() = activityLevel > 0 || deadlines > 0
}

/**
 * Statistiken fuer den gewaehlten Zeitraum.
 */
data class CalendarStatistics(
    val totalNotes: Int = 0,
    val notesThisWeek: Int = 0,
    val notesThisMonth: Int = 0,
    val completedNotes: Int = 0,
    val openDeadlines: Int = 0,
    val overdueDeadlines: Int = 0,
    val mostProductiveDay: DayOfWeek? = null,
    val averageNotesPerDay: Float = 0f,
    val moodDistribution: Map<Mood, Int> = emptyMap(),
    val streakDays: Int = 0
)

/**
 * UI State fuer den Calendar Screen.
 */
data class CalendarUiState(
    val isLoading: Boolean = true,
    val viewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = null,
    val calendarDays: List<CalendarDay> = emptyList(),
    val statistics: CalendarStatistics = CalendarStatistics(),
    val notesForSelectedDate: List<Note> = emptyList(),
    val showDateDetail: Boolean = false,
    val allNotes: List<Note> = emptyList()
)

// =============================================================================
// MARK: - CalendarViewModel
// =============================================================================

/**
 * ViewModel fuer den Calendar Screen.
 */
class CalendarViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    // MARK: - Private State
    
    private val _viewMode = MutableStateFlow(CalendarViewMode.MONTH)
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    private val _showDateDetail = MutableStateFlow(false)

    // MARK: - Public State
    
    val uiState: StateFlow<CalendarUiState> = combine(
        noteRepository.getAllNotes(),
        _viewMode,
        _currentMonth,
        _selectedDate,
        _showDateDetail
    ) { notes, viewMode, currentMonth, selectedDate, showDateDetail ->
        
        val calendarDays = generateCalendarDays(currentMonth, notes)
        val statistics = calculateStatistics(notes)
        val notesForDate = selectedDate?.let { date ->
            notes.filter { note ->
                note.createdAt.toLocalDate() == date ||
                note.updatedAt.toLocalDate() == date ||
                note.reminderAt?.toLocalDate() == date
            }
        } ?: emptyList()
        
        CalendarUiState(
            isLoading = false,
            viewMode = viewMode,
            currentMonth = currentMonth,
            selectedDate = selectedDate,
            calendarDays = calendarDays,
            statistics = statistics,
            notesForSelectedDate = notesForDate,
            showDateDetail = showDateDetail,
            allNotes = notes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState()
    )

    // MARK: - Actions

    /**
     * Wechselt den Ansichtsmodus.
     */
    fun setViewMode(mode: CalendarViewMode) {
        _viewMode.update { mode }
    }

    /**
     * Navigiert zum vorherigen Monat.
     */
    fun previousMonth() {
        _currentMonth.update { it.minusMonths(1) }
    }

    /**
     * Navigiert zum naechsten Monat.
     */
    fun nextMonth() {
        _currentMonth.update { it.plusMonths(1) }
    }

    /**
     * Springt zum aktuellen Monat.
     */
    fun goToToday() {
        _currentMonth.update { YearMonth.now() }
        _selectedDate.update { LocalDate.now() }
    }

    /**
     * Waehlt ein Datum aus.
     */
    fun selectDate(date: LocalDate) {
        _selectedDate.update { date }
        _showDateDetail.update { true }
    }

    /**
     * Schliesst die Tages-Detailansicht.
     */
    fun closeDateDetail() {
        _showDateDetail.update { false }
    }

    /**
     * Setzt das ausgewaehlte Datum zurueck.
     */
    fun clearSelectedDate() {
        _selectedDate.update { null }
        _showDateDetail.update { false }
    }

    // MARK: - Private Helper

    /**
     * Generiert die Kalender-Tage fuer einen Monat.
     */
    private fun generateCalendarDays(
        yearMonth: YearMonth,
        notes: List<Note>
    ): List<CalendarDay> {
        val days = mutableListOf<CalendarDay>()
        val today = LocalDate.now()
        
        // Erster Tag des Monats
        val firstDayOfMonth = yearMonth.atDay(1)
        // Wochentag des ersten Tags (1 = Montag, 7 = Sonntag)
        val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value
        
        // Tage vom vorherigen Monat hinzufuegen (fuer volles Grid)
        val daysFromPrevMonth = if (firstDayOfWeek == 1) 0 else firstDayOfWeek - 1
        val prevMonth = yearMonth.minusMonths(1)
        val lastDayOfPrevMonth = prevMonth.lengthOfMonth()
        
        for (i in (lastDayOfPrevMonth - daysFromPrevMonth + 1)..lastDayOfPrevMonth) {
            val date = prevMonth.atDay(i)
            days.add(createCalendarDay(date, notes, today, isCurrentMonth = false))
        }
        
        // Tage des aktuellen Monats
        for (i in 1..yearMonth.lengthOfMonth()) {
            val date = yearMonth.atDay(i)
            days.add(createCalendarDay(date, notes, today, isCurrentMonth = true))
        }
        
        // Tage vom naechsten Monat hinzufuegen (fuer volles Grid - 6 Wochen)
        val remainingDays = 42 - days.size // 6 Wochen * 7 Tage
        val nextMonth = yearMonth.plusMonths(1)
        
        for (i in 1..remainingDays) {
            val date = nextMonth.atDay(i)
            days.add(createCalendarDay(date, notes, today, isCurrentMonth = false))
        }
        
        return days
    }

    /**
     * Erstellt einen CalendarDay mit Notiz-Daten.
     */
    private fun createCalendarDay(
        date: LocalDate,
        notes: List<Note>,
        today: LocalDate,
        isCurrentMonth: Boolean
    ): CalendarDay {
        // Notizen die an diesem Tag erstellt wurden
        val createdNotes = notes.filter { it.createdAt.toLocalDate() == date }
        
        // Notizen die an diesem Tag aktualisiert wurden
        val updatedNotes = notes.filter { 
            it.updatedAt.toLocalDate() == date && it.createdAt.toLocalDate() != date 
        }
        
        // Deadlines an diesem Tag
        val deadlineNotes = notes.filter { it.reminderAt?.toLocalDate() == date }
        
        // Erledigte Notizen an diesem Tag
        val completedNotesOnDay = notes.filter { it.completedAt?.toLocalDate() == date }
        
        // Alle relevanten Notizen fuer diesen Tag
        val allDayNotes = (createdNotes + updatedNotes + deadlineNotes + completedNotesOnDay)
            .distinctBy { it.id }
        
        // Dominanter Mood (haeufigstes Mood)
        val dominantMood = createdNotes
            .groupBy { it.mood }
            .maxByOrNull { it.value.size }
            ?.key
        
        return CalendarDay(
            date = date,
            isCurrentMonth = isCurrentMonth,
            isToday = date == today,
            notesCreated = createdNotes.size,
            notesUpdated = updatedNotes.size,
            deadlines = deadlineNotes.size,
            completedNotes = completedNotesOnDay.size,
            dominantMood = dominantMood,
            notes = allDayNotes
        )
    }

    /**
     * Berechnet Statistiken fuer alle Notizen.
     */
    private fun calculateStatistics(notes: List<Note>): CalendarStatistics {
        val today = LocalDate.now()
        val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
        val startOfMonth = today.withDayOfMonth(1)
        
        // Notizen diese Woche
        val notesThisWeek = notes.count { 
            val createdDate = it.createdAt.toLocalDate()
            createdDate >= startOfWeek && createdDate <= today
        }
        
        // Notizen diesen Monat
        val notesThisMonth = notes.count {
            val createdDate = it.createdAt.toLocalDate()
            createdDate >= startOfMonth && createdDate <= today
        }
        
        // Erledigte Notizen
        val completedNotes = notes.count { it.isCompleted }
        
        // Offene Deadlines
        val openDeadlines = notes.count { 
            it.reminderAt != null && 
            !it.isCompleted &&
            it.reminderAt.toLocalDate() >= today
        }
        
        // Ueberfaellige Deadlines
        val overdueDeadlines = notes.count {
            it.reminderAt != null &&
            !it.isCompleted &&
            it.reminderAt.toLocalDate() < today
        }
        
        // Produktivster Wochentag
        val mostProductiveDay = notes
            .groupBy { it.createdAt.dayOfWeek }
            .maxByOrNull { it.value.size }
            ?.key
        
        // Durchschnitt Notizen pro Tag (letzte 30 Tage)
        val last30Days = notes.count {
            ChronoUnit.DAYS.between(it.createdAt.toLocalDate(), today) <= 30
        }
        val averagePerDay = last30Days / 30f
        
        // Mood-Verteilung
        val moodDistribution = notes.groupBy { it.mood }.mapValues { it.value.size }
        
        // Streak (aufeinanderfolgende Tage mit Aktivitaet)
        val streakDays = calculateStreak(notes, today)
        
        return CalendarStatistics(
            totalNotes = notes.size,
            notesThisWeek = notesThisWeek,
            notesThisMonth = notesThisMonth,
            completedNotes = completedNotes,
            openDeadlines = openDeadlines,
            overdueDeadlines = overdueDeadlines,
            mostProductiveDay = mostProductiveDay,
            averageNotesPerDay = averagePerDay,
            moodDistribution = moodDistribution,
            streakDays = streakDays
        )
    }

    /**
     * Berechnet die aktuelle Streak (aufeinanderfolgende aktive Tage).
     */
    private fun calculateStreak(notes: List<Note>, today: LocalDate): Int {
        if (notes.isEmpty()) return 0
        
        val activeDates = notes
            .map { it.createdAt.toLocalDate() }
            .toSet()
        
        var streak = 0
        var currentDate = today
        
        while (activeDates.contains(currentDate) || 
               (currentDate == today && activeDates.contains(today.minusDays(1)))) {
            if (activeDates.contains(currentDate)) {
                streak++
            }
            currentDate = currentDate.minusDays(1)
            
            // Sicherheitsabbruch
            if (streak > 365) break
        }
        
        return streak
    }

    // MARK: - Factory

    companion object {
        fun provideFactory(
            noteRepository: NoteRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalendarViewModel(noteRepository) as T
            }
        }
    }
}
