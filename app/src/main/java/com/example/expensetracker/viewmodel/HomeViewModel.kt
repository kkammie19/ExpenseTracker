package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log

class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        Log.d("ViewModel", "HomeViewModel: created")
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            try {
                val expenses = repository.getExpenses()

                _uiState.value = _uiState.value.copy(
                    expenses = expenses,
                    filteredExpenses = expenses,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load expenses"
                )
            }
        }
    }

    fun retry() {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null
        )
        loadExpenses()
    }



    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query
        )

        filterExpenses()
    }

    fun onCategorySelected(category: String) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category
        )

        filterExpenses()
    }

    fun addExpense(
        title: String,
        amount: Double,
        category: String,
        date: String,
        note: String
    ) {
        viewModelScope.launch {
            val newId = (_uiState.value.expenses.maxOfOrNull { it.id } ?: 0) + 1

            val expense = com.example.expensetracker.Expense(
                id = newId,
                title = title,
                amount = amount,
                category = category,
                date = date,
                note = note
            )

            repository.addExpense(expense)

            val updatedExpenses = repository.getExpenses()

            _uiState.value = _uiState.value.copy(
                expenses = updatedExpenses
            )

            filterExpenses()
        }
    }

    fun toggleFavorite(expenseId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(expenseId)

            val updatedExpenses = repository.getExpenses()

            _uiState.value = _uiState.value.copy(
                expenses = updatedExpenses
            )

            filterExpenses()

        }
    }

    private fun filterExpenses() {
        val currentState = _uiState.value

        val filtered = currentState.expenses.filter { expense ->
            val matchesCategory =
                currentState.selectedCategory == "All" ||
                        expense.category == currentState.selectedCategory

            val matchesSearch =
                expense.title.contains(
                    currentState.searchQuery,
                    ignoreCase = true
                )

            matchesCategory && matchesSearch
        }

        _uiState.value = currentState.copy(
            filteredExpenses = filtered
        )
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("ViewModel", "HomeViewModel: cleared")
    }
}