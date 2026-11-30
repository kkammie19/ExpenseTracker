
package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.FirestoreExpense
import kotlinx.coroutines.flow.Flow

interface FirestoreExpenseRepository {

    fun observeExpenses(): Flow<List<FirestoreExpense>>

    suspend fun addExpense(expense: FirestoreExpense)

    suspend fun updateExpense(expense: FirestoreExpense)

    suspend fun deleteExpense(id: String)
}
