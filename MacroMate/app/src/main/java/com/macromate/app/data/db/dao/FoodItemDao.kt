package com.macromate.app.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.macromate.app.data.db.entity.FoodItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {
    
    @Query("SELECT * FROM food_items ORDER BY category, name")
    fun getAll(): Flow<List<FoodItemEntity>>
    
    @Query("SELECT * FROM food_items WHERE category = :category ORDER BY name")
    fun getByCategory(category: String): Flow<List<FoodItemEntity>>
    
    @Query("SELECT * FROM food_items WHERE name LIKE '%' || :query || '%' ORDER BY name")
    fun searchByName(query: String): Flow<List<FoodItemEntity>>
    
    @Query("SELECT * FROM food_items WHERE id = :id")
    suspend fun getById(id: Long): FoodItemEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoodItemEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FoodItemEntity>)
    
    @Update
    suspend fun update(item: FoodItemEntity)
    
    @Delete
    suspend fun delete(item: FoodItemEntity)
    
    @Query("SELECT DISTINCT category FROM food_items ORDER BY category")
    fun getAllCategories(): Flow<List<String>>
    
    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getCount(): Int
}