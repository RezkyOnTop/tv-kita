package id.rezky.tvkita.data

object ChannelName {

    private val bracketRegex = Regex("\\[[^\\]]*]")
    private val parenRegex = Regex("\\([^)]*\\)")
    private val separatorRegex = Regex("[^a-z0-9]+")

    private val dropTokens = setOf(
        "hd", "sd", "fhd", "uhd", "4k", "8k",
        "1080p", "1080i", "720p", "720i", "576p", "576i", "480p", "360p", "240p",
        "geo", "blocked"
    )

    fun normalize(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(bracketRegex, " ")
            .replace(parenRegex, " ")

        return cleaned.split(separatorRegex)
            .filter { it.isNotBlank() && it !in dropTokens }
            .joinToString(" ")
    }

    fun keysFor(channel: Channel): Set<String> =
        (channel.aliases + channel.name)
            .map(::normalize)
            .filter { it.isNotBlank() }
            .toSet()

    fun matches(channel: Channel, remote: RemoteChannel): Boolean {
        val remoteNorm = normalize(remote.name)
        if (remoteNorm.isBlank()) return false
        return remoteNorm in keysFor(channel)
    }
}
