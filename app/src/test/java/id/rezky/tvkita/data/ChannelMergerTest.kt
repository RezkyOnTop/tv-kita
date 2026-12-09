package id.rezky.tvkita.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelMergerTest {

    private fun channel(id: String, name: String, url: String, vararg aliases: String) = Channel(
        id = id,
        name = name,
        group = "TV Nasional",
        url = url,
        aliases = aliases.toList()
    )

    private fun remote(
        name: String,
        url: String,
        headers: Map<String, String> = emptyMap()
    ) = RemoteChannel(
        name = name,
        group = "General",
        logo = "",
        url = url,
        headers = headers
    )

    @Test
    fun `adds matching remote url as backup without changing primary`() {
        val base = listOf(channel("rcti", "RCTI", "https://primary/rcti.m3u8", "rcti"))
        val remotes = listOf(remote("RCTI HD", "https://remote/rcti.m3u8"))

        val merged = ChannelMerger.merge(base, remotes)

        assertEquals("https://primary/rcti.m3u8", merged[0].url)
        assertEquals(listOf("https://remote/rcti.m3u8"), merged[0].backups)
    }

    @Test
    fun `does not duplicate a backup that equals the primary or another backup`() {
        val base = listOf(
            channel("sctv", "SCTV", "https://primary/sctv.m3u8", "sctv")
                .copy(backups = listOf("https://remote/sctv.m3u8"))
        )
        val remotes = listOf(
            remote("SCTV HD", "https://primary/sctv.m3u8"),
            remote("SCTV", "https://remote/sctv.m3u8")
        )

        val merged = ChannelMerger.merge(base, remotes)

        assertEquals(listOf("https://remote/sctv.m3u8"), merged[0].backups)
    }

    @Test
    fun `leaves channels with no match untouched`() {
        val base = listOf(channel("tvri", "TVRI Nasional", "https://primary/tvri.m3u8", "tvri nasional"))
        val remotes = listOf(remote("TVRI Jawa Barat", "https://remote/jabar.m3u8"))

        val merged = ChannelMerger.merge(base, remotes)

        assertEquals(base[0], merged[0])
        assertFalse(merged[0].backups.contains("https://remote/jabar.m3u8"))
    }

    @Test
    fun `caps backups at the configured maximum`() {
        val base = listOf(channel("rcti", "RCTI", "https://primary/rcti.m3u8", "rcti"))
        val remotes = (1..10).map { remote("RCTI", "https://remote/$it.m3u8") }

        val merged = ChannelMerger.merge(base, remotes, maxBackups = 3)

        assertEquals(3, merged[0].backups.size)
    }

    @Test
    fun `json encode and decode round trips`() {
        val channels = listOf(
            channel("rcti", "RCTI", "https://primary/rcti.m3u8", "rcti")
                .copy(logo = "https://logo/rcti.png", backups = listOf("https://remote/rcti.m3u8"))
        )

        val decoded = ChannelJson.decode(ChannelJson.encode(channels))

        assertEquals(channels, decoded)
        assertTrue(decoded[0].backups.contains("https://remote/rcti.m3u8"))
    }

    @Test
    fun `stores headers for discovered backups`() {
        val base = listOf(channel("rcti", "RCTI", "https://primary/rcti.m3u8", "rcti"))
        val remotes = listOf(
            remote(
                "RCTI HD",
                "https://remote/rcti.m3u8",
                mapOf("User-Agent" to "UA", "Referer" to "https://ref/")
            )
        )

        val merged = ChannelMerger.merge(base, remotes)

        assertEquals(
            mapOf("User-Agent" to "UA", "Referer" to "https://ref/"),
            merged[0].backupHeaders["https://remote/rcti.m3u8"]
        )
    }

    @Test
    fun `prefers newly discovered backups over stale cached ones`() {
        val stale = (1..5).map { "https://old/$it.m3u8" }
        val base = listOf(
            channel("rcti", "RCTI", "https://primary/rcti.m3u8", "rcti")
                .copy(backups = stale)
        )
        val remotes = listOf(remote("RCTI", "https://fresh/rcti.m3u8"))

        val merged = ChannelMerger.merge(base, remotes, maxBackups = 5)

        assertEquals("https://fresh/rcti.m3u8", merged[0].backups.first())
        assertEquals(5, merged[0].backups.size)
        assertTrue(merged[0].backups.contains("https://fresh/rcti.m3u8"))
        assertFalse(merged[0].backups.contains("https://old/5.m3u8"))
    }
}
