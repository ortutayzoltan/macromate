package com.macromate.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.data.repository.FoodItemRepository
import com.macromate.app.data.repository.FoodLogRepository
import com.macromate.app.data.repository.SettingsRepository
import com.macromate.app.domain.model.DailyTarget
import com.macromate.app.domain.model.FoodItem
import com.macromate.app.domain.model.FoodLogEntry
import com.macromate.app.export.CsvExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val foodItemRepository: FoodItemRepository,
    private val foodLogRepository: FoodLogRepository
) : ViewModel() {
    
    val dailyTarget: StateFlow<DailyTarget> = settingsRepository.getDailyTarget()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyTarget())
    
    val categories: StateFlow<List<String>> = settingsRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val _exportStatus = MutableStateFlow<ExportStatus>(ExportStatus.Idle)
    val exportStatus: StateFlow<ExportStatus> = _exportStatus.asStateFlow()
    
    private val _importResult = MutableStateFlow<ImportResult?>(null)
    val importResult: StateFlow<ImportResult?> = _importResult.asStateFlow()
    
    fun saveDailyTarget(target: DailyTarget) {
        viewModelScope.launch {
            settingsRepository.saveDailyTarget(target)
        }
    }
    
    fun exportFoodLog(context: Context) {
        viewModelScope.launch {
            try {
                _exportStatus.value = ExportStatus.Loading
                
                val entries = foodLogRepository.getEntriesForDateRange(
                    "1970-01-01",
                    "2100-12-31"
                ).first()
                
                val file = CsvExporter.exportFoodLog(context, entries)
                CsvExporter.shareFile(context, file)
                
                _exportStatus.value = ExportStatus.Success("Food log exported")
            } catch (e: Exception) {
                _exportStatus.value = ExportStatus.Error(e.message ?: "Export failed")
            }
        }
    }
    
    fun exportFoodDictionary(context: Context) {
        viewModelScope.launch {
            try {
                _exportStatus.value = ExportStatus.Loading
                
                val foods = foodItemRepository.getAll().first()
                val file = CsvExporter.exportFoodDictionary(context, foods)
                CsvExporter.shareFile(context, file)
                
                _exportStatus.value = ExportStatus.Success("Dictionary exported")
            } catch (e: Exception) {
                _exportStatus.value = ExportStatus.Error(e.message ?: "Export failed")
            }
        }
    }
    
    fun importFoodDictionary(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val foods = CsvExporter.parseFoodDictionaryCsv(context, uri)
                
                if (foods.isEmpty()) {
                    _importResult.value = ImportResult(0, "No valid foods found in file")
                    return@launch
                }
                
                val existingFoods = foodItemRepository.getAll().first()
                val existingNames = existingFoods.map { it.name.lowercase() }.toSet()
                
                var importedCount = 0
                foods.forEach { food ->
                    val finalName = if (food.name.lowercase() in existingNames) {
                        "${food.name} (imported)"
                    } else {
                        food.name
                    }
                    
                    foodItemRepository.insert(food.copy(name = finalName))
                    importedCount++
                }
                
                _importResult.value = ImportResult(importedCount, "Imported $importedCount foods")
            } catch (e: Exception) {
                _importResult.value = ImportResult(0, "Import failed: ${e.message}")
            }
        }
    }
    
    fun clearExportStatus() {
        _exportStatus.value = ExportStatus.Idle
    }
    
    fun clearImportResult() {
        _importResult.value = null
    }
    
    sealed class ExportStatus {
        data object Idle : ExportStatus()
        data object Loading : ExportStatus()
        data class Success(val message: String) : ExportStatus()
        data class Error(val message: String) : ExportStatus()
    }
    
    data class ImportResult(
        val count: Int,
        val message: String
    )
    
    class Factory(private val database: MacroMateDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val settingsRepository = SettingsRepository(database.dailyTargetDao(), database.foodItemDao())
            val foodItemRepository = FoodItemRepository(database.foodItemDao())
            val foodLogRepository = FoodLogRepository(database.foodLogEntryDao())
            return SettingsViewModel(settingsRepository, foodItemRepository, foodLogRepository) as T
        }
    }
}