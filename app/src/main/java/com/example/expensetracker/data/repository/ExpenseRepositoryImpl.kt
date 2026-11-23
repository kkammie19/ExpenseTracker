package com.example.expensetracker.data.repository

import com.example.expensetracker.data.remote.ExpenseApiService
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repository.RemoteExpenseRepository

class ExpenseRepositoryImpl(
    private val api: ExpenseApiService
) : RemoteExpenseRepository {

    override suspend fun getItems(): List<Expense> {
        val posts = api.getPosts()

        return posts.map { post ->
            Expense(
                id = post.id,
                title = post.title,
                amount = post.id * 500.0,
                category = when (post.id % 4) {
                    0 -> "Food"
                    1 -> "Transport"
                    2 -> "Shopping"
                    else -> "Study"
                },
                date = "From API",
                note = post.body
            )
        }
    }
}