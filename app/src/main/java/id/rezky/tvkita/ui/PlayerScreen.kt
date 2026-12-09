package id.rezky.tvkita.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.ui.PlayerView
import id.rezky.tvkita.data.Channel
import id.rezky.tvkita.player.ChannelPlayer
import id.rezky.tvkita.player.PlayStream

@Composable
fun PlayerScreen(
    channel: Channel,
    allChannels: List<Channel>,
    onBack: () -> Unit,
    onChannelChange: (Channel) -> Unit
) {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }

    val channelPlayer = remember {
        ChannelPlayer(context.applicationContext) { message = it }
    }

    val focusRequester = remember { FocusRequester() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var wasPlaying by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { channelPlayer.release() }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    wasPlaying = channelPlayer.exoPlayer.isPlaying
                    channelPlayer.exoPlayer.pause()
                }
                Lifecycle.Event.ON_START -> {
                    if (wasPlaying) {
                        channelPlayer.exoPlayer.play()
                        wasPlaying = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(channel.id) {
        channelPlayer.play(channel.playStreams())
        runCatching { focusRequester.requestFocus() }
    }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionUp -> {
                        changeChannel(allChannels, channel, -1, onChannelChange)
                        true
                    }
                    Key.DirectionDown -> {
                        changeChannel(allChannels, channel, 1, onChannelChange)
                        true
                    }
                    else -> false
                }
            }
            .focusable()
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = channelPlayer.exoPlayer
                    useController = false
                    keepScreenOn = true
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = channel.name,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = channel.group,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
            }
        }

        if (message != null) {
            Text(
                text = message.orEmpty(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = "ATAS/BAWAH ganti channel   •   BACK kembali",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 13.sp
        )
    }
}

private fun changeChannel(
    allChannels: List<Channel>,
    current: Channel,
    step: Int,
    onChannelChange: (Channel) -> Unit
) {
    if (allChannels.isEmpty()) return
    val index = allChannels.indexOfFirst { it.id == current.id }
    val base = if (index >= 0) index else 0
    val next = allChannels[(base + step + allChannels.size) % allChannels.size]
    if (next.id != current.id) onChannelChange(next)
}

private fun Channel.playStreams(): List<PlayStream> =
    listOf(PlayStream(url, headers)) +
        backups.map { backup -> PlayStream(backup, backupHeaders[backup].orEmpty()) }
