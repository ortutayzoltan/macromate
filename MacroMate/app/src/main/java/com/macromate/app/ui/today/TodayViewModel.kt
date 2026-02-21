package com.macromate.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.data.repository.FoodItemRepository
import com.macromate.app.data.repository.FoodLogRepository
import com.macromate.app.data.repository.SettingsRepository
import com.macromate.app.domain.model.DailySummary
import com.macromate.app.domain.model.DailyTarget
import com.macromate.app.domain.model.FoodItem
import com.macromate.app.domain.model.FoodLogEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val foodLogRepository: FoodLogRepository,
    private val foodItemRepository: FoodItemRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    val entries: StateFlow<List<FoodLogEntry>> = _selectedDate
        .flatMapLatest { date ->
            foodLogRepository.getEntriesForDate(date.format(dateFormatter))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val dailyTarget: StateFlow<DailyTarget> = settingsRepository.getDailyTarget()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyTarget())
    
    val dailySummary: StateFlow<DailySummary> = combine(
        entries,
        dailyTarget,
        _selectedDate
    ) { entriesList, target, date ->
        foodLogRepository.calculateDailySummary(entriesList, date.format(dateFormatter), target)
    }.stateIn(
        viewModelScope, 
        SharingStarted.WhileSubscribed(5000), 
        DailySummary.empty(LocalDate.now().format(dateFormatter))
    )
    
    val allFoods: StateFlow<List<FoodItem>> = foodItemRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val filteredFoods: StateFlow<List<FoodItem>> = combine(
        allFoods,
        _searchQuery
    ) { foods, query ->
        if (query.isBlank()) {
            foods
        } else {
            foods.filter { it.name.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    fun navigateDate(offset: Int) {
        _selectedDate.value = _selectedDate.value.plusDays(offset.toLong())
    }
    
    fun setDate(date: LocalDate) {
        _selectedDate.value = date
    }
    
    fun setDateFromString(dateString: String) {
        try {
            _selectedDate.value = LocalDate.parse(dateString, dateFormatter)
        } catch (e: Exception) {
            // Keep current date if parsing fails
        }
    }
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun addEntry(foodItem: FoodItem, weightGrams: Double) {
        viewModelScope.launch {
            val date = _selectedDate.value.format(dateFormatter)
            val maxSortOrder = foodLogRepository.getMaxSortOrderForDate(date)
            
            val entry = FoodLogEntry(
                date = date,
                foodItemId = foodItem.id,
                foodName = foodItem.name,
                weightGrams = weightGrams,
                kcalPer100g = foodItem.kcalPer100g,
                proteinPer100g = foodItem.proteinPer100g,
                carbsPer100g = foodItem.carbsPer100g,
                fatPer100g = foodItem.fatPer100g,
                sortOrder = maxSortOrder + 1
            )
            
            foodLogRepository.insert(entry)
        }
    }
    
    fun updateEntry(entry: FoodLogEntry) {
        viewModelScope.launch {
            foodLogRepository.update(entry)
        }
    }
    
    fun deleteEntry(entry: FoodLogEntry) {
        viewModelScope.launch {
            foodLogRepository.delete(entry)
        }
    }
    
    fun copyEntry(entry: FoodLogEntry) {
        viewModelScope.launch {
            val date = _selectedDate.value.format(dateFormatter)
            foodLogRepository.copyEntryToDate(entry, date)
        }
    }
    
    fun copyPreviousDay() {
        viewModelScope.launch {
            val currentDate = _selectedDate.value
            var searchDate = currentDate.minusDays(1)
            val minSearchDate = currentDate.minusDays(30) // Search up to 30 days back
            
            while (searchDate.isAfter(minSearchDate) || searchDate.isEqual(minSearchDate)) {
                val entries = foodLogRepository.getEntriesForDateOnce(searchDate.format(dateFormatter))
                if (entries.isNotEmpty()) {
                    foodLogRepository.copyDayEntries(
                        searchDate.format(dateFormatter),
                        currentDate.format(dateFormatter)
                    )
                    return@launch
                }
                searchDate = searchDate.minusDays(1)
            }
        }
    }
    
    fun reorderEntries(reorderedEntries: List<FoodLogEntry>) {
        viewModelScope.launch {
            foodLogRepository.reorderEntries(reorderedEntries)
        }
    }
    
    fun getDateLabel(): String {
        val today = LocalDate.now()
        val selected = _selectedDate.value
        
        return when {
            selected == today -> "TODAY"
            selected == today.minusDays(1) -> "YESTERDAY"
            selected == today.plusDays(1) -> "TOMORROW"
            else -> selected.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
        }
    }
    
    class Factory(private val database: MacroMateDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val foodLogRepository = FoodLogRepository(database.foodLogEntryDao())
            val foodItemRepository = FoodItemRepository(database.foodItemDao())
            val settingsRepository = SettingsRepository(database.dailyTargetDao(), database.foodItemDao())
            return TodayViewModel(foodLogRepository, foodItemRepository, settingsRepository) as T
        }
    }
}