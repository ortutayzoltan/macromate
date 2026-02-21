package com.macromate.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.macromate.app.ui.dictionary.DictionaryScreen
import com.macromate.app.ui.history.HistoryScreen
import com.macromate.app.ui.settings.SettingsScreen
import com.macromate.app.ui.today.TodayScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onNavigateToDate: (String) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Today.route,
        modifier = modifier
    ) {
        composable(Screen.Today.route) {
            TodayScreen()
        }
        
        composable(Screen.Dictionary.route) {
            DictionaryScreen()
        }
        
        composable(Screen.History.route) {
            HistoryScreen(
                onDateSelected = { date ->
                    onNavigateToDate(date)
                    navController.navigate(Screen.Today.route) {
                        popUpTo(Screen.Today.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}