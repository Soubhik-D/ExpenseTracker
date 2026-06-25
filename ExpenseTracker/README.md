# ExpenseTracker 💰

A simple, lightweight Android app to track your current month's expenses and plan next month's budget.

## Features
- ✅ Add expenses with title, amount, category, optional note
- ✅ Dashboard with total spent + per-category bar breakdown
- ✅ 7 categories: Food, Transport, Shopping, Entertainment, Bills, Health, Other
- ✅ Full expense list with delete
- ✅ Next-month budget planner per category
- ✅ Material You dynamic theming + dark mode
- ✅ 100% offline — Room SQLite database, no internet required

## Tech Stack
| Layer        | Library                     |
|--------------|-----------------------------|
| UI           | Jetpack Compose + Material3 |
| Navigation   | Navigation Compose          |
| State        | ViewModel + StateFlow       |
| Database     | Room (SQLite)               |
| Build        | Kotlin DSL + KSP            |
| Min SDK      | 26 (Android 8)              |
| Target SDK   | 36 (Android 16)             |

## Setup

### 1. Open in Android Studio
- Open **Android Studio Ladybug** (2024.2.1) or newer
- Choose **File → Open** and select the `ExpenseTracker` folder
- Android Studio will sync Gradle automatically

### 2. Build & Run
- Connect a device or start an emulator (API 26+)
- Press **Run ▶** or `Shift+F10`

### 3. Build a release APK (optional)
```bash
./gradlew assembleRelease
```
APK will be at `app/build/outputs/apk/release/`.

## Project Structure
```
app/src/main/java/com/expensetracker/
├── MainActivity.kt              # Entry point + NavHost
├── data/
│   ├── Expense.kt               # Expense entity + Category enum
│   ├── Budget.kt                # Budget entity
│   ├── Converters.kt            # Room type converters
│   ├── ExpenseDao.kt            # Expense queries
│   ├── BudgetDao.kt             # Budget queries
│   ├── AppDatabase.kt           # Room database singleton
│   └── ExpenseRepository.kt     # Data layer API
├── viewmodel/
│   └── ExpenseViewModel.kt      # UI state + actions
└── ui/
    ├── Screen.kt                # Nav routes
    ├── theme/                   # Color, Type, Theme
    └── screens/
        ├── HomeScreen.kt        # Dashboard
        ├── AddExpenseScreen.kt  # Add expense form
        ├── AllExpensesScreen.kt # Full expense list
        └── BudgetScreen.kt      # Next-month budget planner
```

## Notes
- The app always shows the **current calendar month** for expenses.
- Budgets are always planned for the **next calendar month**.
- Deleting an expense or budget item is instant (swipe or tap the 🗑 icon).
- Data is stored locally on the device — no cloud sync.
