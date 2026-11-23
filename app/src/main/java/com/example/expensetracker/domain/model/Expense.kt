package com.example.expensetracker.domain.model
//Domain
data class Expense(
    val id: Int,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val note: String,
    val favorite: Boolean = false
)