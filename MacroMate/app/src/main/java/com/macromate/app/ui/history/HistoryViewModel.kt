package com.macromate.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.data.repository.FoodLogRepository
import com.macromate.app.data.repository.SettingsRepository
import com.macromate.app.domain.model.DailySummary
import com.macromate.app.domain.model.DailyTarget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val foodLogRepository: FoodLogRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()
    
    private val dailyTarget: StateFlow<DailyTarget> = settingsRepository.getDailyTarget()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyTarget())
    
    val daysWithEntries: StateFlow<Map<LocalDate, DailySummary>> = combine(
        _currentMonth,
        dailyTarget
    ) { month, target ->
        Pair(month, target)
    }.flatMapLatest { (month, target) ->
        val startDate = month.atDay(1).format(dateFormatter)
        val endDate = month.atEndOfMonth().format(dateFormatter)
        
        foodLogRepository.getEntriesForDateRange(startDate, endDate).map { entries ->
            entries.groupBy { it.date }.map { (date, dayEntries) ->
                val localDate = LocalDate.parse(date, dateFormatter)
                val summary = foodLogRepository.calculateDailySummary(dayEntries, date, target)
                localDate to summary
            }.toMap()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    
    fun navigateMonth(offset: Int) {
        _currentMonth.value = _currentMonth.value.plusMonths(offset.toLong())
    }
    
    class Factory(private val database: MacroMateDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val foodLogRepository = FoodLogRepository(database.foodLogEntryDao())
            val settingsRepository = SettingsRepository(database.dailyTargetDao(), database.foodItemDao())
            return HistoryViewModel(foodLogRepository, settingsRepository) as T
        }
    }
}