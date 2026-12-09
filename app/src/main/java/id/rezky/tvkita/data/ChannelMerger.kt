package id.rezky.tvkita.data

object ChannelMerger {

    fun merge(
        base: List<Channel>,
        remotes: List<RemoteChannel>,
        maxBackups: Int = 5
    ): List<Channel> = base.map { channel ->
        val discovered = remotes
            .filter { ChannelName.matches(channel, it) }
            .map { it.url }
            .filter { it != channel.url }

        val backups = (channel.backups + discovered)
            .distinct()
            .filter { it != channel.url }
            .take(maxBackups)

        if (backups == channel.backups) channel else channel.copy(backups = backups)
    }
}
