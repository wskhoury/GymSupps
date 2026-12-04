package com.gymsupps.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymsupps.app.GymSuppsApplication
import com.gymsupps.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as GymSuppsApplication).repository

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth

    val workoutDates: StateFlow<List<String>> = repository.getAllWorkoutDates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun goToToday() {
        _currentMonth.value = YearMonth.now()
    }

    /**
     * Returns a list of 42 days (6 weeks) for the calendar grid.
     * Null means empty cell (padding).
     * Starts on Monday.
     */
    fun getDaysForMonth(yearMonth: YearMonth): List<LocalDate?> {
        val firstOfMonth = yearMonth.atDay(1)
        val daysInMonth = yearMonth.lengthOfMonth()

        // Day of week: Monday = 1 ... Sunday = 7
        val firstDayOfWeek = firstOfMonth.dayOfWeek.value // 1=Mon ... 7=Sun
        val startOffset = firstDayOfWeek - 1

        val result = mutableListOf<LocalDate?>()

        // Previous month padding
        val prevMonth = yearMonth.minusMonths(1)
        val daysInPrev = prevMonth.lengthOfMonth()
        for (i in startOffset downTo 1) {
            result.add(prevMonth.atDay(daysInPrev - i + 1))
        }

        // Current month
        for (day in 1..daysInMonth) {
            result.add(yearMonth.atDay(day))
        }

        // Next month padding to fill 6 rows (42 cells)
        val remaining = 42 - result.size
        val nextMonth = yearMonth.plusMonths(1)
        for (day in 1..remaining) {
            result.add(nextMonth.atDay(day))
        }

        return result
    }
}
