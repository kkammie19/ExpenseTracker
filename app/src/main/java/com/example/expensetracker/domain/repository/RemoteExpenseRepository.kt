package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.Expense

interface RemoteExpenseRepository {
    suspend fun getItems(): List<Expense>
}
