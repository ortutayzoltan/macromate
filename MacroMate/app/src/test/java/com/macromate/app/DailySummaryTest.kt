package com.macromate.app

import com.macromate.app.domain.model.DailySummary
import com.macromate.app.domain.model.DailyTarget
import org.junit.Assert.assertEquals
import org.junit.Test

class DailySummaryTest {
    
    @Test
    fun `kcalProgress calculates correctly`() {
        val summary = DailySummary(
            date = "2026-02-14",
            totalKcal = 1500.0,
            totalProtein = 100.0,
            totalCarbs = 200.0,
            totalFat = 50.0,
            target = DailyTarget(kcal = 2000.0, protein = 150.0, carbs = 250.0, fat = 65.0)
        )
        
        assertEquals(0.75f, summary.kcalProgress, 0.01f)
    }
    
    @Test
    fun `progress is capped at 2f`() {
        val summary = DailySummary(
            date = "2026-02-14",
            totalKcal = 5000.0,
            totalProtein = 400.0,
            totalCarbs = 600.0,
            totalFat = 200.0,
            target = DailyTarget(kcal = 2000.0, protein = 150.0, carbs = 250.0, fat = 65.0)
        )
        
        assertEquals(2.0f, summary.kcalProgress, 0.01f)
        assertEquals(2.0f, summary.proteinProgress, 0.01f)
    }
    
    @Test
    fun `empty summary creates default values`() {
        val target = DailyTarget(kcal = 2000.0, protein = 150.0, carbs = 250.0, fat = 65.0)
        val summary = DailySummary.empty("2026-02-14", target)
        
        assertEquals(0.0, summary.totalKcal, 0.01)
        assertEquals(0.0, summary.totalProtein, 0.01)
        assertEquals(0.0, summary.totalCarbs, 0.01)
        assertEquals(0.0, summary.totalFat, 0.01)
        assertEquals("2026-02-14", summary.date)
    }
}