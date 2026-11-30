
package com.example.expensetracker.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.example.expensetracker.domain.model.FirestoreExpense
import com.example.expensetracker.viewmodel.FirestoreExpenseViewModel

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect

@Composable
fun FirestoreExpensesScreen(
    viewModel: FirestoreExpenseViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.logFirestoreScreenView()
    }

    val context = LocalContext.current
    var notificationMessage by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationMessage = if (isGranted) {
            "Notifications enabled!"
        } else {
            "Notification permission denied."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Firestore Expenses",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notificationMessage = "Notifications do not require permission on this Android version."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enable notifications")
        }

        notificationMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Button(
            onClick = {
                viewModel.addExpense(
                    FirestoreExpense(
                        title = "Test expense",
                        amount = 1500.0,
                        category = "Shopping",
                        date = "2026-11-30",
                        note = "Firestore test"
                    )
                )
            }
        ) {
            Text("Add test expense")
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        uiState.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (!uiState.isLoading && uiState.expenses.isEmpty() && uiState.error == null) {
            Text("No expenses yet")
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.expenses, key = { it.id }) { expense ->
                FirestoreExpenseItem(
                    expense = expense,
                    onDelete = { viewModel.deleteExpense(expense.id) },
                    onUpdate = {
                        viewModel.updateExpense(
                            expense.copy(amount = 2000.0)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun FirestoreExpenseItem(
    expense: FirestoreExpense,
    onDelete: () -> Unit,
    onUpdate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Category: ${expense.category}")
                Text("Amount: ${expense.amount} ₸")
                Text("Date: ${expense.date}")
                if (expense.note.isNotBlank()) {
                    Text("Note: ${expense.note}")
                }
            }

            Column {
                TextButton(onClick = onUpdate) {
                    Text("Update amount")
                }

                TextButton(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }
}
