package com.macromate.app

import com.macromate.app.domain.model.FoodLogEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class FoodLogEntryTest {
    
    @Test
    fun `computed macros are calculated as weightGrams divided by 100 times per100g values`() {
        val entry = FoodLogEntry(
            id = 1,
            date = "2026-02-14",
            foodItemId = 1,
            foodName = "Chicken Breast",
            weightGrams = 200.0,
            kcalPer100g = 165.0,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6,
            sortOrder = 0
        )
        
        assertEquals(330.0, entry.effectiveKcal, 0.01)
        assertEquals(62.0, entry.effectiveProtein, 0.01)
        assertEquals(0.0, entry.effectiveCarbs, 0.01)
        assertEquals(7.2, entry.effectiveFat, 0.01)
    }
    
    @Test
    fun `override values replace computed values when present`() {
        val entry = FoodLogEntry(
            id = 1,
            date = "2026-02-14",
            foodItemId = 1,
            foodName = "Chicken Breast",
            weightGrams = 200.0,
            kcalPer100g = 165.0,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6,
            kcalOverride = 400.0,
            proteinOverride = 70.0,
            carbsOverride = 5.0,
            fatOverride = 10.0,
            sortOrder = 0
        )
        
        assertEquals(400.0, entry.effectiveKcal, 0.01)
        assertEquals(70.0, entry.effectiveProtein, 0.01)
        assertEquals(5.0, entry.effectiveCarbs, 0.01)
        assertEquals(10.0, entry.effectiveFat, 0.01)
    }
    
    @Test
    fun `hasOverrides returns true when any override is present`() {
        val entryWithOverride = FoodLogEntry(
            id = 1,
            date = "2026-02-14",
            foodItemId = 1,
            foodName = "Test",
            weightGrams = 100.0,
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 10.0,
            fatPer100g = 5.0,
            kcalOverride = 150.0,
            sortOrder = 0
        )
        
        val entryWithoutOverride = FoodLogEntry(
            id = 2,
            date = "2026-02-14",
            foodItemId = 1,
            foodName = "Test",
            weightGrams = 100.0,
            kcalPer100g = 100.0,
            proteinPer100g = 10.0,
            carbsPer100g = 10.0,
            fatPer100g = 5.0,
            sortOrder = 0
        )
        
        assertEquals(true, entryWithOverride.hasOverrides)
        assertEquals(false, entryWithoutOverride.hasOverrides)
    }
}