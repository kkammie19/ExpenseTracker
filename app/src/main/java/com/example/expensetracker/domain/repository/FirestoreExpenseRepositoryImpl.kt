
package com.example.expensetracker.data.repository

import com.example.expensetracker.domain.model.FirestoreExpense
import com.example.expensetracker.domain.repository.FirestoreExpenseRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreExpenseRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val userId: String
) : FirestoreExpenseRepository {

    private fun expensesCollection() =
        firestore.collection("users")
            .document(userId)
            .collection("expenses")

    override fun observeExpenses(): Flow<List<FirestoreExpense>> =
        callbackFlow {
            val listener = expensesCollection()
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val expenses = snapshot?.toObjects(FirestoreExpense::class.java)
                        ?: emptyList()

                    trySend(expenses)
                }

            awaitClose {
                listener.remove()
            }
        }

    override suspend fun addExpense(expense: FirestoreExpense) {
        val document = expensesCollection().document()
        document.set(expense.copy(id = document.id)).await()
    }

    override suspend fun updateExpense(expense: FirestoreExpense) {
        expensesCollection()
            .document(expense.id)
            .set(expense)
            .await()
    }

    override suspend fun deleteExpense(id: String) {
        expensesCollection()
            .document(id)
            .delete()
            .await()
    }
}
