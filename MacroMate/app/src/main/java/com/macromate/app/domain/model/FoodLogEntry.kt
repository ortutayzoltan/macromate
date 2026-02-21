package com.macromate.app.domain.model

data class FoodLogEntry(
    val id: Long = 0,
    val date: String,
    val foodItemId: Long?,
    val foodName: String,
    val weightGrams: Double,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val kcalOverride: Double? = null,
    val proteinOverride: Double? = null,
    val carbsOverride: Double? = null,
    val fatOverride: Double? = null,
    val sortOrder: Int,
    val createdAt: Long = System.currentTimeMillis()
) {
    val effectiveKcal: Double
        get() = kcalOverride ?: ((weightGrams / 100.0) * kcalPer100g)
    
    val effectiveProtein: Double
        get() = proteinOverride ?: ((weightGrams / 100.0) * proteinPer100g)
    
    val effectiveCarbs: Double
        get() = carbsOverride ?: ((weightGrams / 100.0) * carbsPer100g)
    
    val effectiveFat: Double
        get() = fatOverride ?: ((weightGrams / 100.0) * fatPer100g)
    
    val hasOverrides: Boolean
        get() = kcalOverride != null || proteinOverride != null || 
                carbsOverride != null || fatOverride != null
}