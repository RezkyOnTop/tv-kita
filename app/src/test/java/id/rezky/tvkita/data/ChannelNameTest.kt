package id.rezky.tvkita.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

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

    @Test
    fun `keeps country when it is part of the brand`() {
        assertEquals("cnn indonesia", ChannelName.normalize("CNN Indonesia HD"))
        assertEquals("cnbc indonesia", ChannelName.normalize("CNBC Indonesia"))
        assertEquals("tvri nasional", ChannelName.normalize("TVRI Nasional (1080p)"))
    }

    @Test
    fun `shipped aliases do not cross-match regional or foreign channels`() {
        val file = listOf(
            File("src/main/assets/channels.json"),
            File("app/src/main/assets/channels.json")
        ).first { it.exists() }
        val channels = ChannelJson.decode(file.readText())

        fun ch(id: String) = channels.first { it.id == id }

        assertTrue(ChannelName.matches(ch("rcti"), remote("RCTI HD (1080p)")))
        assertTrue(ChannelName.matches(ch("tvri"), remote("TVRI Nasional (1080p)")))
        assertTrue(ChannelName.matches(ch("tvri-jabar"), remote("TVRI Jawa Barat (720p)")))
        assertTrue(ChannelName.matches(ch("tvriworld"), remote("TVRI World")))
        assertTrue(ChannelName.matches(ch("cnnindonesia"), remote("CNN Indonesia HD")))
        assertTrue(ChannelName.matches(ch("cnbcindonesia"), remote("CNBC Indonesia")))

        assertFalse(ChannelName.matches(ch("tvri"), remote("TVRI Jawa Barat")))
        assertFalse(ChannelName.matches(ch("tvri"), remote("TVRI Aceh")))
        assertFalse(ChannelName.matches(ch("tvri"), remote("TVRI Sport")))
        assertFalse(ChannelName.matches(ch("tvri-jabar"), remote("TVRI Nasional")))
        assertFalse(ChannelName.matches(ch("cnnindonesia"), remote("CNN Headlines")))
        assertFalse(ChannelName.matches(ch("cnnindonesia"), remote("CNN News 18")))
        assertFalse(ChannelName.matches(ch("cnbcindonesia"), remote("CNBC Asia")))
    }
}
