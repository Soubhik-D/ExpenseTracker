package com.expensetracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    /** All expenses for a given month/year, newest first. month = "01"–"12", year = "2026". */
    @Query("""
        SELECT * FROM expenses
        WHERE strftime('%m', date / 1000, 'unixepoch') = :month
          AND strftime('%Y', date / 1000, 'unixepoch') = :year
        ORDER BY date DESC
    """)
    fun getExpensesForMonth(month: String, year: String): Flow<List<Expense>>

    @Query("""
        SELECT SUM(amount) FROM expenses
        WHERE strftime('%m', date / 1000, 'unixepoch') = :month
          AND strftime('%Y', date / 1000, 'unixepoch') = :year
    """)
    fun getTotalForMonth(month: String, year: String): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense)

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)
}
