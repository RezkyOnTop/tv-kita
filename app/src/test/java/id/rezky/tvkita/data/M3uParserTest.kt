package id.rezky.tvkita.data

import org.junit.Assert.assertEquals
import org.junit.Test

class M3uParserTest {

    @Test
    fun `parses name after last comma when attributes contain commas`() {
        val text = """
            #EXTM3U
            #EXTINF:-1 tvg-id="RCTI.id" tvg-logo="https://x/logo.png" http-user-agent="Mozilla/5.0 (Windows, NT 10.0)" group-title="General",RCTI HD (720p)
            #EXTVLCOPT:http-referrer=https://x/
            https://example.com/rcti.m3u8
        """.trimIndent()

        val result = M3uParser.parse(text)

        assertEquals(1, result.size)
        assertEquals("RCTI HD (720p)", result[0].name)
        assertEquals("General", result[0].group)
        assertEquals("https://x/logo.png", result[0].logo)
        assertEquals("https://example.com/rcti.m3u8", result[0].url)
    }

    @Test
    fun `skips comment lines and reads the url that follows`() {
        val text = """
            #EXTM3U
            #EXTINF:-1 group-title="News",CNN Indonesia
            #EXTVLCOPT:http-user-agent=Mozilla
            #EXTGRP:News
            https://example.com/cnn.m3u8
            #EXTINF:-1 group-title="News",CNBC Indonesia
            https://example.com/cnbc.m3u8
        """.trimIndent()

        val result = M3uParser.parse(text)

        assertEquals(2, result.size)
        assertEquals("https://example.com/cnn.m3u8", result[0].url)
        assertEquals("https://example.com/cnbc.m3u8", result[1].url)
    }

    @Test
    fun `ignores entries without a following url`() {
        val text = """
            #EXTM3U
            #EXTINF:-1 group-title="General",Tanpa URL
        """.trimIndent()

        assertEquals(0, M3uParser.parse(text).size)
    }

    @Test
    fun `captures user agent and referrer from attributes and vlc options`() {
        val text = """
            #EXTM3U
            #EXTINF:-1 http-user-agent="AttrAgent" http-referrer="https://attr.example/",Dens TV
            #EXTVLCOPT:http-user-agent=VlcAgent
            https://example.com/dens.m3u8
            #EXTINF:-1 http-user-agent="AttrAgent2",Dens TV 2
            #EXTVLCOPT:http-referrer=https://vlc.example/
            https://example.com/dens2.m3u8
        """.trimIndent()

        val result = M3uParser.parse(text)

        assertEquals("VlcAgent", result[0].headers["User-Agent"])
        assertEquals("https://attr.example/", result[0].headers["Referer"])
        assertEquals("AttrAgent2", result[1].headers["User-Agent"])
        assertEquals("https://vlc.example/", result[1].headers["Referer"])
    }
}
