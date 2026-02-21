package com.macromate.app.ui.dictionary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.data.repository.FoodItemRepository
import com.macromate.app.domain.model.FoodItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DictionaryViewModel(
    private val foodItemRepository: FoodItemRepository
) : ViewModel() {
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    val categories: StateFlow<List<String>> = foodItemRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val allFoods: StateFlow<List<FoodItem>> = foodItemRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val groupedFoods: StateFlow<Map<String, List<FoodItem>>> = combine(
        allFoods,
        _searchQuery
    ) { foods, query ->
        val filteredFoods = if (query.isBlank()) {
            foods
        } else {
            foods.filter { it.name.contains(query, ignoreCase = true) }
        }
        filteredFoods.groupBy { it.category }.toSortedMap()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun addFood(food: FoodItem) {
        viewModelScope.launch {
            foodItemRepository.insert(food)
        }
    }
    
    fun updateFood(food: FoodItem) {
        viewModelScope.launch {
            foodItemRepository.update(food.copy(updatedAt = System.currentTimeMillis()))
        }
    }
    
    fun deleteFood(food: FoodItem) {
        viewModelScope.launch {
            foodItemRepository.delete(food)
        }
    }
    
    fun duplicateFood(food: FoodItem) {
        viewModelScope.launch {
            foodItemRepository.duplicate(food)
        }
    }
    
    class Factory(private val database: MacroMateDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val foodItemRepository = FoodItemRepository(database.foodItemDao())
            return DictionaryViewModel(foodItemRepository) as T
        }
    }
}