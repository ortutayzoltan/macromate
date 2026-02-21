package com.macromate.app.domain.model

data class FoodItem(
    val id: Long = 0,
    val name: String,
    val category: String,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun calculateKcal(weightGrams: Double): Double = (weightGrams / 100.0) * kcalPer100g
    fun calculateProtein(weightGrams: Double): Double = (weightGrams / 100.0) * proteinPer100g
    fun calculateCarbs(weightGrams: Double): Double = (weightGrams / 100.0) * carbsPer100g
    fun calculateFat(weightGrams: Double): Double = (weightGrams / 100.0) * fatPer100g
}