package com.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expensetracker.data.Category
import com.expensetracker.viewmodel.ExpenseViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddExpenseScreen(
    vm: ExpenseViewModel = viewModel(),
    onBack: () -> Unit
) {
    var title        by remember { mutableStateOf("") }
    var amount       by remember { mutableStateOf("") }
    var note         by remember { mutableStateOf("") }
    var category     by remember { mutableStateOf(Category.OTHER) }
    var titleErr     by remember { mutableStateOf(false) }
    var amountErr    by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Expense") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value          = title,
                onValueChange  = { title = it; titleErr = false },
                label          = { Text("Title *") },
                placeholder    = { Text("e.g. Lunch, Metro card") },
                isError        = titleErr,
                supportingText = if (titleErr) ({ Text("Title is required") }) else null,
                modifier       = Modifier.fillMaxWidth(),
                singleLine     = true
            )

            OutlinedTextField(
                value          = amount,
                onValueChange  = { amount = it; amountErr = false },
                label          = { Text("Amount *") },
                prefix         = { Text("₹") },
                placeholder    = { Text("0.00") },
                isError        = amountErr,
                supportingText = if (amountErr) ({ Text("Enter a valid amount greater than 0") }) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier       = Modifier.fillMaxWidth(),
                singleLine     = true
            )

            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(6.dp)
            ) {
                Category.entries.forEach { cat ->
                    FilterChip(
                        selected  = category == cat,
                        onClick   = { category = cat },
                        label     = { Text("${cat.emoji}  ${cat.label}") }
                    )
                }
            }

            OutlinedTextField(
                value         = note,
                onValueChange = { note = it },
                label         = { Text("Note (optional)") },
                modifier      = Modifier.fillMaxWidth(),
                maxLines      = 3
            )

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    titleErr  = title.isBlank()
                    val amt   = amount.toDoubleOrNull()
                    amountErr = amt == null || amt <= 0
                    if (!titleErr && !amountErr) {
                        vm.addExpense(title.trim(), amt!!, category, note.trim())
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Save Expense", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
