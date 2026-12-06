package com.onek.tv.player

import com.onek.tv.data.SampleChannels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamUrlClassifierTest {

    @Test
    fun resolvesHlsM3u8AsDirectStream() {
        val url = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8"
        val result = StreamUrlClassifier.resolve(url)
        assertEquals(PlaybackSource.DirectStream(url), result)
    }

    @Test
    fun resolvesMp4AndIptvAsDirectStream() {
        val mp4 = "https://cdn.example.com/live/stream.mp4"
        val iptv = "http://iptv.example.com:8080/live/user/pass/123?output=ts"
        val rtsp = "rtsp://stream.example.com:554/ch1"

        assertEquals(PlaybackSource.DirectStream(mp4), StreamUrlClassifier.resolve(mp4))
        assertEquals(PlaybackSource.DirectStream(iptv), StreamUrlClassifier.resolve(iptv))
        assertEquals(PlaybackSource.DirectStream(rtsp), StreamUrlClassifier.resolve(rtsp))
    }

    @Test
    fun convertsStandardYouTubeWatchUrlToAutoplayEmbed() {
        val result = StreamUrlClassifier.resolve("https://www.youtube.com/watch?v=jfKfPfyJRdk&feature=share")
        assertEquals(
            PlaybackSource.WebEmbed(
                url = "https://www.youtube.com/embed/jfKfPfyJRdk?autoplay=1&controls=0&modestbranding=1&vq=large&enablejsapi=1",
                isYouTube = true
            ),
            result
        )
    }

    @Test
    fun convertsShortYoutuBeUrlToAutoplayEmbed() {
        val result = StreamUrlClassifier.resolve("https://youtu.be/jfKfPfyJRdk")
        assertEquals(
            PlaybackSource.WebEmbed(
                url = "https://www.youtube.com/embed/jfKfPfyJRdk?autoplay=1&controls=0&modestbranding=1&vq=large&enablejsapi=1",
                isYouTube = true
            ),
            result
        )
    }

    @Test
    fun convertsYouTubeLivePathToAutoplayEmbed() {
        val result = StreamUrlClassifier.resolve("https://www.youtube.com/live/jfKfPfyJRdk?si=abc")
        assertEquals(
            PlaybackSource.WebEmbed(
                url = "https://www.youtube.com/embed/jfKfPfyJRdk?autoplay=1&controls=0&modestbranding=1&vq=large&enablejsapi=1",
                isYouTube = true
            ),
            result
        )
    }

    @Test
    fun preservesYouTubeChannelLiveStreamEmbed() {
        val result = StreamUrlClassifier.resolve(
            "https://www.youtube.com/embed/live_stream?channel=UCNye-wNBqNL5ZzHSJj3l8Bg"
        )
        assertEquals(
            PlaybackSource.WebEmbed(
                url = "https://www.youtube.com/embed/live_stream?channel=UCNye-wNBqNL5ZzHSJj3l8Bg&autoplay=1&controls=0&modestbranding=1&vq=large&enablejsapi=1",
                isYouTube = true
            ),
            result
        )
    }

    @Test
    fun resolvesGenericWebVideoPageAsWebEmbed() {
        val url = "https://player.twitch.tv/?channel=nasa&parent=localhost"
        val result = StreamUrlClassifier.resolve(url)
        assertEquals(PlaybackSource.WebEmbed(url = url, isYouTube = false), result)
    }

    @Test
    fun sampleChannelsUseDirectHlsStreams() {
        val sources = SampleChannels.defaultList.map { StreamUrlClassifier.resolve(it.url) }
        assertEquals(26, SampleChannels.defaultList.size)
        assertTrue(sources.all { it is PlaybackSource.DirectStream })
    }
}
