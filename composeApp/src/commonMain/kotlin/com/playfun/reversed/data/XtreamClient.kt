package com.playfun.reversed.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Alguns paineis Xtream bloqueiam o User-Agent padrao do Android ("okhttp/...")
 * e respondem auth:0 (parece "senha invalida"), mas aceitam um UA de player.
 * Forcar o mesmo UA nas duas plataformas deixa o login consistente.
 */
const val API_USER_AGENT = "VLC/3.0.20 LibVLC/3.0.20"

/**
 * Credenciais do painel que o usuario cadastra (equivale ao login do app
 * original: URL do servidor + usuario + senha do Xtream Codes).
 */
data class XtreamAccount(
    val baseUrl: String,   // ex: http://meupainel.com:8080  (sem barra no fim)
    val username: String,
    val password: String
) {
    /**
     * Corrige erros comuns de digitacao:
     * - "http:/host"  -> "http://host" (uma barra so)
     * - "host"        -> "http://host" (sem esquema)
     * e remove barra(s) no fim. Assim o cliente nunca cai em "localhost".
     */
    val normalizedBase: String
        get() {
            var b = baseUrl.trim()
            // http:/host ou https:/host (uma barra) -> duas barras
            b = b.replace(Regex("^(https?):/(?!/)"), "$1://")
            if (!b.startsWith("http://", true) && !b.startsWith("https://", true)) {
                b = "http://$b"
            }
            return b.trimEnd('/')
        }
}

/**
 * Cliente da API Xtream Codes. Implementa as mesmas acoes usadas pelo app
 * original (player_api.php?action=...) mais a montagem das URLs de stream.
 */
class XtreamClient(
    private val account: XtreamAccount,
    engine: io.ktor.client.engine.HttpClientEngine? = null
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
        explicitNulls = false
    }

    private val http: HttpClient = (engine?.let { HttpClient(it) } ?: HttpClient()).config {
        install(ContentNegotiation) { json(json) }
        install(DefaultRequest) { header(HttpHeaders.UserAgent, API_USER_AGENT) }
    }

    private val apiUrl get() = "${account.normalizedBase}/player_api.php"

    private suspend inline fun <reified T> call(action: String?, extra: Map<String, String> = emptyMap()): T {
        return http.get {
            url(apiUrl)
            parameter("username", account.username)
            parameter("password", account.password)
            if (action != null) parameter("action", action)
            extra.forEach { (k, v) -> parameter(k, v) }
        }.body()
    }

    /** Login: valida credenciais e devolve info da conta + servidor. */
    suspend fun authenticate(): XtreamAuth = call(action = null)

    suspend fun liveCategories(): List<Category> = call("get_live_categories")
    suspend fun vodCategories(): List<Category> = call("get_vod_categories")
    suspend fun seriesCategories(): List<Category> = call("get_series_categories")

    suspend fun liveStreams(categoryId: String? = null): List<LiveStream> =
        call("get_live_streams", categoryId?.let { mapOf("category_id" to it) } ?: emptyMap())

    suspend fun vodStreams(categoryId: String? = null): List<VodStream> =
        call("get_vod_streams", categoryId?.let { mapOf("category_id" to it) } ?: emptyMap())

    suspend fun series(categoryId: String? = null): List<SeriesStream> =
        call("get_series", categoryId?.let { mapOf("category_id" to it) } ?: emptyMap())

    suspend fun seriesInfo(seriesId: String): SeriesInfoResponse =
        call("get_series_info", mapOf("series_id" to seriesId))

    suspend fun vodInfo(streamId: String): VodInfoResponse =
        call("get_vod_info", mapOf("vod_id" to streamId))

    suspend fun shortEpg(streamId: String, limit: Int = 10): String =
        http.get {
            url(apiUrl)
            parameter("username", account.username)
            parameter("password", account.password)
            parameter("action", "get_short_epg")
            parameter("stream_id", streamId)
            parameter("limit", limit.toString())
        }.body()

    // ---- Montagem das URLs de reproducao (padrao Xtream) ----

    // HLS (.m3u8) toca melhor no iOS (AVPlayer) que o MPEG-TS cru.
    fun liveUrl(streamId: String, ext: String = "m3u8"): String =
        "${account.normalizedBase}/live/${account.username}/${account.password}/$streamId.$ext"

    fun movieUrl(streamId: String, ext: String = "mp4"): String =
        "${account.normalizedBase}/movie/${account.username}/${account.password}/$streamId.$ext"

    fun seriesEpisodeUrl(episodeId: String, ext: String = "mp4"): String =
        "${account.normalizedBase}/series/${account.username}/${account.password}/$episodeId.$ext"

    fun close() = http.close()
}
