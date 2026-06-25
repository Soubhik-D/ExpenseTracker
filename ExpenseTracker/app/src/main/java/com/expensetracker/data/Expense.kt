package com.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: Category,
    val date: Long = System.currentTimeMillis(),
    val note: String = ""
)

enum class Category(val label: String, val emoji: String) {
    FOOD("Food & Dining", "🍽️"),
    TRANSPORT("Transport", "🚗"),
    SHOPPING("Shopping", "🛍️"),
    ENTERTAINMENT("Entertainment", "🎬"),
    BILLS("Bills & Utilities", "💡"),
    HEALTH("Health", "🏥"),
    OTHER("Other", "📌")
}
