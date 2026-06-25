package com.expensetracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year ORDER BY category ASC")
    fun getBudgetsForMonth(month: Int, year: Int): Flow<List<Budget>>

    @Query("SELECT SUM(amount) FROM budgets WHERE month = :month AND year = :year")
    fun getTotalBudgetForMonth(month: Int, year: Int): Flow<Double?>

    /** Upsert — unique index on (category, month, year) handles replace. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: Budget)

    @Query("DELETE FROM budgets WHERE month = :month AND year = :year AND category = :category")
    suspend fun deleteByCategory(month: Int, year: Int, category: Category)
}
