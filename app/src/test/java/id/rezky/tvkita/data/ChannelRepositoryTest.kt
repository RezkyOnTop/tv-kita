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
    fun `loadInitial keeps bundled identity and primary but takes cached backups`() = runBlocking {
        val cachedJson = ChannelJson.encode(
            listOf(
                channel("rcti", "RCTI Lama", "https://old/rcti.m3u8").copy(
                    backups = listOf("https://old/backup.m3u8"),
                    backupHeaders = mapOf(
                        "https://old/backup.m3u8" to mapOf("User-Agent" to "UA")
                    )
                )
            )
        )
        val repo = ChannelRepository(
            bundledLoader = { bundledJson },
            cacheGet = { cachedJson },
            cachePut = {},
            fetcher = { "" }
        )

        val channel = repo.loadInitial().single()

        assertEquals("RCTI", channel.name)
        assertEquals("https://bundled/rcti.m3u8", channel.url)
        assertEquals(listOf("https://old/backup.m3u8"), channel.backups)
        assertEquals(
            mapOf("User-Agent" to "UA"),
            channel.backupHeaders["https://old/backup.m3u8"]
        )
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
    fun `refresh parses and caches off the caller thread`() = runBlocking {
        var cacheThread = ""
        val repo = ChannelRepository(
            bundledLoader = { bundledJson },
            cacheGet = { null },
            cachePut = { cacheThread = Thread.currentThread().name },
            fetcher = { m3u("RCTI HD", "https://remote/rcti.m3u8") },
            refreshUrls = listOf("https://source/one.m3u")
        )

        repo.refresh()

        assertTrue("cache should run on a compute thread", cacheThread.contains("DefaultDispatcher"))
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
