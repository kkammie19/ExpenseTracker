package com.example.expensetracker.data.remote

import retrofit2.http.GET

interface ExpenseApiService {

    @GET("posts") //GET-запрос по адресу /posts.
    suspend fun getPosts(): List<PostDto>
    //- suspend — функция может выполнять асинхронную операцию в корутинах.
    //- List<PostDto> — результат будет списком объектов PostDto.
}
//Этот файл описывает, какие запросы мы можем выполнять к серверу.