package com.onek.tv.data

import java.util.Locale

enum class ChannelIconType {
    NEWS,
    NATURE,
    MUSIC,
    WORLD,
    MOVIES,
    SPORTS,
    TECH,
    LIVE
}

data class Channel(
    val number: Int,
    val name: String,
    val url: String,
    val iconType: ChannelIconType
) {
    val formattedNumber: String
        get() = String.format(Locale.US, "%02d", number)

    val displayLabel: String
        get() = "$formattedNumber $name"
}

object SampleChannels {
    val defaultList: List<Channel> = listOf(
        // News (01-06)
        Channel(
            number = 1,
            name = "CNN",
            url = "https://d3bp6dwmpbdajl.cloudfront.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-ury0meh5m4nzm/index.m3u8",
            iconType = ChannelIconType.NEWS
        ),
        Channel(
            number = 2,
            name = "BBC News",
            url = "https://vs-cmaf-push-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_news_channel_hd/pc_hd_abr_v2.mpd",
            iconType = ChannelIconType.NEWS
        ),
        Channel(
            number = 3,
            name = "Sky News",
            url = "https://dash4.antik.sk/live/test_skynews/playlist.m3u8",
            iconType = ChannelIconType.NEWS
        ),
        Channel(
            number = 4,
            name = "Al Jazeera",
            url = "https://live-hls-apps-aje-fa.getaj.net/AJE/index.m3u8",
            iconType = ChannelIconType.WORLD
        ),
        Channel(
            number = 5,
            name = "CGTN",
            url = "https://amg00405-rakutentv-cgtn-rakuten-i9tar.amagi.tv/master.m3u8",
            iconType = ChannelIconType.WORLD
        ),
        Channel(
            number = 6,
            name = "CGTN Documentary",
            url = "https://amg00405-rakutentv-cgtndocumentary-rakuten-0ql8j.amagi.tv/master.m3u8",
            iconType = ChannelIconType.WORLD
        ),
        // Science, Wildlife & Travel (07-11)
        Channel(
            number = 7,
            name = "Curiosity NOW",
            url = "https://eafbca58.wurl.com/master/319dc4325e352117ff2ba16d22f2fb8968990c39/U2VsZWN0VFZfQ3VyaW9zaXR5Tk9XVVNfSExT/playlist.m3u8",
            iconType = ChannelIconType.TECH
        ),
        Channel(
            number = 8,
            name = "WildEarth",
            url = "https://dqga3jatxofgx.cloudfront.net/WildEarth.m3u8",
            iconType = ChannelIconType.NATURE
        ),
        Channel(
            number = 9,
            name = "Wonder",
            url = "https://lds-wonder-rakuten.amagi.tv/playlist.m3u8",
            iconType = ChannelIconType.TECH
        ),
        Channel(
            number = 10,
            name = "BBC Earth",
            url = "https://amg00793-amg00793c6-vizio-us-2670.playouts.now.amagi.tv/playlist/amg00793-bbcstudios-bbcearthaall-vizious/playlist.m3u8",
            iconType = ChannelIconType.NATURE
        ),
        Channel(
            number = 11,
            name = "BBC Travel",
            url = "https://jmp2.uk/plu-60e4519e6873180007d3cddb.m3u8",
            iconType = ChannelIconType.WORLD
        ),
        // BBC Entertainment & Comedy (12-15)
        Channel(
            number = 12,
            name = "BBC One",
            url = "https://r.eu.cdn-redge.media/livehls/oeu/mt/live/bbc_one/live.livx/playlist.m3u8",
            iconType = ChannelIconType.LIVE
        ),
        Channel(
            number = 13,
            name = "BBC Two",
            url = "https://n-5-1.eu.cdn-redge.media/livehls/oeu/mt/live/bbc_two/live.livx/playlist.m3u8",
            iconType = ChannelIconType.LIVE
        ),
        Channel(
            number = 14,
            name = "BBC Drama",
            url = "https://linear-938.frequency.stream/mt/vizio/938/hls/master/playlist.m3u8",
            iconType = ChannelIconType.MOVIES
        ),
        Channel(
            number = 15,
            name = "Just For Laughs Gags",
            url = "https://streams2.sofast.tv/ptnr-yupptv/title-JUST_FOR_LAUGHS_GAGS_YUPPTV/v1/master/611d79b11b77e2f571934fd80ca1413453772ac7/2790d143-5874-4146-bf91-9063c52b2f15/manifest.m3u8",
            iconType = ChannelIconType.MOVIES
        ),
        // Sports (16-20)
        Channel(
            number = 16,
            name = "Red Bull TV",
            url = "https://3ea22335.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWdiX1JlZEJ1bGxUVl9ITFM/playlist.m3u8",
            iconType = ChannelIconType.SPORTS
        ),
        Channel(
            number = 17,
            name = "FUEL TV",
            url = "https://amg01074-fueltv-fueltvemeaen-rakuten-b6j62.amagi.tv/hls/amagi_hls_data_rakutenAA-fueltvemeaen/CDN/master.m3u8",
            iconType = ChannelIconType.SPORTS
        ),
        Channel(
            number = 18,
            name = "beIN SPORTS XTRA",
            url = "https://bein-xtra-bein.amagi.tv/playlist.m3u8",
            iconType = ChannelIconType.SPORTS
        ),
        Channel(
            number = 19,
            name = "FIFA+",
            url = "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            iconType = ChannelIconType.SPORTS
        ),
        Channel(
            number = 20,
            name = "FIFA+ Women",
            url = "https://cffda8ff.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/U2Ftc3VuZy1nYl9GSUZBUGx1c3dvbWVuX0hMUw/playlist.m3u8",
            iconType = ChannelIconType.SPORTS
        ),
        // Homesteading, DIY, Outdoors & Food (21-26)
        Channel(
            number = 21,
            name = "This Old House",
            url = "https://thisoldhouse-2-us.roku.wurl.tv/playlist.m3u8",
            iconType = ChannelIconType.LIVE
        ),
        Channel(
            number = 22,
            name = "Tiny House Nation",
            url = "https://42bea5f2.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fVGlueUhvdXNlTmF0aW9uX0hMUw/playlist.m3u8",
            iconType = ChannelIconType.LIVE
        ),
        Channel(
            number = 23,
            name = "Outdoor America",
            url = "https://d1e354daam8g5r.cloudfront.net/playlist.m3u8",
            iconType = ChannelIconType.NATURE
        ),
        Channel(
            number = 24,
            name = "Adventure Earth",
            url = "https://a57e9c69976649b582a8d7604c00e69a.mediatailor.us-east-1.amazonaws.com/v1/master/44f73ba4d03e9607dcd9bebdcb8494d86964f1d8/RlaxxTV-eu_AdventureEarth/playlist.m3u8",
            iconType = ChannelIconType.NATURE
        ),
        Channel(
            number = 25,
            name = "HGTV (New Zealand)",
            url = "https://mediapackage-sky-hgtv-source.fullscreen.nz/index.m3u8",
            iconType = ChannelIconType.LIVE
        ),
        Channel(
            number = 26,
            name = "Tastemade",
            url = "https://rakutenaa-tm-intl-aus-rakuten-eu-n1gtg.amagi.tv/playlist/rakutenAA-tm-intl-aus-rakuten-eu/playlist.m3u8",
            iconType = ChannelIconType.LIVE
        )
    )
}
