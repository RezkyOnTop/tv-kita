package id.rezky.tvkita.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelRepositoryTest {

    private val bundledJson = ChannelJson.encode(
        listOf(channel("rcti", "RCTI", "https://bundled/rcti.m3u8"))
    )

    private fun channel(id: String, name: String, url: String) = Channel(
        id = id,
        name = name,
        group = "TV Nasional",
        url = url,
        aliases = listOf(name.lowercase())
    )

    private fun m3u(name: String, url: String) = """
        #EXTM3U
        #EXTINF:-1 group-title="General",$name
        $url
    """.trimIndent()

    @Test
    fun `loadInitial prefers the cache when present`() = runBlocking {
        val cachedJson = ChannelJson.encode(
            listOf(channel("sctv", "SCTV", "https://cached/sctv.m3u8"))
        )
        val repo = ChannelRepository(
            bundledLoader = { bundledJson },
            cacheGet = { cachedJson },
            cachePut = {},
            fetcher = { "" }
        )

        val channels = repo.loadInitial()

        assertEquals("SCTV", channels.single().name)
        assertEquals("https://cached/sctv.m3u8", channels.single().url)
    }

    @Test
    fun `loadInitial falls back to bundled data when cache is empty`() = runBlocking {
        val repo = ChannelRepository(
            bundledLoader = { bundledJson },
            cacheGet = { null },
            cachePut = {},
            fetcher = { "" }
        )

        val channels = repo.loadInitial()

        assertEquals("RCTI", channels.single().name)
        assertEquals("https://bundled/rcti.m3u8", channels.single().url)
    }

    @Test
    fun `refresh merges remote urls, caches the result and survives one failed fetch`() = runBlocking {
        var cached: String? = null
        val repo = ChannelRepository(
            bundledLoader = { bundledJson },
            cacheGet = { cached },
            cachePut = { cached = it },
            fetcher = { url ->
                when (url) {
                    "https://source/one.m3u" -> m3u("RCTI HD", "https://remote/rcti.m3u8")
                    else -> throw RuntimeException("offline")
                }
            },
            refreshUrls = listOf("https://source/one.m3u", "https://source/two.m3u")
        )

        val channels = repo.refresh()

        assertEquals("https://bundled/rcti.m3u8", channels.single().url)
        assertTrue(channels.single().backups.contains("https://remote/rcti.m3u8"))
        assertTrue(cached != null)
        assertEquals(channels, ChannelJson.decode(cached!!))
    }
}
