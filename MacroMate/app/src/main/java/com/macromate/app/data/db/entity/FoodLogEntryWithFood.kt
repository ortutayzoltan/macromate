package com.macromate.app.data.db.entity

import androidx.room.Embedded
import androidx.room.Relation

data class FoodLogEntryWithFood(
    @Embedded
    val entry: FoodLogEntryEntity,
    
    @Relation(
        parentColumn = "foodItemId",
        entityColumn = "id"
    )
    val foodItem: FoodItemEntity?
)