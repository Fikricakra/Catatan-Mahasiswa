package com.example.catatankuliah

import android.app.Application
import com.example.catatankuliah.di.AppContainer

class CatatanApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = AppContainer(this)
    }
}
