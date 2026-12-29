package com.playfun.reversed.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.SerialName
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

/**
 * Paineis Xtream Codes sao inconsistentes: um mesmo campo pode chegar como
 * numero ("stream_id": 123) ou texto ("stream_id": "123"). Este serializer
 * normaliza tudo para String para nao quebrar o parse.
 */
object FlexibleString : KSerializer<String> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleString", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        return if (decoder is JsonDecoder) {
            val prim: JsonPrimitive = decoder.decodeJsonElement().jsonPrimitive
            prim.content
        } else {
            decoder.decodeString()
        }
    }

    override fun serialize(encoder: Encoder, value: String) = encoder.encodeString(value)
}

// ---- Login ----

@Serializable
data class XtreamAuth(
    @SerialName("user_info") val userInfo: UserInfo? = null,
    @SerialName("server_info") val serverInfo: ServerInfo? = null
)

@Serializable
data class UserInfo(
    val username: String? = null,
    val password: String? = null,
    @SerialName("auth") val auth: Int = 0,
    val status: String? = null,
    @SerialName("exp_date") @Serializable(with = FlexibleString::class) val expDate: String = "",
    @SerialName("is_trial") @Serializable(with = FlexibleString::class) val isTrial: String = "0",
    @SerialName("active_cons") @Serializable(with = FlexibleString::class) val activeCons: String = "0",
    @SerialName("max_connections") @Serializable(with = FlexibleString::class) val maxConnections: String = "1"
) {
    val authenticated: Boolean get() = auth == 1 && status.equals("Active", ignoreCase = true)
}

@Serializable
data class ServerInfo(
    val url: String? = null,
    val port: String? = null,
    @SerialName("https_port") val httpsPort: String? = null,
    @SerialName("server_protocol") val serverProtocol: String? = null,
    val timezone: String? = null
)

// ---- Categorias ----

@Serializable
data class Category(
    @SerialName("category_id") @Serializable(with = FlexibleString::class) val categoryId: String = "",
    @SerialName("category_name") val categoryName: String = "",
    @SerialName("parent_id") @Serializable(with = FlexibleString::class) val parentId: String = "0"
)

// ---- Canais ao vivo ----

@Serializable
data class LiveStream(
    @SerialName("num") @Serializable(with = FlexibleString::class) val num: String = "",
    val name: String = "",
    @SerialName("stream_id") @Serializable(with = FlexibleString::class) val streamId: String = "",
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("epg_channel_id") val epgChannelId: String? = null,
    @SerialName("category_id") @Serializable(with = FlexibleString::class) val categoryId: String = ""
)

// ---- Filmes (VOD) ----

@Serializable
data class VodStream(
    @SerialName("num") @Serializable(with = FlexibleString::class) val num: String = "",
    val name: String = "",
    @SerialName("stream_id") @Serializable(with = FlexibleString::class) val streamId: String = "",
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("rating") @Serializable(with = FlexibleString::class) val rating: String = "",
    @SerialName("category_id") @Serializable(with = FlexibleString::class) val categoryId: String = "",
    @SerialName("container_extension") val containerExtension: String = "mp4"
)

// ---- Detalhes do filme (get_vod_info) ----

@Serializable
data class VodInfoResponse(
    val info: VodInfoDetail? = null
)

@Serializable
data class VodInfoDetail(
    val plot: String? = null,
    val description: String? = null,
    val genre: String? = null,
    val director: String? = null,
    val cast: String? = null,
    @SerialName("releasedate") val releaseDate: String? = null,
    val duration: String? = null,
    @SerialName("movie_image") val movieImage: String? = null,
    @SerialName("cover_big") val coverBig: String? = null,
    @SerialName("rating") @Serializable(with = FlexibleString::class) val rating: String = ""
) {
    val sinopse: String? get() = plot?.ifBlank { null } ?: description?.ifBlank { null }
}

// ---- Series ----

@Serializable
data class SeriesStream(
    @SerialName("num") @Serializable(with = FlexibleString::class) val num: String = "",
    val name: String = "",
    @SerialName("series_id") @Serializable(with = FlexibleString::class) val seriesId: String = "",
    val cover: String? = null,
    val plot: String? = null,
    @SerialName("rating") @Serializable(with = FlexibleString::class) val rating: String = "",
    @SerialName("category_id") @Serializable(with = FlexibleString::class) val categoryId: String = ""
)

@Serializable
data class SeriesInfoResponse(
    val info: SeriesInfo? = null,
    val episodes: Map<String, List<Episode>> = emptyMap()
)

@Serializable
data class SeriesInfo(
    val name: String? = null,
    val cover: String? = null,
    val plot: String? = null,
    @SerialName("genre") val genre: String? = null,
    @SerialName("releaseDate") val releaseDate: String? = null,
    @SerialName("rating") @Serializable(with = FlexibleString::class) val rating: String = ""
)

@Serializable
data class Episode(
    @Serializable(with = FlexibleString::class) val id: String = "",
    @SerialName("episode_num") @Serializable(with = FlexibleString::class) val episodeNum: String = "",
    val title: String = "",
    @SerialName("container_extension") val containerExtension: String = "mp4",
    val info: EpisodeInfo? = null
)

@Serializable
data class EpisodeInfo(
    val plot: String? = null,
    @SerialName("duration") val duration: String? = null,
    @SerialName("movie_image") val movieImage: String? = null,
    @SerialName("rating") @Serializable(with = FlexibleString::class) val rating: String = ""
)
