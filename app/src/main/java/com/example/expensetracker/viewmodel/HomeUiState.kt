package com.example.expensetracker.viewmodel

import com.example.expensetracker.Expense

data class HomeUiState(
    val expenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val isLoading: Boolean = true,
    val error: String? = null
)