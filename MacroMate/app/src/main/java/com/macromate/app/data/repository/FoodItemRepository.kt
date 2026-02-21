package com.macromate.app.data.repository

import com.macromate.app.data.db.dao.FoodItemDao
import com.macromate.app.data.db.entity.FoodItemEntity
import com.macromate.app.domain.model.FoodItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FoodItemRepository(private val foodItemDao: FoodItemDao) {
    
    fun getAll(): Flow<List<FoodItem>> {
        return foodItemDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getByCategory(category: String): Flow<List<FoodItem>> {
        return foodItemDao.getByCategory(category).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun searchByName(query: String): Flow<List<FoodItem>> {
        return foodItemDao.searchByName(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getAllCategories(): Flow<List<String>> {
        return foodItemDao.getAllCategories()
    }
    
    suspend fun getById(id: Long): FoodItem? {
        return foodItemDao.getById(id)?.toDomain()
    }
    
    suspend fun insert(item: FoodItem): Long {
        return foodItemDao.insert(item.toEntity())
    }
    
    suspend fun update(item: FoodItem) {
        foodItemDao.update(item.toEntity())
    }
    
    suspend fun delete(item: FoodItem) {
        foodItemDao.delete(item.toEntity())
    }
    
    suspend fun duplicate(item: FoodItem): Long {
        val newItem = item.copy(
            id = 0,
            name = "${item.name} (copy)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return insert(newItem)
    }
    
    private fun FoodItemEntity.toDomain(): FoodItem {
        return FoodItem(
            id = id,
            name = name,
            category = category,
            kcalPer100g = kcalPer100g,
            proteinPer100g = proteinPer100g,
            carbsPer100g = carbsPer100g,
            fatPer100g = fatPer100g,
            notes = notes,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
    
    private fun FoodItem.toEntity(): FoodItemEntity {
        return FoodItemEntity(
            id = id,
            name = name,
            category = category,
            kcalPer100g = kcalPer100g,
            proteinPer100g = proteinPer100g,
            carbsPer100g = carbsPer100g,
            fatPer100g = fatPer100g,
            notes = notes,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}