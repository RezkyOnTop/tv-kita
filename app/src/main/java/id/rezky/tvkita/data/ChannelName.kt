package id.rezky.tvkita.data

object ChannelName {

    private val dropTokens = setOf(
        "hd", "sd", "fhd", "uhd", "4k", "8k",
        "1080p", "1080i", "720p", "720i", "576p", "576i", "480p", "360p", "240p",
        "indonesia", "geo", "blocked"
    )

    fun normalize(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("\\[[^\\]]*]"), " ")
            .replace(Regex("\\([^)]*\\)"), " ")

        return cleaned.split(Regex("[^a-z0-9]+"))
            .filter { it.isNotBlank() && it !in dropTokens }
            .joinToString(" ")
    }

    fun matches(channel: Channel, remote: RemoteChannel): Boolean {
        val remoteNorm = normalize(remote.name)
        if (remoteNorm.isBlank()) return false

        val keys = (channel.aliases + channel.name)
            .map(::normalize)
            .filter { it.isNotBlank() }

        return keys.any { key ->
            remoteNorm == key ||
                remoteNorm.startsWith("$key ") ||
                key.startsWith("$remoteNorm ")
        }
    }
}
