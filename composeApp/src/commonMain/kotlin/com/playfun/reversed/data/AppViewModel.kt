package com.playfun.reversed.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class Tab { HOME, LIVE, VOD, SERIES }

/** Item do historico / minha lista: o que estava vendo, pra continuar depois. */
@Serializable
data class HistoryItem(
    val key: String,
    val title: String,
    val poster: String? = null,
    val url: String
)

/** Trilho horizontal da tela inicial (estilo Netflix). */
data class Shelf(
    val title: String,
    val items: List<VodStream>
)

/** Um episodio pronto pra tocar. */
data class EpisodeUi(
    val id: String,
    val label: String,
    val ext: String
)

/** Tela de episodios de uma serie. */
data class SeriesDetailState(
    val title: String,
    val poster: String?,
    val plot: String? = null,
    val loading: Boolean = true,
    val seasons: List<String> = emptyList(),
    val selectedSeason: String? = null,
    val episodesBySeason: Map<String, List<EpisodeUi>> = emptyMap()
)

/** Tela de detalhes (previa) de um filme, com botao Reproduzir. */
data class DetailState(
    val title: String,
    val poster: String?,
    val rating: String = "",
    val plot: String? = null,
    val genre: String? = null,
    val year: String? = null,
    val duration: String? = null,
    val loadingInfo: Boolean = false,
    val playUrl: String,
    val playKey: String,
    val resumable: Boolean,
    val favorite: Boolean = false,
    val favKey: String = "",
    val favTitle: String = "",
    val favPoster: String? = null,
    val favUrl: String = ""
)

data class UiState(
    val loading: Boolean = false,
    val account: XtreamAccount? = null,
    val loggedIn: Boolean = false,
    val error: String? = null,
    val tab: Tab = Tab.HOME,
    val query: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCategory: String? = null,
    val live: List<LiveStream> = emptyList(),
    val vod: List<VodStream> = emptyList(),
    val series: List<SeriesStream> = emptyList(),
    // Catalogo COMPLETO (todas as categorias), usado pela busca global.
    val allLive: List<LiveStream> = emptyList(),
    val allVod: List<VodStream> = emptyList(),
    val allSeries: List<SeriesStream> = emptyList(),
    val searching: Boolean = false,
    val history: List<HistoryItem> = emptyList(),
    val favorites: List<HistoryItem> = emptyList(),
    // Tela inicial estilo Netflix
    val hero: VodStream? = null,
    val homeShelves: List<Shelf> = emptyList(),
    val homeLoading: Boolean = false,
    val detail: DetailState? = null,
    val seriesDetail: SeriesDetailState? = null
)

class AppViewModel : ViewModel() {

    private val session = SessionStore()
    private var client: XtreamClient? = null
    private val historyJson = Json { ignoreUnknownKeys = true }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        // Login automatico se ja houver conta salva (como o app original).
        session.load()?.let { acc -> login(acc.baseUrl, acc.username, acc.password) }
    }

    fun login(baseUrl: String, username: String, password: String) {
        val acc = XtreamAccount(baseUrl.trim(), username.trim(), password)
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                client?.close()
                val c = XtreamClient(acc)
                val auth = c.authenticate()
                if (auth.userInfo?.authenticated == true) {
                    client = c
                    session.save(acc)
                    _state.update { it.copy(loading = false, account = acc, loggedIn = true, error = null, history = loadHistory(), favorites = loadFavorites()) }
                    selectTab(Tab.HOME)
                } else {
                    _state.update { it.copy(loading = false, error = "Usuario ou senha invalidos, ou conta inativa.") }
                }
            } catch (e: Throwable) {
                _state.update { it.copy(loading = false, error = "Falha ao conectar: ${e.message}") }
            }
        }
    }

    fun logout() {
        session.clear()
        client?.close()
        client = null
        _state.value = UiState()
    }

    fun selectTab(tab: Tab) {
        val c = client ?: return
        if (tab == Tab.HOME) {
            _state.update {
                it.copy(tab = tab, loading = false, selectedCategory = null, error = null,
                    history = loadHistory(), favorites = loadFavorites())
            }
            loadHome()
            return
        }
        _state.update { it.copy(tab = tab, loading = true, selectedCategory = null, error = null) }
        viewModelScope.launch {
            try {
                val cats = when (tab) {
                    Tab.LIVE -> c.liveCategories()
                    Tab.VOD -> c.vodCategories()
                    Tab.SERIES -> c.seriesCategories()
                }
                _state.update { it.copy(categories = cats) }
                selectCategory(cats.firstOrNull()?.categoryId)
                if (_state.value.query.isNotBlank()) ensureFullCatalog()
            } catch (e: Throwable) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun selectCategory(categoryId: String?) {
        val c = client ?: return
        _state.update { it.copy(loading = true, selectedCategory = categoryId, error = null) }
        viewModelScope.launch {
            try {
                when (_state.value.tab) {
                    Tab.HOME -> _state.update { it.copy(loading = false) }
                    Tab.LIVE -> {
                        val list = c.liveStreams(categoryId)
                        _state.update { it.copy(loading = false, live = list) }
                    }
                    Tab.VOD -> {
                        val list = c.vodStreams(categoryId)
                        _state.update { it.copy(loading = false, vod = list) }
                    }
                    Tab.SERIES -> {
                        val list = c.series(categoryId)
                        _state.update { it.copy(loading = false, series = list) }
                    }
                }
            } catch (e: Throwable) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun setQuery(q: String) {
        _state.update { it.copy(query = q) }
        if (q.isNotBlank()) ensureFullCatalog()
    }

    /**
     * Carrega o catalogo COMPLETO da aba atual (todas as categorias de uma vez)
     * para a busca varrer tudo, nao so a categoria aberta. Carrega so uma vez
     * por aba (fica em cache no estado).
     */
    private fun ensureFullCatalog() {
        val c = client ?: return
        val tab = _state.value.tab
        val already = when (tab) {
            Tab.HOME -> _state.value.allVod.isNotEmpty()
            Tab.LIVE -> _state.value.allLive.isNotEmpty()
            Tab.VOD -> _state.value.allVod.isNotEmpty()
            Tab.SERIES -> _state.value.allSeries.isNotEmpty()
        }
        if (already || _state.value.searching) return
        _state.update { it.copy(searching = true) }
        viewModelScope.launch {
            try {
                when (tab) {
                    Tab.HOME, Tab.VOD -> {
                        val all = c.vodStreams(null)
                        _state.update { it.copy(allVod = all, searching = false) }
                    }
                    Tab.LIVE -> {
                        val all = c.liveStreams(null)
                        _state.update { it.copy(allLive = all, searching = false) }
                    }
                    Tab.SERIES -> {
                        val all = c.series(null)
                        _state.update { it.copy(allSeries = all, searching = false) }
                    }
                }
            } catch (e: Throwable) {
                _state.update { it.copy(searching = false, error = e.message) }
            }
        }
    }

    fun liveUrl(s: LiveStream): String? = client?.liveUrl(s.streamId)
    fun movieUrl(s: VodStream): String? = client?.movieUrl(s.streamId, s.containerExtension)

    /** Abre a previa do filme e busca as infos (sinopse, genero, etc.). */
    fun openVodDetail(s: VodStream) {
        val c = client ?: return
        val url = c.movieUrl(s.streamId, s.containerExtension)
        val key = "vod_${s.streamId}"
        _state.update {
            it.copy(
                detail = DetailState(
                    title = s.name,
                    poster = s.streamIcon,
                    rating = s.rating,
                    loadingInfo = true,
                    playUrl = url,
                    playKey = key,
                    resumable = true,
                    favorite = it.favorites.any { f -> f.key == key },
                    favKey = key,
                    favTitle = s.name,
                    favPoster = s.streamIcon,
                    favUrl = url
                )
            )
        }
        viewModelScope.launch {
            try {
                val info = c.vodInfo(s.streamId).info
                _state.update { st ->
                    val d = st.detail ?: return@update st
                    st.copy(
                        detail = d.copy(
                            loadingInfo = false,
                            plot = info?.sinopse,
                            genre = info?.genre?.ifBlank { null },
                            year = info?.releaseDate?.take(4)?.ifBlank { null },
                            duration = info?.duration?.ifBlank { null },
                            poster = d.poster ?: info?.coverBig ?: info?.movieImage
                        )
                    )
                }
            } catch (e: Throwable) {
                _state.update { st -> st.copy(detail = st.detail?.copy(loadingInfo = false)) }
            }
        }
    }

    fun closeDetail() {
        _state.update { it.copy(detail = null) }
    }

    // ---- Series: tela de episodios ----

    fun episodeUrl(id: String, ext: String): String? = client?.seriesEpisodeUrl(id, ext)

    /** Abre a serie e busca as temporadas/episodios. */
    fun openSeriesDetail(s: SeriesStream) {
        val c = client ?: return
        _state.update {
            it.copy(seriesDetail = SeriesDetailState(title = s.name, poster = s.cover, plot = s.plot, loading = true))
        }
        viewModelScope.launch {
            try {
                val resp = c.seriesInfo(s.seriesId)
                val bySeason = resp.episodes.mapValues { (_, eps) ->
                    eps.map { ep ->
                        val num = ep.episodeNum.ifBlank { ep.id }
                        val label = if (ep.title.isNotBlank()) "E$num  ${ep.title}" else "Episodio $num"
                        EpisodeUi(ep.id, label, ep.containerExtension)
                    }
                }
                val seasons = bySeason.keys.sortedBy { it.toIntOrNull() ?: Int.MAX_VALUE }
                _state.update { st ->
                    val d = st.seriesDetail ?: return@update st
                    st.copy(
                        seriesDetail = d.copy(
                            loading = false,
                            plot = resp.info?.plot?.ifBlank { null } ?: d.plot,
                            poster = d.poster ?: resp.info?.cover,
                            seasons = seasons,
                            selectedSeason = seasons.firstOrNull(),
                            episodesBySeason = bySeason
                        )
                    )
                }
            } catch (e: Throwable) {
                _state.update { st -> st.copy(seriesDetail = st.seriesDetail?.copy(loading = false)) }
            }
        }
    }

    fun selectSeason(season: String) {
        _state.update { st -> st.copy(seriesDetail = st.seriesDetail?.copy(selectedSeason = season)) }
    }

    fun closeSeriesDetail() {
        _state.update { it.copy(seriesDetail = null) }
    }

    /** Retomar de onde parou: posicao salva por conteudo (em ms). */
    fun getPosition(key: String): Long = kvGet("pos_$key")?.toLongOrNull() ?: 0L

    fun savePosition(key: String, ms: Long) {
        if (ms > 1000) kvPut("pos_$key", ms.toString())
    }

    // ---- Historico (continuar assistindo) ----

    private fun loadHistory(): List<HistoryItem> =
        kvGet("history_v1")?.let {
            runCatching { historyJson.decodeFromString<List<HistoryItem>>(it) }.getOrNull()
        } ?: emptyList()

    private fun persistHistory(list: List<HistoryItem>) {
        kvPut("history_v1", historyJson.encodeToString(list))
        _state.update { it.copy(history = list) }
    }

    /** Registra (ou traz pro topo) o que comecou a assistir, pra aba Historico. */
    fun startWatching(key: String, title: String, poster: String?, url: String) {
        val rest = _state.value.history.filter { it.key != key }
        val list = (listOf(HistoryItem(key, title, poster, url)) + rest).take(30)
        persistHistory(list)
    }

    fun removeFromHistory(key: String) {
        persistHistory(_state.value.history.filter { it.key != key })
        kvRemove("pos_$key")
    }

    // ---- Minha lista (favoritos) ----

    private fun loadFavorites(): List<HistoryItem> =
        kvGet("favorites_v1")?.let {
            runCatching { historyJson.decodeFromString<List<HistoryItem>>(it) }.getOrNull()
        } ?: emptyList()

    private fun persistFavorites(list: List<HistoryItem>) {
        kvPut("favorites_v1", historyJson.encodeToString(list))
        _state.update { it.copy(favorites = list) }
    }

    /** Adiciona/remove da Minha lista. Reflete no detalhe aberto. */
    fun toggleFavorite(key: String, title: String, poster: String?, url: String) {
        val exists = _state.value.favorites.any { it.key == key }
        val list = if (exists) _state.value.favorites.filter { it.key != key }
                   else listOf(HistoryItem(key, title, poster, url)) + _state.value.favorites
        persistFavorites(list)
        _state.update { st ->
            val d = st.detail
            if (d != null && d.favKey == key) st.copy(detail = d.copy(favorite = !exists)) else st
        }
    }

    // ---- Tela inicial (estilo Netflix) ----

    /** Monta hero + trilhos a partir das primeiras categorias de filmes. */
    private fun loadHome() {
        val c = client ?: return
        if (_state.value.homeShelves.isNotEmpty() || _state.value.homeLoading) return
        _state.update { it.copy(homeLoading = true) }
        viewModelScope.launch {
            try {
                val cats = c.vodCategories().take(8)
                val shelves = mutableListOf<Shelf>()
                for (cat in cats) {
                    val items = runCatching { c.vodStreams(cat.categoryId) }.getOrNull().orEmpty()
                    if (items.isNotEmpty()) shelves.add(Shelf(cat.categoryName, items.take(20)))
                    if (shelves.size >= 6) break
                }
                val hero = shelves.firstOrNull()?.items?.firstOrNull { !it.streamIcon.isNullOrBlank() }
                    ?: shelves.firstOrNull()?.items?.firstOrNull()
                _state.update { it.copy(homeLoading = false, homeShelves = shelves, hero = hero) }
            } catch (e: Throwable) {
                _state.update { it.copy(homeLoading = false, error = e.message) }
            }
        }
    }

    override fun onCleared() {
        client?.close()
    }
}
