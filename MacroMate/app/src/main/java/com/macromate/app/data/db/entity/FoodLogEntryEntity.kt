package com.macromate.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_log_entries",
    foreignKeys = [
        ForeignKey(
            entity = FoodItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["foodItemId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["foodItemId"]), Index(value = ["date"])]
)
data class FoodLogEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val foodItemId: Long?,
    val foodName: String,
    val weightGrams: Double,
    val kcalOverride: Double? = null,
    val proteinOverride: Double? = null,
    val carbsOverride: Double? = null,
    val fatOverride: Double? = null,
    val sortOrder: Int,
    val createdAt: Long = System.currentTimeMillis()
)