package com.macromate.app.ui.dictionary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macromate.app.domain.model.FoodItem
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.NegativeRed
import com.macromate.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodItemEditorSheet(
    food: FoodItem?,
    categories: List<String>,
    onSave: (FoodItem) -> Unit,
    onSaveAsNew: ((FoodItem) -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier
) {
    val isEditing = food != null
    
    var name by remember { mutableStateOf(food?.name ?: "") }
    var category by remember { mutableStateOf(food?.category ?: categories.firstOrNull() ?: "Other") }
    var newCategory by remember { mutableStateOf("") }
    var showNewCategoryField by remember { mutableStateOf(false) }
    var kcal by remember { mutableStateOf(food?.kcalPer100g?.toString() ?: "") }
    var protein by remember { mutableStateOf(food?.proteinPer100g?.toString() ?: "") }
    var carbs by remember { mutableStateOf(food?.carbsPer100g?.toString() ?: "") }
    var fat by remember { mutableStateOf(food?.fatPer100g?.toString() ?: "") }
    var notes by remember { mutableStateOf(food?.notes ?: "") }
    var categoryExpanded by remember { mutableStateOf(false) }
    
    val isValid = name.isNotBlank() && 
        (kcal.toDoubleOrNull() ?: 0.0) > 0 ||
        (protein.toDoubleOrNull() ?: 0.0) > 0 ||
        (carbs.toDoubleOrNull() ?: 0.0) > 0 ||
        (fat.toDoubleOrNull() ?: 0.0) > 0
    
    val selectedCategory = if (showNewCategoryField && newCategory.isNotBlank()) newCategory else category
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (isEditing) "Edit Food" else "Add Food",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Name *") },
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    label = { Text("Category") },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) }
                )
                
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                showNewCategoryField = false
                                categoryExpanded = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("+ New Category") },
                        onClick = {
                            showNewCategoryField = true
                            categoryExpanded = false
                        }
                    )
                }
            }
            
            if (showNewCategoryField) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newCategory,
                    onValueChange = { 
                        newCategory = it
                        category = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("New Category Name") },
                    singleLine = true
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Macros per 100g",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroInputField(
                    label = "kcal",
                    value = kcal,
                    onValueChange = { kcal = it },
                    modifier = Modifier.weight(1f)
                )
                MacroInputField(
                    label = "Protein (g)",
                    value = protein,
                    onValueChange = { protein = it },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroInputField(
                    label = "Carbs (g)",
                    value = carbs,
                    onValueChange = { carbs = it },
                    modifier = Modifier.weight(1f)
                )
                MacroInputField(
                    label = "Fat (g)",
                    value = fat,
                    onValueChange = { fat = it },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") },
                minLines = 2,
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isEditing && onDelete != null) {
                    OutlinedButton(
                        onClick = {
                            onDelete()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NegativeRed)
                    ) {
                        Text("Delete")
                    }
                }
                
                if (isEditing && onSaveAsNew != null) {
                    OutlinedButton(
                        onClick = {
                            val newFood = FoodItem(
                                name = name,
                                category = selectedCategory,
                                kcalPer100g = kcal.toDoubleOrNull() ?: 0.0,
                                proteinPer100g = protein.toDoubleOrNull() ?: 0.0,
                                carbsPer100g = carbs.toDoubleOrNull() ?: 0.0,
                                fatPer100g = fat.toDoubleOrNull() ?: 0.0,
                                notes = notes.ifBlank { null }
                            )
                            onSaveAsNew(newFood)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        enabled = isValid
                    ) {
                        Text("Save as New")
                    }
                }
                
                Button(
                    onClick = {
                        val savedFood = FoodItem(
                            id = food?.id ?: 0,
                            name = name,
                            category = selectedCategory,
                            kcalPer100g = kcal.toDoubleOrNull() ?: 0.0,
                            proteinPer100g = protein.toDoubleOrNull() ?: 0.0,
                            carbsPer100g = carbs.toDoubleOrNull() ?: 0.0,
                            fatPer100g = fat.toDoubleOrNull() ?: 0.0,
                            notes = notes.ifBlank { null },
                            createdAt = food?.createdAt ?: System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                        onSave(savedFood)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
private fun MacroInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                onValueChange(newValue)
            }
        },
        modifier = modifier,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true
    )
}