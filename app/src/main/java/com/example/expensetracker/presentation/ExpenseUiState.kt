package com.example.expensetracker.presentation
//presentation
sealed interface ExpenseUiState {

    data object Loading : ExpenseUiState

    data class Success(
        val expenses: List<com.example.expensetracker.domain.model.Expense>
    ) : ExpenseUiState

    data class Error(
        val message: String
    ) : ExpenseUiState
}