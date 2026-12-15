package app.miteve.presentation.components

import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
 * Tráiler espejo de la web: los ids crudos de YouTube van en un WebView con el
 * embed `youtube-nocookie/.../embed/ID` (autoplay silenciado, sin controles, en
 * loop); las URLs http(s) directas no-YouTube siguen en ExoPlayer; en vacío no
 * renderiza nada. El WebView no es enfocable ni clicable, consume todos los
 * toques y el iframe lleva `pointer-events:none`: fondo decorativo como en la
 * web, en móvil y TV (el tap del botón nativo de volumen va fuera del WebView
 * y nunca pausa el tráiler). El mute/unmute de héroes y detalle se aplica por
 * JS API; al pedir audio (tap del botón = gesto del usuario) se recarga el
 * embed ya sin mute para que arranque con sonido (la política de autoplay
 * bloquea el sonido sin gesto dentro del documento). Silenciar sí funciona
 * por JS y no recarga.
 */
@Composable
fun TvTrailerPlayer(
    url: String,
    muted: Boolean,
    modifier: Modifier = Modifier,
) {
    if (url.isBlank()) {
        return
    }
    // YouTube (id crudo o cualquier URL watch/embed/shorts/youtu.be) siempre
    // al embed sin controles; solo el http(s) directo no-YouTube va a Exo.
    val youTubeId = extractYoutubeId(url)
    if (youTubeId.isNotBlank()) {
        YoutubeEmbedTrailer(
            videoId = youTubeId,
            muted = muted,
            modifier = modifier,
        )
        return
    }
    if (url.startsWith("http://") || url.startsWith("https://")) {
        ExoDirectTrailer(url = url, muted = muted, modifier = modifier)
        return
    }
    YoutubeEmbedTrailer(
        videoId = url.trim().substringBefore("&").substringBefore("?").takeIf { it.length == YOUTUBE_ID_LENGTH }.orEmpty(),
        muted = muted,
        modifier = modifier,
    )
}

/**
 * Extrae el id de 11 caracteres de un id crudo o de cualquier variante de
 * URL de YouTube (watch?v=, youtu.be/, /embed/, /shorts/, /live/, /v/).
 * Devuelve "" si no hay id válido (entonces no es YouTube).
 */
fun extractYoutubeId(raw: String): String {
    val text = raw.trim()
    if (text.isBlank()) {
        return ""
    }
    if (!text.contains("://") && !text.contains("/") && !text.contains("?") && !text.contains("=")) {
        return text.substringBefore("&").takeIf { it.length == YOUTUBE_ID_LENGTH } ?: ""
    }
    val watchId = WATCH_ID_REGEX.find(text)?.groupValues?.getOrNull(1).orEmpty()
    if (watchId.isNotBlank()) {
        return watchId
    }
    val pathId = PATH_ID_REGEX.find(text)?.groupValues?.getOrNull(1).orEmpty()
        .substringBefore("?").substringBefore("&").substringBefore("/")
    if (pathId.length == YOUTUBE_ID_LENGTH) {
        return pathId
    }
    return ""
}

private const val YOUTUBE_ID_LENGTH = 11
private val WATCH_ID_REGEX = Regex("[?&]v=([A-Za-z0-9_-]{11})")
private val PATH_ID_REGEX = Regex("(?:youtu\\.be/|/embed/|/shorts/|/live/|/v/)([A-Za-z0-9_-]{11})")

@Composable
private fun YoutubeEmbedTrailer(
    videoId: String,
    muted: Boolean,
    modifier: Modifier = Modifier,
) {
    if (videoId.isBlank()) {
        return
    }
    var webView by remember { mutableStateOf<WebView?>(null) }
    // El tap del botón de volumen es el gesto del usuario: al pedir audio se
    // recarga el embed ya sin mute para que arranque con sonido. Mutear
    // después vuelve al embed silenciado (el mute por JS sí funciona).
    var startUnmuted by remember(videoId) { mutableStateOf(false) }
    LaunchedEffect(muted) {
        if (muted) {
            startUnmuted = false
            webView?.evaluateJavascript(
                "javascript:setTrailerMuted(true)",
                null,
            )
        } else {
            startUnmuted = true
        }
    }
    val html = remember(videoId, startUnmuted) { youtubeEmbedHtml(videoId, startUnmuted) }
    DisposableEffect(videoId) {
        onDispose {
            webView?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webView = null
        }
    }
    // key(): al cambiar a/desde sin-mute se recrea el WebView (embed fresco
    // con el mute inicial que toca); el DisposableEffect destruye el anterior.
    key(videoId, startUnmuted) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    // Sin foco ni clicks (D-pad y táctil): fondo decorativo.
                    // isClickable=false no basta: el WebView entrega los toques
                    // al player HTML (pausa con tap). Se consumen todos aquí.
                    isFocusable = false
                    isFocusableInTouchMode = false
                    isClickable = false
                    isLongClickable = false
                    setOnTouchListener { _, _ -> true }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean = true
                    }
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    loadDataWithBaseURL(
                        "https://www.youtube-nocookie.com",
                        html,
                        "text/html",
                        "UTF-8",
                        null,
                    )
                    webView = this
                }
            },
            modifier = modifier,
        )
    }
}

private fun youtubeEmbedHtml(videoId: String, startUnmuted: Boolean = false): String {
    // mute=1 en la propia URL: el autoplay silenciado arranca solo sin gesto.
    // controls=0 + disablekb + fs=0 + pointer-events:none + toques consumidos
    // en el WebView: ningún tap llega al player (no hay pausa ni controles).
    val muteParam = if (startUnmuted) "0" else "1"
    return """
    <!DOCTYPE html>
    <html><head><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <style>html,body{margin:0;padding:0;background:transparent;overflow:hidden}
    iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0;pointer-events:none}</style>
    </head><body>
    <iframe id="yt" src="https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&mute=$muteParam&controls=0&rel=0&modestbranding=1&loop=1&playlist=$videoId&playsinline=1&fs=0&iv_load_policy=3&disablekb=1&enablejsapi=1"
      allow="autoplay; encrypted-media" title="trailer"></iframe>
    <script>
    function setTrailerMuted(m){var f=document.getElementById('yt');
      if(!f||!f.contentWindow||!f.contentWindow.postMessage){return;}
      try{f.contentWindow.postMessage(JSON.stringify({event:'command',
        func:m?'mute':'unMute',args:[]}),'*');}catch(e){}}
    </script></body></html>
    """.trimIndent()
}

/**
 * Fallback para URLs http(s) directas: ExoPlayer silenciado en loop, sin
 * controles y con shutter transparente (el backdrop queda debajo si falla).
 */
@Composable
private fun ExoDirectTrailer(
    url: String,
    muted: Boolean,
    modifier: Modifier = Modifier,
) {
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
                // Sin interacción: fondo decorativo, igual que el WebView.
                isFocusable = false
                isFocusableInTouchMode = false
                isClickable = false
                isLongClickable = false
                setShutterBackgroundColor(AndroidColor.TRANSPARENT)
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
