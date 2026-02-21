package com.macromate.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.data.db.dao.FoodItemDao
import com.macromate.app.data.db.dao.FoodLogEntryDao
import com.macromate.app.data.db.entity.FoodItemEntity
import com.macromate.app.data.db.entity.FoodLogEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FoodLogEntryDaoTest {
    
    private lateinit var database: MacroMateDatabase
    private lateinit var foodItemDao: FoodItemDao
    private lateinit var foodLogEntryDao: FoodLogEntryDao
    
    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            MacroMateDatabase::class.java
        ).allowMainThreadQueries().build()
        
        foodItemDao = database.foodItemDao()
        foodLogEntryDao = database.foodLogEntryDao()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertingAnEntryAndQueryingByDateReturnsItWithJoinedFoodData() = runBlocking {
        val foodId = foodItemDao.insert(FoodItemEntity(
            name = "Chicken Breast",
            category = "Protein",
            kcalPer100g = 165.0,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6
        ))
        
        foodLogEntryDao.insert(FoodLogEntryEntity(
            date = "2026-02-14",
            foodItemId = foodId,
            foodName = "Chicken Breast",
            weightGrams = 200.0,
            sortOrder = 0
        ))
        
        val entries = foodLogEntryDao.getEntriesForDate("2026-02-14").first()
        
        assertEquals(1, entries.size)
        assertEquals("Chicken Breast", entries[0].entry.foodName)
        assertEquals(200.0, entries[0].entry.weightGrams, 0.01)
        assertEquals(165.0, entries[0].foodItem?.kcalPer100g)
    }
    
    @Test
    fun getMaxSortOrderForDateReturnsNullForADateWithNoEntries() = runBlocking {
        val maxSortOrder = foodLogEntryDao.getMaxSortOrderForDate("2026-02-14")
        assertNull(maxSortOrder)
    }
    
    @Test
    fun getMaxSortOrderForDateReturnsTheHighestSortOrderForADateWithEntries() = runBlocking {
        val foodId = foodItemDao.insert(FoodItemEntity(
            name = "Test Food",
            category = "Test",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 5.0,
            fatPer100g = 5.0
        ))
        
        foodLogEntryDao.insert(FoodLogEntryEntity(
            date = "2026-02-14",
            foodItemId = foodId,
            foodName = "Test Food",
            weightGrams = 100.0,
            sortOrder = 0
        ))
        
        foodLogEntryDao.insert(FoodLogEntryEntity(
            date = "2026-02-14",
            foodItemId = foodId,
            foodName = "Test Food",
            weightGrams = 150.0,
            sortOrder = 1
        ))
        
        foodLogEntryDao.insert(FoodLogEntryEntity(
            date = "2026-02-14",
            foodItemId = foodId,
            foodName = "Test Food",
            weightGrams = 200.0,
            sortOrder = 5
        ))
        
        val maxSortOrder = foodLogEntryDao.getMaxSortOrderForDate("2026-02-14")
        assertEquals(5, maxSortOrder)
    }
    
    @Test
    fun getDatesWithEntriesReturnsOnlyDatesThatHaveLogEntriesInTheGivenRange() = runBlocking {
        val foodId = foodItemDao.insert(FoodItemEntity(
            name = "Test Food",
            category = "Test",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 5.0,
            fatPer100g = 5.0
        ))
        
        foodLogEntryDao.insert(FoodLogEntryEntity(
            date = "2026-02-10",
            foodItemId = foodId,
            foodName = "Test Food",
            weightGrams = 100.0,
            sortOrder = 0
        ))
        
        foodLogEntryDao.insert(FoodLogEntryEntity(
            date = "2026-02-14",
            foodItemId = foodId,
            foodName = "Test Food",
            weightGrams = 100.0,
            sortOrder = 0
        ))
        
        foodLogEntryDao.insert(FoodLogEntryEntity(
            date = "2026-02-20",
            foodItemId = foodId,
            foodName = "Test Food",
            weightGrams = 100.0,
            sortOrder = 0
        ))
        
        val dates = foodLogEntryDao.getDatesWithEntries("2026-02-01", "2026-02-28").first()
        
        assertEquals(3, dates.size)
        assertTrue(dates.contains("2026-02-10"))
        assertTrue(dates.contains("2026-02-14"))
        assertTrue(dates.contains("2026-02-20"))
    }
}