package com.macromate.app.ui.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macromate.app.data.db.MacroMateDatabase
import com.macromate.app.domain.model.DailyTarget
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.TextOnDark
import com.macromate.app.ui.theme.TextPrimary
import com.macromate.app.ui.theme.TextSecondary
import com.macromate.app.ui.theme.ToolbarDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            MacroMateDatabase.getDatabase(LocalContext.current)
        )
    )
) {
    val context = LocalContext.current
    val dailyTarget by viewModel.dailyTarget.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val exportStatus by viewModel.exportStatus.collectAsState()
    val importResult by viewModel.importResult.collectAsState()
    
    var kcalInput by remember(dailyTarget) { mutableStateOf(dailyTarget.kcal.toInt().toString()) }
    var proteinInput by remember(dailyTarget) { mutableStateOf(dailyTarget.protein.toInt().toString()) }
    var carbsInput by remember(dailyTarget) { mutableStateOf(dailyTarget.carbs.toInt().toString()) }
    var fatInput by remember(dailyTarget) { mutableStateOf(dailyTarget.fat.toInt().toString()) }
    
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.importFoodDictionary(context, it) }
    }
    
    LaunchedEffect(exportStatus) {
        when (val status = exportStatus) {
            is SettingsViewModel.ExportStatus.Success -> {
                Toast.makeText(context, status.message, Toast.LENGTH_SHORT).show()
                viewModel.clearExportStatus()
            }
            is SettingsViewModel.ExportStatus.Error -> {
                Toast.makeText(context, status.message, Toast.LENGTH_SHORT).show()
                viewModel.clearExportStatus()
            }
            else -> {}
        }
    }
    
    LaunchedEffect(importResult) {
        importResult?.let { result ->
            Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
            viewModel.clearImportResult()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ToolbarDark,
                    titleContentColor = TextOnDark
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Daily Targets Section
            SectionCard(title = "Daily Targets") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetField(
                        label = "kcal",
                        value = kcalInput,
                        onValueChange = { kcalInput = it },
                        modifier = Modifier.weight(1f)
                    )
                    TargetField(
                        label = "Protein (g)",
                        value = proteinInput,
                        onValueChange = { proteinInput = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetField(
                        label = "Carbs (g)",
                        value = carbsInput,
                        onValueChange = { carbsInput = it },
                        modifier = Modifier.weight(1f)
                    )
                    TargetField(
                        label = "Fat (g)",
                        value = fatInput,
                        onValueChange = { fatInput = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {
                        val newTarget = DailyTarget(
                            kcal = kcalInput.toDoubleOrNull() ?: 2000.0,
                            protein = proteinInput.toDoubleOrNull() ?: 150.0,
                            carbs = carbsInput.toDoubleOrNull() ?: 250.0,
                            fat = fatInput.toDoubleOrNull() ?: 65.0
                        )
                        viewModel.saveDailyTarget(newTarget)
                        Toast.makeText(context, "Targets saved", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                ) {
                    Text("Save Targets")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Categories Section
            SectionCard(title = "Categories") {
                if (categories.isEmpty()) {
                    Text(
                        text = "No categories yet",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    categories.forEach { category ->
                        Text(
                            text = "• $category",
                            fontSize = 14.sp,
                            color = TextPrimary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Categories are created automatically when adding foods",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Data Section
            SectionCard(title = "Data") {
                OutlinedButton(
                    onClick = { viewModel.exportFoodLog(context) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = exportStatus !is SettingsViewModel.ExportStatus.Loading
                ) {
                    Text("Export Food Log (CSV)")
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedButton(
                    onClick = { viewModel.exportFoodDictionary(context) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = exportStatus !is SettingsViewModel.ExportStatus.Loading
                ) {
                    Text("Export Food Dictionary (CSV)")
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedButton(
                    onClick = { importLauncher.launch("text/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Import Food Dictionary (CSV)")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // About Section
            SectionCard(title = "About") {
                Text(
                    text = "MacroMate",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "Version 1.0.0",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Track your daily food macros easily.",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = AccentBlue
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            content()
        }
    }
}

@Composable
private fun TargetField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            if (newValue.isEmpty() || newValue.matches(Regex("^\\d*$"))) {
                onValueChange(newValue)
            }
        },
        modifier = modifier,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}