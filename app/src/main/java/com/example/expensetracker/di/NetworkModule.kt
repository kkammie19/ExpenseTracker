package com.example.expensetracker.di

import com.example.expensetracker.data.remote.ExpenseApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import org.koin.dsl.module

private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

val networkModule = module {

    single {
        OkHttpClient.Builder()
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<ExpenseApiService> {
        get<Retrofit>().create(ExpenseApiService::class.java)
    }
}