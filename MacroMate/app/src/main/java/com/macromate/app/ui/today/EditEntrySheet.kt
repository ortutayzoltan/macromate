package com.macromate.app.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macromate.app.domain.model.FoodLogEntry
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.TextPrimary
import com.macromate.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEntrySheet(
    entry: FoodLogEntry,
    onSave: (FoodLogEntry) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier
) {
    var weightInput by remember { mutableStateOf(entry.weightGrams.toString()) }
    var kcalInput by remember { mutableStateOf(entry.kcalOverride?.toString() ?: "") }
    var proteinInput by remember { mutableStateOf(entry.proteinOverride?.toString() ?: "") }
    var carbsInput by remember { mutableStateOf(entry.carbsOverride?.toString() ?: "") }
    var fatInput by remember { mutableStateOf(entry.fatOverride?.toString() ?: "") }
    
    val weight = weightInput.toDoubleOrNull() ?: 0.0
    val calculatedKcal = (weight / 100.0) * entry.kcalPer100g
    val calculatedProtein = (weight / 100.0) * entry.proteinPer100g
    val calculatedCarbs = (weight / 100.0) * entry.carbsPer100g
    val calculatedFat = (weight / 100.0) * entry.fatPer100g
    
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
        ) {
            Text(
                text = entry.foodName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            OutlinedTextField(
                value = weightInput,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                        weightInput = newValue
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Weight (grams)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                suffix = { Text("g") }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Override Macros (leave empty for calculated values)",
                fontSize = 12.sp,
                color = TextSecondary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroField(
                    label = "kcal",
                    value = kcalInput,
                    placeholder = calculatedKcal.toInt().toString(),
                    onValueChange = { kcalInput = it },
                    modifier = Modifier.weight(1f)
                )
                MacroField(
                    label = "P (g)",
                    value = proteinInput,
                    placeholder = calculatedProtein.toInt().toString(),
                    onValueChange = { proteinInput = it },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroField(
                    label = "C (g)",
                    value = carbsInput,
                    placeholder = calculatedCarbs.toInt().toString(),
                    onValueChange = { carbsInput = it },
                    modifier = Modifier.weight(1f)
                )
                MacroField(
                    label = "F (g)",
                    value = fatInput,
                    placeholder = calculatedFat.toInt().toString(),
                    onValueChange = { fatInput = it },
                    modifier = Modifier.weight(1f)
                )
            }
            
            if (kcalInput.isNotEmpty() || proteinInput.isNotEmpty() || 
                carbsInput.isNotEmpty() || fatInput.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        kcalInput = ""
                        proteinInput = ""
                        carbsInput = ""
                        fatInput = ""
                    }
                ) {
                    Text("Reset Overrides")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = com.macromate.app.ui.theme.NegativeRed
                    )
                ) {
                    Text("Delete")
                }
                
                Button(
                    onClick = {
                        val updatedEntry = entry.copy(
                            weightGrams = weight,
                            kcalOverride = kcalInput.toDoubleOrNull(),
                            proteinOverride = proteinInput.toDoubleOrNull(),
                            carbsOverride = carbsInput.toDoubleOrNull(),
                            fatOverride = fatInput.toDoubleOrNull()
                        )
                        onSave(updatedEntry)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = weight > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
private fun MacroField(
    label: String,
    value: String,
    placeholder: String,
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
        placeholder = { Text(placeholder, color = TextSecondary) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true
    )
}