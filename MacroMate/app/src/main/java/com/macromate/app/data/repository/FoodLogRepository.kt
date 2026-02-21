package com.macromate.app.data.repository

import com.macromate.app.data.db.dao.FoodLogEntryDao
import com.macromate.app.data.db.entity.FoodLogEntryEntity
import com.macromate.app.data.db.entity.FoodLogEntryWithFood
import com.macromate.app.domain.model.DailySummary
import com.macromate.app.domain.model.DailyTarget
import com.macromate.app.domain.model.FoodLogEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FoodLogRepository(private val foodLogEntryDao: FoodLogEntryDao) {
    
    fun getEntriesForDate(date: String): Flow<List<FoodLogEntry>> {
        return foodLogEntryDao.getEntriesForDate(date).map { entries ->
            entries.map { it.toDomain() }
        }
    }
    
    fun getEntriesForDateRange(startDate: String, endDate: String): Flow<List<FoodLogEntry>> {
        return foodLogEntryDao.getEntriesForDateRange(startDate, endDate).map { entries ->
            entries.map { it.toDomain() }
        }
    }
    
    fun getDatesWithEntries(startDate: String, endDate: String): Flow<List<String>> {
        return foodLogEntryDao.getDatesWithEntries(startDate, endDate)
    }
    
    suspend fun insert(entry: FoodLogEntry): Long {
        return foodLogEntryDao.insert(entry.toEntity())
    }
    
    suspend fun update(entry: FoodLogEntry) {
        foodLogEntryDao.update(entry.toEntity())
    }
    
    suspend fun delete(entry: FoodLogEntry) {
        val entity = foodLogEntryDao.getById(entry.id)
        if (entity != null) {
            foodLogEntryDao.delete(entity)
        }
    }
    
    suspend fun getMaxSortOrderForDate(date: String): Int {
        return foodLogEntryDao.getMaxSortOrderForDate(date) ?: -1
    }
    
    suspend fun copyEntryToDate(entry: FoodLogEntry, targetDate: String): Long {
        val maxSortOrder = getMaxSortOrderForDate(targetDate)
        val newEntry = entry.copy(
            id = 0,
            date = targetDate,
            sortOrder = maxSortOrder + 1,
            createdAt = System.currentTimeMillis()
        )
        return insert(newEntry)
    }
    
    suspend fun copyDayEntries(fromDate: String, toDate: String) {
        val entries = foodLogEntryDao.getEntriesForDateOnce(fromDate)
        var sortOrder = getMaxSortOrderForDate(toDate) + 1
        
        val newEntries = entries.map { entryWithFood ->
            entryWithFood.entry.copy(
                id = 0,
                date = toDate,
                sortOrder = sortOrder++,
                createdAt = System.currentTimeMillis()
            )
        }
        
        foodLogEntryDao.insertAll(newEntries)
    }
    
    suspend fun reorderEntries(entries: List<FoodLogEntry>) {
        val entities = entries.mapIndexed { index, entry ->
            entry.toEntity().copy(sortOrder = index)
        }
        foodLogEntryDao.updateAll(entities)
    }
    
    suspend fun getEntriesForDateOnce(date: String): List<FoodLogEntry> {
        return foodLogEntryDao.getEntriesForDateOnce(date).map { it.toDomain() }
    }
    
    fun calculateDailySummary(entries: List<FoodLogEntry>, date: String, target: DailyTarget): DailySummary {
        return DailySummary(
            date = date,
            totalKcal = entries.sumOf { it.effectiveKcal },
            totalProtein = entries.sumOf { it.effectiveProtein },
            totalCarbs = entries.sumOf { it.effectiveCarbs },
            totalFat = entries.sumOf { it.effectiveFat },
            target = target
        )
    }
    
    private fun FoodLogEntryWithFood.toDomain(): FoodLogEntry {
        return FoodLogEntry(
            id = entry.id,
            date = entry.date,
            foodItemId = entry.foodItemId,
            foodName = entry.foodName,
            weightGrams = entry.weightGrams,
            kcalPer100g = foodItem?.kcalPer100g ?: 0.0,
            proteinPer100g = foodItem?.proteinPer100g ?: 0.0,
            carbsPer100g = foodItem?.carbsPer100g ?: 0.0,
            fatPer100g = foodItem?.fatPer100g ?: 0.0,
            kcalOverride = entry.kcalOverride,
            proteinOverride = entry.proteinOverride,
            carbsOverride = entry.carbsOverride,
            fatOverride = entry.fatOverride,
            sortOrder = entry.sortOrder,
            createdAt = entry.createdAt
        )
    }
    
    private fun FoodLogEntry.toEntity(): FoodLogEntryEntity {
        return FoodLogEntryEntity(
            id = id,
            date = date,
            foodItemId = foodItemId,
            foodName = foodName,
            weightGrams = weightGrams,
            kcalOverride = kcalOverride,
            proteinOverride = proteinOverride,
            carbsOverride = carbsOverride,
            fatOverride = fatOverride,
            sortOrder = sortOrder,
            createdAt = createdAt
        )
    }
}