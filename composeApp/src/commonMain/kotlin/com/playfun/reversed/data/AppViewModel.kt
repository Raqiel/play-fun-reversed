package com.playfun.reversed.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Tab { LIVE, VOD, SERIES }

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
    val resumable: Boolean
)

data class UiState(
    val loading: Boolean = false,
    val account: XtreamAccount? = null,
    val loggedIn: Boolean = false,
    val error: String? = null,
    val tab: Tab = Tab.LIVE,
    val query: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCategory: String? = null,
    val live: List<LiveStream> = emptyList(),
    val vod: List<VodStream> = emptyList(),
    val series: List<SeriesStream> = emptyList(),
    val detail: DetailState? = null
)

class AppViewModel : ViewModel() {

    private val session = SessionStore()
    private var client: XtreamClient? = null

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
                    _state.update { it.copy(loading = false, account = acc, loggedIn = true, error = null) }
                    selectTab(Tab.LIVE)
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
    }

    fun liveUrl(s: LiveStream): String? = client?.liveUrl(s.streamId)
    fun movieUrl(s: VodStream): String? = client?.movieUrl(s.streamId, s.containerExtension)

    /** Abre a previa do filme e busca as infos (sinopse, genero, etc.). */
    fun openVodDetail(s: VodStream) {
        val c = client ?: return
        val url = c.movieUrl(s.streamId, s.containerExtension)
        _state.update {
            it.copy(
                detail = DetailState(
                    title = s.name,
                    poster = s.streamIcon,
                    rating = s.rating,
                    loadingInfo = true,
                    playUrl = url,
                    playKey = "vod_${s.streamId}",
                    resumable = true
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

    /** Retomar de onde parou: posicao salva por conteudo (em ms). */
    fun getPosition(key: String): Long = kvGet("pos_$key")?.toLongOrNull() ?: 0L

    fun savePosition(key: String, ms: Long) {
        if (ms > 1000) kvPut("pos_$key", ms.toString())
    }

    override fun onCleared() {
        client?.close()
    }
}
