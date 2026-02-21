package com.macromate.app.ui.dictionary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.domain.model.FoodItem
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.TextOnDark
import com.macromate.app.ui.theme.TextSecondary
import com.macromate.app.ui.theme.ToolbarDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(
    viewModel: DictionaryViewModel = viewModel(
        factory = DictionaryViewModel.Factory(
            MacroMateDatabase.getDatabase(LocalContext.current)
        )
    )
) {
    val groupedFoods by viewModel.groupedFoods.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingFood by remember { mutableStateOf<FoodItem?>(null) }
    
    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Food Dictionary",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { 
                        editingFood = null
                        showEditorSheet = true 
                    }) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Food",
                            tint = TextOnDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ToolbarDark,
                    titleContentColor = TextOnDark
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    editingFood = null
                    showEditorSheet = true 
                },
                containerColor = AccentBlue
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Food",
                    tint = TextOnDark
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search foods...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                singleLine = true
            )
            
            if (groupedFoods.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "No foods found" else "No foods yet",
                        fontSize = 16.sp,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groupedFoods.forEach { (category, foods) ->
                        val isExpanded = expandedCategories.getOrDefault(category, true)
                        
                        item {
                            CategoryHeader(
                                category = category,
                                count = foods.size,
                                isExpanded = isExpanded,
                                onToggle = {
                                    expandedCategories[category] = !isExpanded
                                }
                            )
                        }
                        
                        if (isExpanded) {
                            items(foods) { food ->
                                FoodItemCard(
                                    food = food,
                                    onClick = {
                                        editingFood = food
                                        showEditorSheet = true
                                    }
                                )
                            }
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
    
    if (showEditorSheet) {
        FoodItemEditorSheet(
            food = editingFood,
            categories = categories,
            onSave = { food ->
                if (editingFood != null) {
                    viewModel.updateFood(food)
                } else {
                    viewModel.addFood(food)
                }
            },
            onSaveAsNew = if (editingFood != null) {
                { food -> viewModel.addFood(food) }
            } else null,
            onDelete = if (editingFood != null) {
                { viewModel.deleteFood(editingFood!!) }
            } else null,
            onDismiss = { 
                showEditorSheet = false
                editingFood = null
            },
            sheetState = sheetState
        )
    }
}

@Composable
private fun CategoryHeader(
    category: String,
    count: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = category,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = AccentBlue
            )
            Text(
                text = " ($count)",
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
        
        Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            tint = TextSecondary
        )
    }
}