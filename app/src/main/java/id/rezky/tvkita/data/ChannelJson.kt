package id.rezky.tvkita.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object ChannelJson {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    @Serializable
    private data class Payload(
        val version: Int = 1,
        val channels: List<Channel>
    )

    fun decode(text: String): List<Channel> = json.decodeFromString<Payload>(text).channels

    fun encode(channels: List<Channel>): String =
        json.encodeToString(Payload(channels = channels))
}
