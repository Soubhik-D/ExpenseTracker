package com.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.expensetracker.ui.Screen
import com.expensetracker.ui.screens.*
import com.expensetracker.ui.theme.ExpenseTrackerTheme
import com.expensetracker.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                ExpenseTrackerApp()
            }
        }
    }
}

@Composable
fun ExpenseTrackerApp() {
    val navController = rememberNavController()
    // Single ViewModel instance shared across all screens
    val vm: ExpenseViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                vm          = vm,
                onAddExpense = { navController.navigate(Screen.AddExpense.route) },
                onViewAll    = { navController.navigate(Screen.AllExpenses.route) },
                onBudget     = { navController.navigate(Screen.Budget.route) }
            )
        }
        composable(Screen.AddExpense.route) {
            AddExpenseScreen(vm = vm, onBack = { navController.popBackStack() })
        }
        composable(Screen.AllExpenses.route) {
            AllExpensesScreen(vm = vm, onBack = { navController.popBackStack() })
        }
        composable(Screen.Budget.route) {
            BudgetScreen(vm = vm, onBack = { navController.popBackStack() })
        }
    }
}
