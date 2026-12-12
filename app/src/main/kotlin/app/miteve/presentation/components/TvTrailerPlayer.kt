package app.miteve.presentation.components

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/**
 * Tráiler silenciado en loop, sin controles. El backdrop queda debajo con
 * shutter transparente: si el stream falla, se sigue viendo la imagen.
 * Solo se monta el reproductor con URLs reproducibles (http/https): los ids
 * crudos de YouTube no los reproduce ExoPlayer y su superficie taparía el
 * backdrop en negro. Ante error de playback la vista se oculta.
 */
@Composable
fun TvTrailerPlayer(
    url: String,
    muted: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!url.startsWith("http://") && !url.startsWith("https://")) {
        return
    }
    val context = LocalContext.current
    var failed by remember { mutableStateOf(false) }
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            repeatMode = Player.REPEAT_MODE_ALL
            volume = if (muted) 0f else 1f
            addListener(
                object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        failed = true
                    }
                },
            )
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(url) {
        onDispose { player.release() }
    }
    LaunchedEffect(muted) {
        player.volume = if (muted) 0f else 1f
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
                setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
            }
        },
        update = { view ->
            if (view.player !== player) {
                view.player = player
            }
            view.visibility = if (failed) android.view.View.GONE else android.view.View.VISIBLE
        },
        onRelease = { view ->
            view.player = null
        },
        modifier = modifier,
    )
}
