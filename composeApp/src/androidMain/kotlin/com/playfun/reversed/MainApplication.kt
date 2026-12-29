package com.playfun.reversed

import android.app.Application
import com.playfun.reversed.data.appContext

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
    }
}
