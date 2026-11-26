package com.example.expensetracker.di

import com.example.expensetracker.data.remote.ExpenseApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import org.koin.dsl.module

//отвечает за создание и регистрацию сетевых объектов
private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

val networkModule = module {

    single {
        OkHttpClient.Builder()
            //библиотека, которая выполняет HTTP-запросы и управляет сетевым соединением.
            .build()
    }

    single {
        Retrofit.Builder() //библиотека для работы с REST API. Она превращает HTTP-запросы в удобные Kotlin-функции.
            .baseUrl(BASE_URL) //указывет базовый адрес API
            .client(get()) //Koin передаёт сюда ранее зарегистрированный OkHttpClient.
            .addConverterFactory(GsonConverterFactory.create())
            //Позволяет Retrofit преобразовывать JSON-ответ сервера
            // в Kotlin-объекты с помощью Gson.
            .build()
    }

    single<ExpenseApiService> {
        get<Retrofit>().create(ExpenseApiService::class.java)
    }
}