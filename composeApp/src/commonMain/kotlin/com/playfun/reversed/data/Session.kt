package com.playfun.reversed.data

/** Armazenamento chave-valor nativo de cada plataforma. */
expect fun kvGet(key: String): String?
expect fun kvPut(key: String, value: String)
expect fun kvRemove(key: String)

/**
 * Guarda o login do painel entre sessoes (como o app original faz no
 * localStorage). Fica nas preferencias nativas do SO.
 */
class SessionStore {

    fun save(account: XtreamAccount) {
        kvPut(KEY_BASE, account.baseUrl)
        kvPut(KEY_USER, account.username)
        kvPut(KEY_PASS, account.password)
    }

    fun load(): XtreamAccount? {
        val base = kvGet(KEY_BASE) ?: return null
        val user = kvGet(KEY_USER) ?: return null
        val pass = kvGet(KEY_PASS) ?: return null
        if (base.isBlank() || user.isBlank()) return null
        return XtreamAccount(base, user, pass)
    }

    fun clear() {
        kvRemove(KEY_BASE)
        kvRemove(KEY_USER)
        kvRemove(KEY_PASS)
    }

    private companion object {
        const val KEY_BASE = "pfr_base_url"
        const val KEY_USER = "pfr_username"
        const val KEY_PASS = "pfr_password"
    }
}
