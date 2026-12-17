package app.miteve.presentation.components

import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.JavascriptInterface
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

/**
 * Trailer mirroring the web: raw YouTube ids go in a WebView with the
 * embed `youtube-nocookie/.../embed/ID` (muted autoplay, no controls, on
 * loop); direct non-YouTube http(s) URLs stay in ExoPlayer; when empty it
 * renders nothing. The WebView is not focusable or clickable, consumes all
 * touches and the iframe has `pointer-events:none`: decorative background like on
 * the web, on mobile and TV (the native volume button tap happens outside the WebView
 * and never pauses the trailer). The hero and detail mute/unmute is applied via
 * JS API; when audio is requested (button tap = user gesture) the embed is
 * reloaded already unmuted so it starts with sound (the autoplay policy
 * blocks sound without a gesture inside the document). Muting does work
 * via JS and does not reload.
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
    // Deferred start (1500ms): on low-end TVs gives the hero
    // backdrop and first wave of posters time to finish decoding
    // before creating the WebView/ExoPlayer (lazy start at all call sites).
    var started by remember(url) { mutableStateOf(false) }
    LaunchedEffect(url) {
        delay(1500)
        started = true
    }
    if (!started) {
        return
    }
    // The caller's backdrop stays visible until the video renders its
    // first frame: without this, the YouTube WebView looks like a black
    // hole at the top of the hero during load (the hero appears to
    // start lower). Alpha 0 does not stop loading or autoplay.
    var ready by remember(url) { mutableStateOf(false) }
    val trailerModifier = modifier.alpha(if (ready) 1f else 0f)
    // YouTube (raw id or any watch/embed/shorts/youtu.be URL) always
    // to the controls-free embed; only direct non-YouTube http(s) goes to Exo.
    val youTubeId = extractYoutubeId(url)
    if (youTubeId.isNotBlank()) {
        YoutubeEmbedTrailer(
            videoId = youTubeId,
            muted = muted,
            modifier = trailerModifier,
            onReady = { ready = true },
        )
        return
    }
    if (url.startsWith("http://") || url.startsWith("https://")) {
        ExoDirectTrailer(
            url = url,
            muted = muted,
            modifier = trailerModifier,
            onReady = { ready = true },
        )
        return
    }
    YoutubeEmbedTrailer(
        videoId = url.trim().substringBefore("&").substringBefore("?").takeIf { it.length == YOUTUBE_ID_LENGTH }.orEmpty(),
        muted = muted,
        modifier = trailerModifier,
        onReady = { ready = true },
    )
}

/**
 * Extracts the 11-character id from a raw id or any YouTube
 * URL variant (watch?v=, youtu.be/, /embed/, /shorts/, /live/, /v/).
 * Returns "" if there is no valid id (then it is not YouTube).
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
    onReady: () -> Unit = {},
) {
    val currentOnReady by rememberUpdatedState(onReady)
    if (videoId.isBlank()) {
        return
    }
    var webView by remember { mutableStateOf<WebView?>(null) }
    // The volume button tap is the user gesture: when audio is requested the
    // embed is reloaded unmuted so it starts with sound. Muting
    // afterward returns to the muted embed (mute via JS does work).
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
    // key(): when switching to/from unmuted the WebView is recreated (fresh embed
    // with the right initial mute); DisposableEffect destroys the previous one.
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
                    // No focus or clicks (D-pad and touch): decorative background.
                    // isClickable=false is not enough: the WebView delivers touches
                    // to the HTML player (tap pauses). All are consumed here.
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

                        override fun onPageFinished(view: WebView?, url: String?) {
                            // Fallback: if the iframe never emits playing, the
                            // video is revealed anyway 3s after load finishes.
                            view?.postDelayed({ currentOnReady() }, 3000)
                        }
                    }
                    // The iframe reports onReady/playing via postMessage and the
                    // page script forwards it here: only then does the
                    // caller let the video show over the backdrop.
                    val self = this
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onPlaying() {
                                self.post { currentOnReady() }
                            }
                        },
                        "TrailerBridge",
                    )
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
    // mute=1 in the URL itself: muted autoplay starts on its own without a gesture.
    // controls=0 + disablekb + fs=0 + pointer-events:none + touches consumed
    // in the WebView: no tap reaches the player (no pause or controls).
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
    window.addEventListener('message',function(e){
      try{var d=typeof e.data==='string'?JSON.parse(e.data):e.data;
        if(d&&(d.event==='onReady'||(d.event==='onStateChange'&&d.info===1))&&window.TrailerBridge){window.TrailerBridge.onPlaying();}}catch(err){}
    });
    </script></body></html>
    """.trimIndent()
}

/**
 * Fallback for direct http(s) URLs: muted looping ExoPlayer, no
 * controls and with a transparent shutter (the backdrop stays underneath if it fails).
 */
@Composable
private fun ExoDirectTrailer(
    url: String,
    muted: Boolean,
    modifier: Modifier = Modifier,
    onReady: () -> Unit = {},
) {
    val context = LocalContext.current
    val currentOnReady by rememberUpdatedState(onReady)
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

                    override fun onRenderedFirstFrame() {
                        currentOnReady()
                    }

                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) currentOnReady()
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
                // No interaction: decorative background, same as the WebView.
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
