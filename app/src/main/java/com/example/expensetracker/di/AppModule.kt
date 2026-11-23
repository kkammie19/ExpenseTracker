package com.example.expensetracker.di

import com.example.expensetracker.viewmodel.HomeViewModel
import com.example.expensetracker.data.repository.ExpenseRepository
import com.example.expensetracker.data.repository.ExpenseRepositoryImpl
import com.example.expensetracker.domain.repository.RemoteExpenseRepository
import com.example.expensetracker.presentation.ExpenseViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Local Repository
    single {
        ExpenseRepository()
    }

    // Remote Repository
    single<RemoteExpenseRepository> {
        ExpenseRepositoryImpl(get())
    }

    // Remote ViewModel
    viewModel {
        ExpenseViewModel(get())
    }

    viewModel {
        HomeViewModel(get())
    }
}