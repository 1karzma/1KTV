# 1KTV

A minimalistic Android TV application built in Kotlin with **Jetpack Compose for TV** (`androidx.tv.material3` & `androidx.tv.foundation`) that recreates a traditional cable TV experience with a modern frosted-glass overlay.

## Features

- **Instant Launch & Auto-Resume**: Launches straight into 100% full-screen playback (no home or splash menus), resuming the last-watched channel saved in Jetpack `DataStore` (defaulting to Channel `01`) while showing the channel guide overlay for 5 seconds of D-pad inactivity.
- **Frosted-Glass Channel Drawer**: Semi-transparent dark obsidian sidebar covering the left 30% of the screen over live video, powered by `TvLazyColumn` with minimalist white category icons, two-digit channel numbers (`01`–`05`), glowing pill-shaped focus borders, and a red dot + `LIVE` badge for the currently playing channel.
- **Bottom-Right Info Pill**: Translucent floating pill showing the active channel number, channel name, and live system clock (e.g., `02 Nature HD • 12:48 PM`) whenever the drawer opens or channels change.
- **Dual-Engine `TVPlayerView`**:
  - **Media3 ExoPlayer** for `.m3u8` (HLS), `.mpd` (DASH), `.mp4`, and IPTV links with hardware acceleration and exponential-backoff auto-reconnect on transient network drops.
  - **Hardware-Accelerated `WebView`** for YouTube Live (`youtube.com/watch?v=...`, `youtu.be/...`, `youtube.com/live/...`, `youtube.com/embed/live_stream?channel=...`) and web video links, automatically converted to auto-playing embed URLs with touch and D-pad focus strictly blocked so remote input never gets trapped inside webpages.

## Remote Controls

| Key | Drawer Hidden | Drawer Open |
| --- | --- | --- |
| `OK` / `D-Pad Center` / `Enter` | Open channel drawer & focus playing channel | Tune to focused channel |
| `D-Pad Left` | Open channel drawer & focus playing channel | Stay in drawer & reset 5s timer |
| `D-Pad Up` / `Channel Up` | Zap to next channel (shows info pill for 3s) | Navigate channel list / zap |
| `D-Pad Down` / `Channel Down` | Zap to previous channel (shows info pill for 3s) | Navigate channel list / zap |
| `Back` | Exit app | Immediately hide drawer |

## Sample Channels

Pre-populated in [`Channel.kt`](app/src/main/java/com/onek/tv/data/Channel.kt):

1. `01` **Live News** — DW English 24/7 Live HLS (`.m3u8` → ExoPlayer)
2. `02` **Nature HD** — Mux HD Reference Stream (`.m3u8` → ExoPlayer)
3. `03` **Lofi Radio** — 24/7 Lofi Girl (`youtube.com/watch?v=...` → auto-converted YouTube Embed WebView)
4. `04` **World News** — Al Jazeera English 24/7 Live (`youtube.com/embed/live_stream?...` → YouTube Embed WebView)
5. `05` **Cinema Live** — Akamai 24/7 Adaptive Live HLS (`.m3u8` → ExoPlayer)

## Running on an Android TV Emulator

1. Open `/home/onekdesktop/Documents/1K/1KTV` in **Android Studio** (Ladybug or newer, JDK 17, Android SDK 35).
2. Create or launch an **Android TV (1080p)** AVD (API 26–35).
3. Run the `app` configuration.
4. Use the emulator's D-pad / arrow keys, Enter (`OK`), and Escape (`Back`) to navigate and zap channels.
