package com.macromate.app.ui.today

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.domain.model.FoodLogEntry
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.TextOnDark
import com.macromate.app.ui.theme.ToolbarDark
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    initialDate: String? = null,
    viewModel: TodayViewModel = viewModel(
        factory = TodayViewModel.Factory(
            MacroMateDatabase.getDatabase(LocalContext.current)
        )
    )
) {
    val entries by viewModel.entries.collectAsState()
    val dailySummary by viewModel.dailySummary.collectAsState()
    val filteredFoods by viewModel.filteredFoods.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    var showAddSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<FoodLogEntry?>(null) }
    
    val addSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    
    // Handle initial date navigation
    androidx.compose.runtime.LaunchedEffect(initialDate) {
        initialDate?.let { viewModel.setDateFromString(it) }
    }
    
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "MacroMate",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = { showAddSheet = true }) {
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
                
                // Date navigation bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AccentBlue)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateDate(-1) }) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Previous Day",
                            tint = TextOnDark
                        )
                    }
                    
                    Text(
                        text = viewModel.getDateLabel(),
                        color = TextOnDark,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    
                    IconButton(onClick = { viewModel.navigateDate(1) }) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Next Day",
                            tint = TextOnDark
                        )
                    }
                }
                
                // Daily summary bar
                DailySummaryBar(summary = dailySummary)
            }
        },
        floatingActionButton = {
            if (entries.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
                    containerColor = AccentBlue
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Food",
                        tint = TextOnDark
                    )
                }
            }
        }
    ) { paddingValues ->
        if (entries.isEmpty()) {
            EmptyDayView(
                onAddFoodClick = { showAddSheet = true },
                onCopyPreviousDay = { viewModel.copyPreviousDay() },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                
                items(
                    items = entries,
                    key = { it.id }
                ) { entry ->
                    FoodEntryCard(
                        entry = entry,
                        onClick = { editingEntry = entry },
                        onDelete = { viewModel.deleteEntry(entry) }
                    )
                }
                
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
    
    // Add Entry Sheet
    if (showAddSheet) {
        AddEntrySheet(
            foods = filteredFoods,
            searchQuery = searchQuery,
            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
            onFoodSelected = { food, weight ->
                viewModel.addEntry(food, weight)
            },
            onDismiss = { 
                showAddSheet = false
                viewModel.updateSearchQuery("")
            },
            sheetState = addSheetState
        )
    }
    
    // Edit Entry Sheet
    editingEntry?.let { entry ->
        EditEntrySheet(
            entry = entry,
            onSave = { updatedEntry ->
                viewModel.updateEntry(updatedEntry)
                editingEntry = null
            },
            onDelete = {
                viewModel.deleteEntry(entry)
                editingEntry = null
            },
            onDismiss = { editingEntry = null },
            sheetState = editSheetState
        )
    }
}