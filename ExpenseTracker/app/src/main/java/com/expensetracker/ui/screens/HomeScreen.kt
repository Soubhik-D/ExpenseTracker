package com.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expensetracker.data.Budget
import com.expensetracker.data.Expense
import com.expensetracker.viewmodel.ExpenseViewModel
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: ExpenseViewModel = viewModel(),
    onAddExpense: () -> Unit,
    onViewAll: () -> Unit,
    onBudget: () -> Unit
) {
    val expenses      by vm.expenses.collectAsState()
    val total         by vm.monthTotal.collectAsState()
    val nextBudgets   by vm.nextBudgets.collectAsState()
    val nextTotal     by vm.nextBudgetTotal.collectAsState()

    val now       = LocalDate.now()
    val nextMonth = now.plusMonths(1)
    val monthFmt  = DateTimeFormatter.ofPattern("MMMM yyyy")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ExpenseTracker", fontWeight = FontWeight.Bold)
                        Text(
                            now.format(monthFmt),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon    = { Icon(Icons.Default.Add, null) },
                text    = { Text("Add Expense") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding      = PaddingValues(vertical = 16.dp)
        ) {

            // ── This-month summary ──────────────────────────────────────────
            item {
                SummaryCard(
                    label   = "Spent this month",
                    amount  = total,
                    color   = MaterialTheme.colorScheme.primaryContainer,
                    onColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // ── Category breakdown ──────────────────────────────────────────
            if (expenses.isNotEmpty()) {
                item {
                    Text("By Category",
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    CategoryBreakdown(expenses, total)
                }
            }

            // ── Recent expenses ─────────────────────────────────────────────
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("Recent Expenses",
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    if (expenses.size > 5)
                        TextButton(onClick = onViewAll) { Text("See all (${expenses.size})") }
                }
            }

            if (expenses.isEmpty()) {
                item { EmptyHint("💸", "No expenses yet", "Tap the button below to add one") }
            } else {
                items(expenses.take(5), key = { it.id }) { exp ->
                    ExpenseRow(exp, onDelete = { vm.deleteExpense(exp) })
                }
                if (expenses.size > 5) {
                    item {
                        TextButton(onClick = onViewAll, modifier = Modifier.fillMaxWidth()) {
                            Text("View all ${expenses.size} expenses")
                        }
                    }
                }
            }

            // ── Next-month budget ───────────────────────────────────────────
            item { Spacer(Modifier.height(4.dp)) }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Next Month Budget",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold)
                        Text(nextMonth.format(monthFmt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onBudget) {
                        Text(if (nextBudgets.isEmpty()) "Set Budget" else "Edit")
                    }
                }
            }

            if (nextBudgets.isEmpty()) {
                item {
                    OutlinedCard(
                        onClick   = onBudget,
                        modifier  = Modifier.fillMaxWidth(),
                        shape     = RoundedCornerShape(16.dp)
                    ) {
                        EmptyHint("📅",
                            "Plan ${nextMonth.format(DateTimeFormatter.ofPattern("MMMM"))}",
                            "Tap to set a budget for next month")
                    }
                }
            } else {
                item {
                    SummaryCard(
                        label   = "Total planned budget",
                        amount  = nextTotal,
                        color   = MaterialTheme.colorScheme.tertiaryContainer,
                        onColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                items(nextBudgets, key = { it.id }) { b ->
                    BudgetRow(b, onDelete = { vm.removeBudget(b.category) })
                }
            }

            item { Spacer(Modifier.height(80.dp)) } // FAB breathing room
        }
    }
}

// ── Reusable composables ────────────────────────────────────────────────────

@Composable
fun SummaryCard(label: String, amount: Double, color: Color, onColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = onColor)
            Spacer(Modifier.height(4.dp))
            Text(
                formatRupee(amount),
                style      = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color      = onColor
            )
        }
    }
}

@Composable
fun CategoryBreakdown(expenses: List<Expense>, total: Double) {
    val grouped = expenses
        .groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
        .entries.sortedByDescending { it.value }

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            grouped.forEach { (cat, amt) ->
                val pct = if (total > 0) (amt / total).toFloat() else 0f
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(cat.emoji, fontSize = 20.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text(cat.label, style = MaterialTheme.typography.bodySmall)
                            Text(formatRupee(amt),
                                style      = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress  = { pct },
                            modifier  = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseRow(expense: Expense, onDelete: () -> Unit) {
    val date = Instant.ofEpochMilli(expense.date)
        .atZone(ZoneId.systemDefault()).toLocalDate()
    val dateFmt = DateTimeFormatter.ofPattern("dd MMM")

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape  = RoundedCornerShape(10.dp),
                    color  = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(expense.category.emoji, fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(expense.title, fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium)
                    Text("${expense.category.label}  ·  ${date.format(dateFmt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatRupee(expense.amount), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, null,
                        tint     = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun BudgetRow(budget: Budget, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape    = RoundedCornerShape(10.dp),
                    color    = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(budget.category.emoji, fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(budget.category.label, fontWeight = FontWeight.Medium)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatRupee(budget.amount), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, null,
                        tint     = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun EmptyHint(emoji: String, title: String, subtitle: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
        Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

fun formatRupee(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(amount)
