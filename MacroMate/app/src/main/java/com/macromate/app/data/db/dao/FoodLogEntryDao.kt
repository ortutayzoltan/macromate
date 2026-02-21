package com.macromate.app.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.macromate.app.data.db.entity.FoodLogEntryEntity
import com.macromate.app.data.db.entity.FoodLogEntryWithFood
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogEntryDao {
    
    @Transaction
    @Query("SELECT * FROM food_log_entries WHERE date = :date ORDER BY sortOrder")
    fun getEntriesForDate(date: String): Flow<List<FoodLogEntryWithFood>>
    
    @Transaction
    @Query("SELECT * FROM food_log_entries WHERE date >= :startDate AND date <= :endDate ORDER BY date, sortOrder")
    fun getEntriesForDateRange(startDate: String, endDate: String): Flow<List<FoodLogEntryWithFood>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FoodLogEntryEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<FoodLogEntryEntity>)
    
    @Update
    suspend fun update(entry: FoodLogEntryEntity)
    
    @Delete
    suspend fun delete(entry: FoodLogEntryEntity)
    
    @Query("SELECT MAX(sortOrder) FROM food_log_entries WHERE date = :date")
    suspend fun getMaxSortOrderForDate(date: String): Int?
    
    @Update
    suspend fun updateAll(entries: List<FoodLogEntryEntity>)
    
    @Query("SELECT DISTINCT date FROM food_log_entries WHERE date >= :startDate AND date <= :endDate ORDER BY date")
    fun getDatesWithEntries(startDate: String, endDate: String): Flow<List<String>>
    
    @Transaction
    @Query("SELECT * FROM food_log_entries WHERE date = :date ORDER BY sortOrder")
    suspend fun getEntriesForDateOnce(date: String): List<FoodLogEntryWithFood>
    
    @Query("SELECT * FROM food_log_entries WHERE id = :id")
    suspend fun getById(id: Long): FoodLogEntryEntity?
}