package id.rezky.tvkita.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class ChannelPlayer(
    context: Context,
    private val onMessage: (String?) -> Unit
) {

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    private var urls: List<String> = emptyList()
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

    fun play(urls: List<String>) {
        this.urls = urls.filter { it.isNotBlank() }
        currentIndex = 0
        onMessage(if (this.urls.isEmpty()) "URL channel kosong" else null)
        startCurrent()
    }

    private fun playNext() {
        currentIndex++
        if (currentIndex < urls.size) {
            startCurrent()
        } else {
            onMessage("Channel tidak tersedia. Coba channel lain.")
        }
    }

    private fun startCurrent() {
        if (currentIndex >= urls.size) return
        exoPlayer.setMediaItem(MediaItem.fromUri(urls[currentIndex]))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun release() {
        exoPlayer.release()
    }
}
