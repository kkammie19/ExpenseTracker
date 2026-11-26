package com.example.expensetracker

import android.app.Application
import com.example.expensetracker.di.appModule
import com.example.expensetracker.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

import com.example.expensetracker.di.firebaseModule

class ExpenseTrackerApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@ExpenseTrackerApplication)
            modules(
                networkModule,
                appModule,
                firebaseModule
            )
        }
    }
}
//Этот класс наследуется от Application. Он запускается один раз при запуске
// приложения и инициализирует Koin.

