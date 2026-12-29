package com.playfun.reversed.data

import platform.Foundation.NSUserDefaults

private val defaults = NSUserDefaults.standardUserDefaults

actual fun kvGet(key: String): String? = defaults.stringForKey(key)

actual fun kvPut(key: String, value: String) {
    defaults.setObject(value, forKey = key)
}

actual fun kvRemove(key: String) {
    defaults.removeObjectForKey(key)
}
