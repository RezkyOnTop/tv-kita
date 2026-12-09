package id.rezky.tvkita.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory

data class PlayStream(
    val url: String,
    val headers: Map<String, String> = emptyMap()
)

class ChannelPlayer(
    private val context: Context,
    private val onMessage: (String?) -> Unit
) {

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    private var streams: List<PlayStream> = emptyList()
    private var currentIndex = 0

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) onMessage(null)
            }

            override fun onPlayerError(error: PlaybackException) {
                playNext()
            }
        })
    }

    fun play(streams: List<PlayStream>) {
        this.streams = streams.filter { it.url.isNotBlank() }
        currentIndex = 0
        onMessage(if (this.streams.isEmpty()) "URL channel kosong" else null)
        startCurrent()
    }

    private fun playNext() {
        currentIndex++
        if (currentIndex < streams.size) {
            startCurrent()
        } else {
            onMessage("Channel tidak tersedia. Coba channel lain.")
        }
    }

    private fun startCurrent() {
        if (currentIndex >= streams.size) return
        val stream = streams[currentIndex]

        val httpDataSource = DefaultHttpDataSource.Factory()
            .setDefaultRequestProperties(stream.headers)
        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSource)
        val mediaSource = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(stream.url))

        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun release() {
        exoPlayer.release()
    }
}
