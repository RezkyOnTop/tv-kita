package id.rezky.tvkita.data

object ChannelMerger {

    fun merge(
        base: List<Channel>,
        remotes: List<RemoteChannel>,
        maxBackups: Int = 5
    ): List<Channel> = base.map { channel ->
        val matched = remotes.filter { ChannelName.matches(channel, it) }
        val discovered = matched.map { it.url }.filter { it != channel.url }

        val backups = (discovered + channel.backups)
            .distinct()
            .filter { it != channel.url }
            .take(maxBackups)

        val headers = buildMap {
            channel.backupHeaders.forEach { (url, value) ->
                if (url in backups) put(url, value)
            }
            matched.forEach { remote ->
                if (remote.url in backups && remote.headers.isNotEmpty()) {
                    put(remote.url, remote.headers)
                }
            }
        }

        if (backups == channel.backups && headers == channel.backupHeaders) {
            channel
        } else {
            channel.copy(backups = backups, backupHeaders = headers)
        }
    }
}
