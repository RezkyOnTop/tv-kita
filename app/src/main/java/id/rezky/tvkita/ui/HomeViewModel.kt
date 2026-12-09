package id.rezky.tvkita.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.rezky.tvkita.data.Channel
import id.rezky.tvkita.data.FavoritesStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChannelSection(
    val title: String,
    val channels: List<Channel>
)

data class HomeUiState(
    val sections: List<ChannelSection> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val refreshing: Boolean = false,
    val message: String? = null
)

class HomeViewModel(
    private val initial: suspend () -> List<Channel>,
    private val favorites: FavoritesStore,
    private val refresher: suspend () -> List<Channel>
) : ViewModel() {

    private var channels: List<Channel> = emptyList()

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            channels = initial()
            rebuild()
        }
    }

    fun toggleFavorite(id: String) {
        val current = favorites.get()
        favorites.set(if (id in current) current - id else current + id)
        rebuild()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(refreshing = true, message = null) }
            try {
                channels = refresher()
                _state.update { it.copy(refreshing = false) }
                rebuild()
            } catch (e: Exception) {
                _state.update {
                    it.copy(refreshing = false, message = "Gagal memperbarui daftar channel")
                }
            }
        }
    }

    private fun rebuild() {
        val favoriteIds = favorites.get()
        val sections = buildList {
            val favoriteChannels = channels.filter { it.id in favoriteIds }
            if (favoriteChannels.isNotEmpty()) {
                add(ChannelSection("Favorit", favoriteChannels))
            }
            channels.groupBy { it.group }.forEach { (group, list) ->
                add(ChannelSection(group, list))
            }
        }
        _state.update { it.copy(sections = sections, favorites = favoriteIds) }
    }
}
