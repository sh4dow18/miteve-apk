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
 * embed `youtube-nocookie` (autoplay silenciado, sin controles, en loop); las
 * URLs http(s) directas siguen en ExoPlayer; en vacío no renderiza nada. El
 * WebView no es enfocable ni clicable (bloqueador como la web) y nunca abre
 * el navegador externo. El mute/unmute de héroes y detalle se aplica por JS API.
 *
 * Autoplay real como la web (click forzado al montar + fin simulado): tras
 * onReady se fuerza `playVideo()` y si el player queda CUED se reintenta en
 * onStateChange. Sin gesto del usuario YouTube no permite sonido: el tráiler
 * siempre arranca muteado. Desmutear por JS (`setTrailerMuted(false)`) queda
 * bloqueado por la política de autoplay (sin gesto *dentro* del documento);
 * por eso al pedir audio (tap del botón de volumen = gesto del usuario) se
 * recarga el embed ya sin mute, para que arranque con sonido. Silenciar sí
 * funciona por JS y no recarga.
 *
 * El WebView no es enfocable ni clicable: fondo decorativo como en la web,
 * en móvil y TV (el tap del botón nativo de volumen va fuera del WebView).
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
    if (url.startsWith("http://") || url.startsWith("https://")) {
        ExoDirectTrailer(url = url, muted = muted, modifier = modifier)
        return
    }
    YoutubeEmbedTrailer(
        videoId = url.trim().substringBefore("&").substringBefore("?"),
        muted = muted,
        modifier = modifier,
    )
}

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
                    isFocusable = false
                    isFocusableInTouchMode = false
                    isClickable = false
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

private fun youtubeEmbedHtml(videoId: String, startUnmuted: Boolean = false): String = """
    <!DOCTYPE html>
    <html><head><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <style>html,body{margin:0;padding:0;background:transparent;overflow:hidden}
    iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0}</style>
    </head><body>
    <div id="p"></div>
    <script>
    var ytPlayer=null;var wantMute=${if (startUnmuted) "false" else "true"};
    function onYouTubeIframeAPIReady(){
      ytPlayer=new YT.Player('p',{width:'100%',height:'100%',videoId:'$videoId',
        playerVars:{autoplay:1,controls:0,rel:0,playsinline:1,modestbranding:1,
          loop:1,playlist:'$videoId',fs:0,iv_load_policy:3,disablekb:1},
        events:{onReady:function(){if(wantMute){ytPlayer.mute();}else{ytPlayer.unMute();}
            try{ytPlayer.playVideo();}catch(e){}},
          onStateChange:function(e){if(e&&e.data===5){
            try{ytPlayer.playVideo();}catch(_){}}}}});
    }
    function setTrailerMuted(m){wantMute=m;
      if(ytPlayer&&ytPlayer.mute){if(m){ytPlayer.mute();}else{ytPlayer.unMute();}}}
    var tag=document.createElement('script');
    tag.src="https://www.youtube.com/iframe_api";
    document.getElementsByTagName('script')[0].parentNode.insertBefore(tag,
      document.getElementsByTagName('script')[0]);
    </script></body></html>
""".trimIndent()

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
