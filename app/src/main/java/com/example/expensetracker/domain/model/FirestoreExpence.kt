package com.example.expensetracker.domain.model

import com.google.firebase.firestore.DocumentId

data class FirestoreExpense(
    @DocumentId val id: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val category: String = "",
    val date: String = "",
    val note: String = "",
    val favorite: Boolean = false
)