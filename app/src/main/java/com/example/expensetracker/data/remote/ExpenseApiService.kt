package com.example.expensetracker.data.remote

import retrofit2.http.GET

interface ExpenseApiService {

    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}