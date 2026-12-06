package com.onek.tv.player

import java.net.URI
import java.util.Locale

sealed class PlaybackSource {
    /** Native hardware-accelerated playback via AndroidX Media3 ExoPlayer. */
    data class DirectStream(val url: String) : PlaybackSource()

    /** Full-screen non-focusable hardware-accelerated WebView playback. */
    data class WebEmbed(
        val url: String,
        val isYouTube: Boolean
    ) : PlaybackSource()
}

object StreamUrlClassifier {

    private val directStreamSchemes = setOf("rtsp", "rtmp", "rtmps", "udp", "rtp", "mms")

    private val directStreamExtensions = listOf(
        ".m3u8",
        ".m3u",
        ".mp4",
        ".m4v",
        ".mpd",
        ".ts",
        ".webm",
        ".mkv",
        ".mov",
        ".flv",
        ".ism/manifest"
    )

    private val directStreamQueryHints = listOf(
        "output=m3u8",
        "output=hls",
        "output=ts",
        "format=m3u8",
        "format=hls",
        "type=m3u8"
    )

    private val youTubeHosts = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "music.youtube.com",
        "youtu.be",
        "www.youtu.be",
        "youtube-nocookie.com",
        "www.youtube-nocookie.com"
    )

    private val validYouTubeIdRegex = Regex("^[A-Za-z0-9_-]{11}$")

    fun resolve(rawUrl: String): PlaybackSource {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return PlaybackSource.DirectStream(trimmed)
        }

        val uri = runCatching { URI(trimmed) }.getOrNull()
        val scheme = uri?.scheme?.lowercase(Locale.US).orEmpty()
        val host = uri?.host?.lowercase(Locale.US).orEmpty()
        val path = uri?.path.orEmpty()
        val query = uri?.rawQuery.orEmpty()

        // 1. Check YouTube URLs first and normalize to full-screen auto-play embed URL
        if (host in youTubeHosts) {
            val embedUrl = toYouTubeEmbedUrl(host = host, path = path, query = query, fallback = trimmed)
            return PlaybackSource.WebEmbed(url = embedUrl, isYouTube = true)
        }

        // 2. Check direct native media protocols & stream extensions (HLS, DASH, MP4, IPTV)
        if (isDirectMediaStream(scheme = scheme, path = path, query = query, fullUrl = trimmed)) {
            return PlaybackSource.DirectStream(trimmed)
        }

        // 3. Fallback to full-screen WebView for web video links
        return PlaybackSource.WebEmbed(url = trimmed, isYouTube = false)
    }

    private fun isDirectMediaStream(
        scheme: String,
        path: String,
        query: String,
        fullUrl: String
    ): Boolean {
        if (scheme in directStreamSchemes) return true

        val lowerPath = path.lowercase(Locale.US)
        val lowerQuery = query.lowercase(Locale.US)
        val lowerFull = fullUrl.lowercase(Locale.US)

        if (directStreamExtensions.any { ext -> lowerPath.endsWith(ext) || lowerPath.contains("$ext?") }) {
            return true
        }
        if (directStreamQueryHints.any { hint -> lowerQuery.contains(hint) }) {
            return true
        }
        if (lowerFull.contains(".m3u8") || lowerFull.contains(".mp4") || lowerFull.contains(".mpd")) {
            return true
        }

        return false
    }

    private fun toYouTubeEmbedUrl(
        host: String,
        path: String,
        query: String,
        fallback: String
    ): String {
        val params = parseQueryParams(query)
        val segments = path.split('/').filter { it.isNotBlank() }

        // Already a channel-based live_stream embed (e.g. /embed/live_stream?channel=UC...)
        if (segments.size >= 2 && segments[0] == "embed" && segments[1] == "live_stream") {
            val channelId = params["channel"]
            if (!channelId.isNullOrBlank()) {
                return "https://www.youtube.com/embed/live_stream?channel=$channelId&autoplay=1&controls=0&modestbranding=1&vq=large&enablejsapi=1"
            }
        }

        val videoId: String? = when {
            // https://youtu.be/{ID}
            host == "youtu.be" || host == "www.youtu.be" -> segments.firstOrNull()
            // https://www.youtube.com/watch?v={ID}
            segments.firstOrNull() == "watch" -> params["v"]
            // https://www.youtube.com/embed/{ID}
            segments.size >= 2 && segments[0] == "embed" -> segments[1]
            // https://www.youtube.com/live/{ID}
            segments.size >= 2 && segments[0] == "live" -> segments[1]
            // https://www.youtube.com/shorts/{ID}
            segments.size >= 2 && segments[0] == "shorts" -> segments[1]
            else -> params["v"]
        }

        return if (videoId != null && validYouTubeIdRegex.matches(videoId)) {
            "https://www.youtube.com/embed/$videoId?autoplay=1&controls=0&modestbranding=1&vq=large&enablejsapi=1"
        } else {
            fallback
        }
    }

    private fun parseQueryParams(query: String): Map<String, String> {
        if (query.isBlank()) return emptyMap()
        return query.split('&')
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) return@mapNotNull null
                val key = pair.substring(0, idx)
                val value = pair.substring(idx + 1)
                key to value
            }
            .toMap()
    }
}
