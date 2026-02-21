package com.macromate.app.data.seed

import com.macromate.app.data.db.entity.FoodItemEntity

object DefaultFoods {
    
    fun getDefaultFoods(): List<FoodItemEntity> {
        val timestamp = System.currentTimeMillis()
        return listOf(
            // Protein
            FoodItemEntity(
                name = "Chicken Breast",
                category = "Protein",
                kcalPer100g = 165.0,
                proteinPer100g = 31.0,
                carbsPer100g = 0.0,
                fatPer100g = 3.6,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Eggs",
                category = "Protein",
                kcalPer100g = 155.0,
                proteinPer100g = 13.0,
                carbsPer100g = 1.1,
                fatPer100g = 11.0,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Salmon",
                category = "Protein",
                kcalPer100g = 208.0,
                proteinPer100g = 20.0,
                carbsPer100g = 0.0,
                fatPer100g = 13.0,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            
            // Dairy
            FoodItemEntity(
                name = "Greek Yogurt",
                category = "Dairy",
                kcalPer100g = 59.0,
                proteinPer100g = 10.0,
                carbsPer100g = 3.6,
                fatPer100g = 0.4,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Cottage Cheese",
                category = "Dairy",
                kcalPer100g = 98.0,
                proteinPer100g = 11.0,
                carbsPer100g = 3.4,
                fatPer100g = 4.3,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Milk (whole)",
                category = "Dairy",
                kcalPer100g = 61.0,
                proteinPer100g = 3.2,
                carbsPer100g = 4.8,
                fatPer100g = 3.3,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            
            // Grains
            FoodItemEntity(
                name = "White Rice (cooked)",
                category = "Grains",
                kcalPer100g = 130.0,
                proteinPer100g = 2.7,
                carbsPer100g = 28.0,
                fatPer100g = 0.3,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Oats (dry)",
                category = "Grains",
                kcalPer100g = 389.0,
                proteinPer100g = 17.0,
                carbsPer100g = 66.0,
                fatPer100g = 7.0,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Bread (white)",
                category = "Grains",
                kcalPer100g = 265.0,
                proteinPer100g = 9.0,
                carbsPer100g = 49.0,
                fatPer100g = 3.2,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            
            // Snacks
            FoodItemEntity(
                name = "Protein Bar",
                category = "Snacks",
                kcalPer100g = 350.0,
                proteinPer100g = 30.0,
                carbsPer100g = 35.0,
                fatPer100g = 10.0,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Banana",
                category = "Snacks",
                kcalPer100g = 89.0,
                proteinPer100g = 1.1,
                carbsPer100g = 23.0,
                fatPer100g = 0.3,
                createdAt = timestamp,
                updatedAt = timestamp
            ),
            FoodItemEntity(
                name = "Peanut Butter",
                category = "Snacks",
                kcalPer100g = 588.0,
                proteinPer100g = 25.0,
                carbsPer100g = 20.0,
                fatPer100g = 50.0,
                createdAt = timestamp,
                updatedAt = timestamp
            )
        )
    }
}