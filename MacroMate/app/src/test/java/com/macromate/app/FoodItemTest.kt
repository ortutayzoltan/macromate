package com.macromate.app

import com.macromate.app.domain.model.FoodItem
import org.junit.Assert.assertEquals
import org.junit.Test

class FoodItemTest {
    
    @Test
    fun `calculateKcal computes correctly based on weight`() {
        val food = FoodItem(
            id = 1,
            name = "Chicken Breast",
            category = "Protein",
            kcalPer100g = 165.0,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6
        )
        
        assertEquals(82.5, food.calculateKcal(50.0), 0.01)
        assertEquals(165.0, food.calculateKcal(100.0), 0.01)
        assertEquals(330.0, food.calculateKcal(200.0), 0.01)
    }
    
    @Test
    fun `calculateProtein computes correctly based on weight`() {
        val food = FoodItem(
            id = 1,
            name = "Chicken Breast",
            category = "Protein",
            kcalPer100g = 165.0,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6
        )
        
        assertEquals(15.5, food.calculateProtein(50.0), 0.01)
        assertEquals(31.0, food.calculateProtein(100.0), 0.01)
        assertEquals(62.0, food.calculateProtein(200.0), 0.01)
    }
    
    @Test
    fun `calculateCarbs computes correctly based on weight`() {
        val food = FoodItem(
            id = 1,
            name = "White Rice",
            category = "Grains",
            kcalPer100g = 130.0,
            proteinPer100g = 2.7,
            carbsPer100g = 28.0,
            fatPer100g = 0.3
        )
        
        assertEquals(14.0, food.calculateCarbs(50.0), 0.01)
        assertEquals(28.0, food.calculateCarbs(100.0), 0.01)
        assertEquals(56.0, food.calculateCarbs(200.0), 0.01)
    }
    
    @Test
    fun `calculateFat computes correctly based on weight`() {
        val food = FoodItem(
            id = 1,
            name = "Peanut Butter",
            category = "Snacks",
            kcalPer100g = 588.0,
            proteinPer100g = 25.0,
            carbsPer100g = 20.0,
            fatPer100g = 50.0
        )
        
        assertEquals(25.0, food.calculateFat(50.0), 0.01)
        assertEquals(50.0, food.calculateFat(100.0), 0.01)
        assertEquals(100.0, food.calculateFat(200.0), 0.01)
    }
}