package com.macromate.app.ui.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macromate.app.domain.model.FoodItem
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.TextPrimary
import com.macromate.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntrySheet(
    foods: List<FoodItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onFoodSelected: (FoodItem, Double) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier
) {
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
    var weightInput by remember { mutableStateOf("100") }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier
    ) {
        if (selectedFood == null) {
            FoodPickerView(
                foods = foods,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onFoodSelected = { food ->
                    selectedFood = food
                    weightInput = "100"
                }
            )
        } else {
            WeightInputView(
                food = selectedFood!!,
                weightInput = weightInput,
                onWeightChange = { weightInput = it },
                onBack = { selectedFood = null },
                onConfirm = {
                    val weight = weightInput.toDoubleOrNull() ?: 0.0
                    if (weight > 0) {
                        onFoodSelected(selectedFood!!, weight)
                        onDismiss()
                    }
                }
            )
        }
    }
}

@Composable
private fun FoodPickerView(
    foods: List<FoodItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onFoodSelected: (FoodItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Select Food",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search foods...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val groupedFoods = foods.groupBy { it.category }
        
        LazyColumn(
            modifier = Modifier.height(400.dp)
        ) {
            groupedFoods.forEach { (category, categoryFoods) ->
                item {
                    Text(
                        text = category,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentBlue,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items(categoryFoods) { food ->
                    FoodPickerItem(
                        food = food,
                        onClick = { onFoodSelected(food) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun FoodPickerItem(
    food: FoodItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = food.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Text(
                text = "${food.kcalPer100g.toInt()} kcal | P: ${food.proteinPer100g.toInt()}g | C: ${food.carbsPer100g.toInt()}g | F: ${food.fatPer100g.toInt()}g",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun WeightInputView(
    food: FoodItem,
    weightInput: String,
    onWeightChange: (String) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val weight = weightInput.toDoubleOrNull() ?: 0.0
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = food.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        OutlinedTextField(
            value = weightInput,
            onValueChange = { newValue ->
                if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                    onWeightChange(newValue)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            label = { Text("Weight (grams)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            suffix = { Text("g") }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Macro Preview",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MacroPreviewItem(
                label = "kcal",
                value = food.calculateKcal(weight).toInt()
            )
            MacroPreviewItem(
                label = "Protein",
                value = food.calculateProtein(weight).toInt(),
                suffix = "g"
            )
            MacroPreviewItem(
                label = "Carbs",
                value = food.calculateCarbs(weight).toInt(),
                suffix = "g"
            )
            MacroPreviewItem(
                label = "Fat",
                value = food.calculateFat(weight).toInt(),
                suffix = "g"
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
            enabled = weight > 0,
            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
        ) {
            Text("Add Entry")
        }
    }
}

@Composable
private fun MacroPreviewItem(
    label: String,
    value: Int,
    suffix: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )
        Text(
            text = "$value$suffix",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}