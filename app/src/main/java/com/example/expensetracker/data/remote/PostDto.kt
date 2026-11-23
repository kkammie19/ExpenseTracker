package com.example.expensetracker.data.remote

data class PostDto(
    val id: Int,
    val title: String,
    val body: String,
    val userId: Int
)