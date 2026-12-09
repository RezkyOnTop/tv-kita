package id.rezky.tvkita.data

class ChannelRepository(
    private val bundledLoader: () -> String,
    private val cacheGet: () -> String?,
    private val cachePut: (String) -> Unit,
    private val fetcher: suspend (String) -> String,
    private val refreshUrls: List<String> = DEFAULT_REFRESH_URLS
) {

    suspend fun loadInitial(): List<Channel> {
        val cached = cacheGet()
        if (cached != null) {
            val decoded = runCatching { ChannelJson.decode(cached) }.getOrNull()
            if (!decoded.isNullOrEmpty()) return decoded
        }
        return ChannelJson.decode(bundledLoader())
    }

    suspend fun refresh(): List<Channel> {
        val base = loadInitial()

        val remotes = refreshUrls.flatMap { url ->
            val body = runCatching { fetcher(url) }.getOrNull() ?: return@flatMap emptyList()
            runCatching { M3uParser.parse(body) }.getOrDefault(emptyList())
        }

        val merged = ChannelMerger.merge(base, remotes)
        cachePut(ChannelJson.encode(merged))
        return merged
    }

    companion object {
        val DEFAULT_REFRESH_URLS = listOf(
            "https://iptv-org.github.io/iptv/countries/id.m3u",
            "https://raw.githubusercontent.com/dhasap/dhanytv/main/dhanytv.m3u"
        )
    }
}
