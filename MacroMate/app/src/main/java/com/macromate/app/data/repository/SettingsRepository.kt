package com.macromate.app.data.repository

import com.macromate.app.data.db.dao.DailyTargetDao
import com.macromate.app.data.db.dao.FoodItemDao
import com.macromate.app.data.db.entity.DailyTargetEntity
import com.macromate.app.domain.model.DailyTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    private val dailyTargetDao: DailyTargetDao,
    private val foodItemDao: FoodItemDao
) {
    
    fun getDailyTarget(): Flow<DailyTarget> {
        return dailyTargetDao.getTarget().map { entity ->
            entity?.toDomain() ?: DailyTarget()
        }
    }
    
    suspend fun getDailyTargetOnce(): DailyTarget {
        return dailyTargetDao.getTargetOnce()?.toDomain() ?: DailyTarget()
    }
    
    suspend fun saveDailyTarget(target: DailyTarget) {
        dailyTargetDao.upsert(target.toEntity())
    }
    
    fun getAllCategories(): Flow<List<String>> {
        return foodItemDao.getAllCategories()
    }
    
    private fun DailyTargetEntity.toDomain(): DailyTarget {
        return DailyTarget(
            kcal = kcal,
            protein = protein,
            carbs = carbs,
            fat = fat
        )
    }
    
    private fun DailyTarget.toEntity(): DailyTargetEntity {
        return DailyTargetEntity(
            id = 1,
            kcal = kcal,
            protein = protein,
            carbs = carbs,
            fat = fat
        )
    }
}