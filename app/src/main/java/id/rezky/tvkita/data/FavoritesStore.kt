package id.rezky.tvkita.data

interface FavoritesStore {
    fun get(): Set<String>
    fun set(ids: Set<String>)
}
