package com.expensetracker.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun fromCategory(c: Category): String = c.name
    @TypeConverter fun toCategory(name: String): Category = Category.valueOf(name)
}
