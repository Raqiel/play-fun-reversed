package com.playfun.reversed.data

import android.annotation.SuppressLint
import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

@SuppressLint("StaticFieldLeak")
lateinit var appContext: Context

actual fun provideSettings(): Settings =
    SharedPreferencesSettings(
        appContext.getSharedPreferences("play_fun_reversed", Context.MODE_PRIVATE)
    )
