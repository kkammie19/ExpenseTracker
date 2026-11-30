
package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.FirestoreExpense
import com.example.expensetracker.domain.repository.FirestoreExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent

data class FirestoreExpensesUiState(
    val isLoading: Boolean = true,
    val expenses: List<FirestoreExpense> = emptyList(),
    val error: String? = null
)

class FirestoreExpenseViewModel(
    private val repository: FirestoreExpenseRepository,
    private val analytics: FirebaseAnalytics
) : ViewModel() {

    val uiState: StateFlow<FirestoreExpensesUiState> =
        repository.observeExpenses()
            .map { expenses ->
                FirestoreExpensesUiState(
                    isLoading = false,
                    expenses = expenses
                )
            }
            .catch { error ->
                emit(
                    FirestoreExpensesUiState(
                        isLoading = false,
                        error = error.message ?: "Failed to load expenses"
                    )
                )
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                FirestoreExpensesUiState()
            )

    fun addExpense(expense: FirestoreExpense) {
        viewModelScope.launch {
            try {
                repository.addExpense(expense)

                analytics.logEvent("expense_created"){
                    param("category", expense.category)
                    param("amount", expense.amount)
                }
            } catch (e: Exception) {
                // Error handling will be improved in the UI
            }
        }
    }

    fun updateExpense(expense: FirestoreExpense) {
        viewModelScope.launch {
            try {
                repository.updateExpense(expense)

                analytics.logEvent("expense_updatetd"){
                    param("category", expense.category)
                    param("amount", expense.amount)
                }
            } catch (e: Exception) {
                // Error handling will be improved in the UI
            }
        }
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteExpense(id)

                analytics.logEvent("expense_deleted"){
                    //no id parameter to avoid collecting unique user data.
                }
            } catch (e: Exception) {
                // Error handling will be improved in the UI
            }
        }
    }

    fun logFirestoreScreenView() {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, "firestore_expenses")
        }
    }
}
