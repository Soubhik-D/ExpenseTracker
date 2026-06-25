package com.expensetracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val db   = AppDatabase.get(application)
    private val repo = ExpenseRepository(db.expenseDao(), db.budgetDao())

    // Fixed to app-launch month — current month for expenses, next month for budget
    private val now       = LocalDate.now()
    private val curMonth  = now.monthValue.toString().padStart(2, '0')
    private val curYear   = now.year.toString()
    private val nextDate  = now.plusMonths(1)

    // ── Current month ──────────────────────────────────────────────────────────
    val expenses: StateFlow<List<Expense>> =
        repo.getExpensesForMonth(curMonth, curYear)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthTotal: StateFlow<Double> =
        repo.getTotalForMonth(curMonth, curYear)
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    // ── Next month budgets ─────────────────────────────────────────────────────
    val nextBudgets: StateFlow<List<Budget>> =
        repo.getBudgetsForMonth(nextDate.monthValue, nextDate.year)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val nextBudgetTotal: StateFlow<Double> =
        repo.getTotalBudgetForMonth(nextDate.monthValue, nextDate.year)
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    // ── Actions ────────────────────────────────────────────────────────────────
    fun addExpense(title: String, amount: Double, category: Category, note: String) {
        viewModelScope.launch {
            repo.addExpense(Expense(title = title, amount = amount, category = category, note = note))
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repo.deleteExpense(expense) }
    }

    fun saveBudget(category: Category, amount: Double) {
        viewModelScope.launch {
            repo.upsertBudget(
                Budget(category = category, amount = amount,
                       month = nextDate.monthValue, year = nextDate.year)
            )
        }
    }

    fun removeBudget(category: Category) {
        viewModelScope.launch {
            repo.deleteBudgetByCategory(nextDate.monthValue, nextDate.year, category)
        }
    }
}
