package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.Expense

interface ExpenseRepository {

    suspend fun getExpenses(): List<Expense>

    suspend fun addExpense(expense: Expense)

    suspend fun toggleFavorite(expenseId: Int)
}