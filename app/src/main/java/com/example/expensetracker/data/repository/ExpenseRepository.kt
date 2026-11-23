package com.example.expensetracker.data.repository

import com.example.expensetracker.Expense
import kotlinx.coroutines.delay

class ExpenseRepository {
    private var shouldSimulateError = false

    private val expenses = mutableListOf(
        Expense(1, "Lunch", 2500.0, "Food", "Today", "Lunch at a cafe"),
        Expense(2, "Bus", 200.0, "Transport", "Today", "Bus ticket"),
        Expense(3, "Groceries", 4200.0, "Food", "Yesterday", "Food for home"),
        Expense(4, "Notebook", 1200.0, "Study", "Yesterday", "Study supplies"),
        Expense(5, "T-shirt", 6500.0, "Shopping", "Oct 26", "Clothes"),
        Expense(6, "Taxi", 1800.0, "Transport", "Oct 25", "Ride home"),
        Expense(7, "Coffee", 950.0, "Food", "Oct 25", "Coffee"),
        Expense(8, "Book", 3800.0, "Study", "Oct 24", "A new book"),
        Expense(9, "Medicine", 2100.0, "Other", "Oct 23", "Pharmacy"),
        Expense(10, "Dinner", 3200.0, "Food", "Oct 22", "Dinner")
    )

    suspend fun getExpenses(): List<Expense> {
        delay(1000)

        if (shouldSimulateError) {
            shouldSimulateError = false
            throw Exception("Simulated loading error")
        }

        return expenses.toList()
    }

    fun simulateErrorOnce() {
        shouldSimulateError = true
    }

    suspend fun addExpense(expense: Expense) {
        expenses.add(expense)
    }

    suspend fun toggleFavorite(expenseId: Int) {
        val index = expenses.indexOfFirst { it.id == expenseId }

        if (index >= 0) {
            expenses[index] = expenses[index].copy(
                favorite = !expenses[index].favorite
            )
        }
    }
}