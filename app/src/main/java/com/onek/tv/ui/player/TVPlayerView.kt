package com.onek.tv.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.onek.tv.player.PlaybackSource
import com.onek.tv.player.StreamUrlClassifier

/**
 * Unified dual-engine video player for Android TV.
 * Automatically routes direct streams (.m3u8, .mp4, IPTV) to native Media3 ExoPlayer,
 * and YouTube Live / web links to a hardware-accelerated, non-focusable WebView.
 */
@Composable
fun TVPlayerView(
    url: String,
    modifier: Modifier = Modifier
) {
    val playbackSource = remember(url) { StreamUrlClassifier.resolve(url) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (playbackSource) {
            is PlaybackSource.DirectStream -> {
                ExoVideoPlayer(
                    url = playbackSource.url,
                    modifier = Modifier.fillMaxSize()
                )
            }

            is PlaybackSource.WebEmbed -> {
                WebVideoPlayer(
                    url = playbackSource.url,
                    isYouTube = playbackSource.isYouTube,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
