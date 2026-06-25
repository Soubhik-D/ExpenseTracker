package com.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expensetracker.data.Category
import com.expensetracker.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    vm: ExpenseViewModel = viewModel(),
    onBack: () -> Unit
) {
    val nextMonth     = LocalDate.now().plusMonths(1)
    val existingBudgets by vm.nextBudgets.collectAsState()

    // Pre-fill text fields with existing budget values
    val fields = remember(existingBudgets) {
        Category.entries.associateWith { cat ->
            mutableStateOf(
                existingBudgets.find { it.category == cat }?.amount?.toString() ?: ""
            )
        }
    }

    val totalPlanned = fields.values.sumOf { it.value.toDoubleOrNull() ?: 0.0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Plan Budget")
                        Text(
                            nextMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            Text(
                "Leave a field blank or zero to remove that category's budget.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Category.entries.forEach { cat ->
                val state = fields[cat]!!
                OutlinedTextField(
                    value          = state.value,
                    onValueChange  = { state.value = it },
                    label          = { Text("${cat.emoji}  ${cat.label}") },
                    prefix         = { Text("₹") },
                    placeholder    = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier       = Modifier.fillMaxWidth(),
                    singleLine     = true,
                    trailingIcon   = if (state.value.isNotBlank()) ({
                        TextButton(onClick = { state.value = "" }) { Text("Clear") }
                    }) else null
                )
            }

            // Running total
            if (totalPlanned > 0) {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        Arrangement.SpaceBetween,
                        Alignment.CenterVertically
                    ) {
                        Text("Total budget", fontWeight = FontWeight.Medium)
                        Text(formatRupee(totalPlanned), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    fields.forEach { (cat, state) ->
                        val amt = state.value.toDoubleOrNull()
                        if (amt != null && amt > 0)
                            vm.saveBudget(cat, amt)
                        else
                            vm.removeBudget(cat)
                    }
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Save Budget", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
