package com.onek.tv.ui.player

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.Rect
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

private const val DESKTOP_TV_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36"

private const val YOUTUBE_REFERER = "https://www.youtube.com"

// Cap YouTube embed playback quality to SD / 480p ('large') max for low-bandwidth connections
private const val YOUTUBE_CAP_480P_JS = """
(function() {
  var attempts = 0;
  function capQuality() {
    attempts++;
    try {
      var p = document.getElementById('movie_player');
      if (p) {
        if (typeof p.setPlaybackQualityRange === 'function') {
          p.setPlaybackQualityRange('small', 'large');
        }
        if (typeof p.setPlaybackQuality === 'function') {
          p.setPlaybackQuality('large');
        }
      }
    } catch (e) {}
    if (attempts < 10) setTimeout(capQuality, 1500);
  }
  capQuality();
})();
"""

/**
 * Hardware-accelerated WebView that strictly blocks focus, D-pad key trapping,
 * and touch interception so the TV remote always controls the Compose overlay.
 */
@SuppressLint("ClickableViewAccessibility")
private class NonFocusableTvWebView(context: Context) : WebView(context) {

    init {
        isFocusable = false
        isFocusableInTouchMode = false
        isClickable = false
        isLongClickable = false
        keepScreenOn = true
        descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        setBackgroundColor(AndroidColor.BLACK)
        setOnTouchListener { _, _ -> true }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean = false

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean = false

    override fun onGenericMotionEvent(event: MotionEvent?): Boolean = false

    override fun dispatchKeyEvent(event: KeyEvent?): Boolean = false

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean = false

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean = false

    override fun requestFocus(direction: Int, previouslyFocusedRect: Rect?): Boolean = false
}

private fun loadWebTarget(webView: WebView, targetUrl: String, isYouTube: Boolean) {
    if (isYouTube) {
        webView.loadUrl(targetUrl, mapOf("Referer" to YOUTUBE_REFERER))
    } else {
        webView.loadUrl(targetUrl)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebVideoPlayer(
    url: String,
    isYouTube: Boolean,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    var isLoading by remember(url) { mutableStateOf(true) }
    var isReconnecting by remember(url) { mutableStateOf(false) }
    var reconnectTrigger by remember(url) { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<NonFocusableTvWebView?>(null) }
    var lastLoadedUrl by remember { mutableStateOf<String?>(null) }

    // Retry loading on transient web/network errors
    LaunchedEffect(reconnectTrigger, url, isYouTube) {
        if (reconnectTrigger > 0) {
            delay(4_000L)
            webViewRef?.let { view ->
                loadWebTarget(view, url, isYouTube)
            }
        }
    }

    // Keep WebView lifecycle synced with activity and release cleanly on disposal
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                onPause()
                removeAllViews()
                destroy()
            }
            webViewRef = null
            lastLoadedUrl = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                NonFocusableTvWebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        setSupportZoom(false)
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        userAgentString = DESKTOP_TV_USER_AGENT
                    }

                    // Replace Android's default grey video poster with a 1x1 black bitmap
                    webChromeClient = object : WebChromeClient() {
                        override fun getDefaultVideoPoster(): Bitmap {
                            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
                                eraseColor(AndroidColor.BLACK)
                            }
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean = false

                        override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                            super.onPageFinished(view, loadedUrl)
                            if (loadedUrl != "about:blank") {
                                isLoading = false
                                isReconnecting = false
                                if (isYouTube) {
                                    view?.evaluateJavascript(YOUTUBE_CAP_480P_JS, null)
                                }
                            }
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            super.onReceivedError(view, request, error)
                            if (request?.isForMainFrame == true) {
                                isLoading = false
                                isReconnecting = true
                                reconnectTrigger += 1
                            }
                        }
                    }

                    webViewRef = this
                    lastLoadedUrl = url
                    loadWebTarget(this, url, isYouTube)
                }
            },
            update = { webView ->
                webViewRef = webView
                if (lastLoadedUrl != url) {
                    isLoading = true
                    isReconnecting = false
                    lastLoadedUrl = url
                    webView.stopLoading()
                    loadWebTarget(webView, url, isYouTube)
                }
            }
        )

        if (isReconnecting || isLoading) {
            StreamStatusBadge(
                label = if (isReconnecting) "Reconnecting..." else "Loading...",
                isWarning = isReconnecting,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
            )
        }
    }
}
