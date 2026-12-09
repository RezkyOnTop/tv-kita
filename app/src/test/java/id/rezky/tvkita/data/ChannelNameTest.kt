package id.rezky.tvkita.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelNameTest {

    private fun channel(id: String, name: String, vararg aliases: String) = Channel(
        id = id,
        name = name,
        group = "TV Nasional",
        url = "https://example.com/$id.m3u8",
        aliases = aliases.toList()
    )

    private fun remote(name: String) = RemoteChannel(
        name = name,
        group = "General",
        logo = "",
        url = "https://example.com/remote.m3u8"
    )

    @Test
    fun `normalizes resolution and country suffixes`() {
        assertEquals("sctv", ChannelName.normalize("SCTV HD (720p)"))
        assertEquals("antv", ChannelName.normalize("ANTV (Indonesia) (720p)"))
        assertEquals("tvri nasional", ChannelName.normalize("TVRI Nasional (1080p)"))
        assertEquals("kompas tv", ChannelName.normalize("Kompas TV [Geo-blocked]"))
    }

    @Test
    fun `matches a channel to its remote stream by alias`() {
        val rcti = channel("rcti", "RCTI", "rcti")
        assertTrue(ChannelName.matches(rcti, remote("RCTI HD (1080p)")))
    }

    @Test
    fun `does not match national tvri to a regional tvri`() {
        val tvri = channel("tvri", "TVRI Nasional", "tvri nasional")
        assertFalse(ChannelName.matches(tvri, remote("TVRI Jawa Barat (720p)")))
    }

    @Test
    fun `matches using the channel name when no alias is set`() {
        val metro = channel("metro", "Metro TV")
        assertTrue(ChannelName.matches(metro, remote("Metro TV (Indonesia)")))
    }
}
