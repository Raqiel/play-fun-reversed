package com.playfun.reversed.data

import com.russhwolf.settings.Settings

/** Cada plataforma fornece o armazenamento nativo (SharedPreferences / NSUserDefaults). */
expect fun provideSettings(): Settings

/**
 * Guarda o login do painel entre sessoes, como o app original faz no
 * localStorage (logged_in_user / session_token). Aqui fica em texto nas
 * preferencias nativas do SO.
 */
class SessionStore(private val settings: Settings = provideSettings()) {

    fun save(account: XtreamAccount) {
        settings.putString(KEY_BASE, account.baseUrl)
        settings.putString(KEY_USER, account.username)
        settings.putString(KEY_PASS, account.password)
    }

    fun load(): XtreamAccount? {
        val base = settings.getStringOrNull(KEY_BASE) ?: return null
        val user = settings.getStringOrNull(KEY_USER) ?: return null
        val pass = settings.getStringOrNull(KEY_PASS) ?: return null
        if (base.isBlank() || user.isBlank()) return null
        return XtreamAccount(base, user, pass)
    }

    fun clear() {
        settings.remove(KEY_BASE)
        settings.remove(KEY_USER)
        settings.remove(KEY_PASS)
    }

    private companion object {
        const val KEY_BASE = "pfr_base_url"
        const val KEY_USER = "pfr_username"
        const val KEY_PASS = "pfr_password"
    }
}
