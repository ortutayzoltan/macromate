package com.macromate.app.domain.model

data class DailySummary(
    val date: String,
    val totalKcal: Double,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double,
    val target: DailyTarget
) {
    val kcalProgress: Float
        get() = if (target.kcal > 0) (totalKcal / target.kcal).toFloat().coerceIn(0f, 2f) else 0f
    
    val proteinProgress: Float
        get() = if (target.protein > 0) (totalProtein / target.protein).toFloat().coerceIn(0f, 2f) else 0f
    
    val carbsProgress: Float
        get() = if (target.carbs > 0) (totalCarbs / target.carbs).toFloat().coerceIn(0f, 2f) else 0f
    
    val fatProgress: Float
        get() = if (target.fat > 0) (totalFat / target.fat).toFloat().coerceIn(0f, 2f) else 0f
    
    val targetsMet: Boolean
        get() = totalKcal <= target.kcal && 
                totalProtein >= target.protein * 0.9 &&
                totalCarbs <= target.carbs * 1.1 &&
                totalFat <= target.fat * 1.1
    
    companion object {
        fun empty(date: String, target: DailyTarget = DailyTarget()) = DailySummary(
            date = date,
            totalKcal = 0.0,
            totalProtein = 0.0,
            totalCarbs = 0.0,
            totalFat = 0.0,
            target = target
        )
    }
}