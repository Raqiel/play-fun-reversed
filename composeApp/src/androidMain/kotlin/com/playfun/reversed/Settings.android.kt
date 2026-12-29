package com.playfun.reversed.data

import android.annotation.SuppressLint
import android.content.Context

@SuppressLint("StaticFieldLeak")
lateinit var appContext: Context

private val prefs
    get() = appContext.getSharedPreferences("play_fun_reversed", Context.MODE_PRIVATE)

actual fun kvGet(key: String): String? = prefs.getString(key, null)

actual fun kvPut(key: String, value: String) {
    prefs.edit().putString(key, value).apply()
}

actual fun kvRemove(key: String) {
    prefs.edit().remove(key).apply()
}
