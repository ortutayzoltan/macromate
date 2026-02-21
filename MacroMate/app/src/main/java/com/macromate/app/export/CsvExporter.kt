package com.macromate.app.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.macromate.app.domain.model.FoodItem
import com.macromate.app.domain.model.FoodLogEntry
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

object CsvExporter {
    
    fun exportFoodLog(
        context: Context,
        entries: List<FoodLogEntry>,
        filename: String = "macromate_food_log.csv"
    ): File {
        val header = "date,food_name,category,weight_g,kcal,protein_g,carbs_g,fat_g"
        
        val rows = entries.map { entry ->
            listOf(
                entry.date,
                escapeCsv(entry.foodName),
                "", // Category not stored in log entry
                entry.weightGrams.toString(),
                entry.effectiveKcal.toInt().toString(),
                entry.effectiveProtein.toInt().toString(),
                entry.effectiveCarbs.toInt().toString(),
                entry.effectiveFat.toInt().toString()
            ).joinToString(",")
        }
        
        val csvContent = (listOf(header) + rows).joinToString("\n")
        
        val file = File(context.cacheDir, filename)
        file.writeText(csvContent)
        return file
    }
    
    fun exportFoodDictionary(
        context: Context,
        foods: List<FoodItem>,
        filename: String = "macromate_food_dictionary.csv"
    ): File {
        val header = "name,category,kcal_per_100g,protein_per_100g,carbs_per_100g,fat_per_100g,notes"
        
        val rows = foods.map { food ->
            listOf(
                escapeCsv(food.name),
                escapeCsv(food.category),
                food.kcalPer100g.toString(),
                food.proteinPer100g.toString(),
                food.carbsPer100g.toString(),
                food.fatPer100g.toString(),
                escapeCsv(food.notes ?: "")
            ).joinToString(",")
        }
        
        val csvContent = (listOf(header) + rows).joinToString("\n")
        
        val file = File(context.cacheDir, filename)
        file.writeText(csvContent)
        return file
    }
    
    fun parseFoodDictionaryCsv(
        context: Context,
        uri: Uri
    ): List<FoodItem> {
        val foods = mutableListOf<FoodItem>()
        
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                val lines = reader.readLines()
                
                if (lines.isEmpty()) return foods
                
                val header = lines.first().lowercase()
                val hasHeader = header.contains("name") && header.contains("category")
                
                val dataLines = if (hasHeader) lines.drop(1) else lines
                
                dataLines.forEach { line ->
                    try {
                        val values = parseCsvLine(line)
                        if (values.size >= 6) {
                            val food = FoodItem(
                                name = values[0],
                                category = values[1].ifBlank { "Other" },
                                kcalPer100g = values[2].toDoubleOrNull() ?: 0.0,
                                proteinPer100g = values[3].toDoubleOrNull() ?: 0.0,
                                carbsPer100g = values[4].toDoubleOrNull() ?: 0.0,
                                fatPer100g = values[5].toDoubleOrNull() ?: 0.0,
                                notes = values.getOrNull(6)?.takeIf { it.isNotBlank() }
                            )
                            
                            if (food.name.isNotBlank()) {
                                foods.add(food)
                            }
                        }
                    } catch (e: Exception) {
                        // Skip invalid lines
                    }
                }
            }
        }
        
        return foods
    }
    
    fun shareFile(context: Context, file: File, mimeType: String = "text/csv") {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(intent, "Export CSV"))
    }
    
    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
    
    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false
        
        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString().trim())
        
        return result
    }
}