package com.macromate.app.domain.model

data class DailyTarget(
    val kcal: Double = 2000.0,
    val protein: Double = 150.0,
    val carbs: Double = 250.0,
    val fat: Double = 65.0
)