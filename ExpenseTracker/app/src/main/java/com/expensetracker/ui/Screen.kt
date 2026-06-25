package com.expensetracker.ui

sealed class Screen(val route: String) {
    object Home        : Screen("home")
    object AddExpense  : Screen("add_expense")
    object AllExpenses : Screen("all_expenses")
    object Budget      : Screen("budget")
}
