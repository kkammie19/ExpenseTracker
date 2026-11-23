
package com.example.expensetracker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.repository.RemoteExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
//presentation
class ExpenseViewModel(
    private val repository: RemoteExpenseRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<ExpenseUiState>(ExpenseUiState.Loading)

    val uiState: StateFlow<ExpenseUiState> = _uiState

    init {
        loadExpenses()
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _uiState.value = ExpenseUiState.Loading

            try {
                val expenses = repository.getItems()
                _uiState.value = ExpenseUiState.Success(expenses)
            } catch (e: Exception) {
                _uiState.value = ExpenseUiState.Error(
                    e.message ?: "Something went wrong"
                )
            }
        }
    }

    fun retry() {
        loadExpenses()
    }
}
