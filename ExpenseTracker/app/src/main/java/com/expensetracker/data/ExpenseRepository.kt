package com.expensetracker.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao
) {
    // Expenses
    fun getExpensesForMonth(month: String, year: String): Flow<List<Expense>> =
        expenseDao.getExpensesForMonth(month, year)

    fun getTotalForMonth(month: String, year: String): Flow<Double?> =
        expenseDao.getTotalForMonth(month, year)

    suspend fun addExpense(expense: Expense) = expenseDao.insert(expense)
    suspend fun deleteExpense(expense: Expense) = expenseDao.delete(expense)

    // Budgets
    fun getBudgetsForMonth(month: Int, year: Int): Flow<List<Budget>> =
        budgetDao.getBudgetsForMonth(month, year)

    fun getTotalBudgetForMonth(month: Int, year: Int): Flow<Double?> =
        budgetDao.getTotalBudgetForMonth(month, year)

    suspend fun upsertBudget(budget: Budget) = budgetDao.upsert(budget)
    suspend fun deleteBudgetByCategory(month: Int, year: Int, category: Category) =
        budgetDao.deleteByCategory(month, year, category)
}
