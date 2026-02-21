package com.macromate.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.data.db.dao.FoodItemDao
import com.macromate.app.data.db.entity.FoodItemEntity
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
class FoodItemDaoTest {
    
    private lateinit var database: MacroMateDatabase
    private lateinit var foodItemDao: FoodItemDao
    
    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            MacroMateDatabase::class.java
        ).allowMainThreadQueries().build()
        
        foodItemDao = database.foodItemDao()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertingAFoodItemAndRetrievingItReturnsMatchingData() = runBlocking {
        val food = FoodItemEntity(
            name = "Test Food",
            category = "Test",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 20.0,
            fatPer100g = 5.0
        )
        
        val id = foodItemDao.insert(food)
        val retrieved = foodItemDao.getById(id)
        
        assertEquals("Test Food", retrieved?.name)
        assertEquals("Test", retrieved?.category)
        assertEquals(100.0, retrieved?.kcalPer100g)
    }
    
    @Test
    fun searchingByNameWithPartialMatchReturnsMatchingItems() = runBlocking {
        foodItemDao.insert(FoodItemEntity(
            name = "Chicken Breast",
            category = "Protein",
            kcalPer100g = 165.0,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6
        ))
        
        foodItemDao.insert(FoodItemEntity(
            name = "Chicken Thigh",
            category = "Protein",
            kcalPer100g = 209.0,
            proteinPer100g = 26.0,
            carbsPer100g = 0.0,
            fatPer100g = 10.9
        ))
        
        foodItemDao.insert(FoodItemEntity(
            name = "Salmon",
            category = "Protein",
            kcalPer100g = 208.0,
            proteinPer100g = 20.0,
            carbsPer100g = 0.0,
            fatPer100g = 13.0
        ))
        
        val results = foodItemDao.searchByName("Chicken").first()
        
        assertEquals(2, results.size)
        assertTrue(results.all { it.name.contains("Chicken") })
    }
    
    @Test
    fun getAllCategoriesReturnsDistinctCategoryListFromAllFoodItems() = runBlocking {
        foodItemDao.insert(FoodItemEntity(
            name = "Food 1",
            category = "Protein",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 5.0,
            fatPer100g = 5.0
        ))
        
        foodItemDao.insert(FoodItemEntity(
            name = "Food 2",
            category = "Dairy",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 5.0,
            fatPer100g = 5.0
        ))
        
        foodItemDao.insert(FoodItemEntity(
            name = "Food 3",
            category = "Protein",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 5.0,
            fatPer100g = 5.0
        ))
        
        val categories = foodItemDao.getAllCategories().first()
        
        assertEquals(2, categories.size)
        assertTrue(categories.contains("Protein"))
        assertTrue(categories.contains("Dairy"))
    }
    
    @Test
    fun deletingAFoodItemRemovesItFromTheDatabase() = runBlocking {
        val food = FoodItemEntity(
            name = "To Delete",
            category = "Test",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 5.0,
            fatPer100g = 5.0
        )
        
        val id = foodItemDao.insert(food)
        val inserted = foodItemDao.getById(id)!!
        
        foodItemDao.delete(inserted)
        
        val deleted = foodItemDao.getById(id)
        assertNull(deleted)
    }
    
    @Test
    fun updatingAFoodItemPersistsTheNewValues() = runBlocking {
        val food = FoodItemEntity(
            name = "Original Name",
            category = "Test",
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 5.0,
            fatPer100g = 5.0
        )
        
        val id = foodItemDao.insert(food)
        val inserted = foodItemDao.getById(id)!!
        
        val updated = inserted.copy(name = "Updated Name", kcalPer100g = 200.0)
        foodItemDao.update(updated)
        
        val retrieved = foodItemDao.getById(id)
        assertEquals("Updated Name", retrieved?.name)
        assertEquals(200.0, retrieved?.kcalPer100g)
    }
}