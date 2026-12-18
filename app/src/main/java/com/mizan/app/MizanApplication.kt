package com.mizan.app

import android.app.Application
import com.mizan.app.di.AppContainer

class MizanApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
