# MedX Player

Android Kotlin library for audio and video playback on top of AndroidX Media3 (ExoPlayer).

## What it serves

| Feature | API |
|---|---|
| Simple audio player (in-process) | `MedXAudioPlayer` |
| Audio + foreground service + notification (MediaSession) | `MedXMediaSessionService` + `MedXMediaSessionServicePlayer` |
| Video player | `MedXVideoPlayer` |
| Video quality detection / manual selection (HLS `.m3u8`, etc.) | `MedXVideoPlayer` + `VideoQuality` |
| Time formatting helpers | `MedxPlayerUtilities` |
| Subtitle | Coming soon |
| Live streaming helpers | Coming soon |

Public packages consumers should use:
- `com.fadlurahmanfdev.medx_player.api` — entry-point classes
- `com.fadlurahmanfdev.medx_player.domain.contract` — interfaces / listeners
- `com.fadlurahmanfdev.medx_player.domain.model` — models (`VideoQuality`)
- `com.fadlurahmanfdev.medx_player.domain.enums` — `MedxPlayerState`, `MedxPlaybackAction`
- `com.fadlurahmanfdev.medx_player.domain.exception` — `MedxException`

Do not depend on `internal` packages; they are not part of the public contract.

## Requirements

- Android `minSdk = 23`
- Kotlin / JVM target `17`
- AndroidX Media3 (pulled transitively via this library)

## Installation

```kotlin
implementation("com.fadlurahmanfdev:medx_player:2.0.0")
```

## Build a MediaItem

All players work with Media3 `MediaItem` first.

```kotlin
val mediaItems = listOf(
    MediaItem.Builder()
        .setMediaId("song-1")
        .setUri("https://example.com/audio.mp3") // also: file/content/resource URI
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle("My Song")
                .setArtist("My Artist")
                .setAlbumTitle("My Collection")
                .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                .build()
        )
        .build()
)
```

## Minimal audio example

```kotlin
class AudioActivity : AppCompatActivity(), IMedXPlayerListener {
    private lateinit var player: MedXAudioPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = MedXAudioPlayer(this)
        player.initialize(this)

        player.setMediaItems(mediaItems)
        player.prepare(playWhenReady = true) // true = auto-play after prepare
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        // Update play/pause UI
    }

    override fun onPositionChanged(position: Long) {
        // Update seek bar / time label
        // MedxPlayerUtilities.formatDuration(position)
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
```

## Minimal video example

```kotlin
class VideoActivity : AppCompatActivity() {
    private lateinit var player: MedXVideoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        player = MedXVideoPlayer(this)
        player.initialize(object : IMedXVideoPlayerListener {
            override fun onQualityTrackChanged(qualities: List<VideoQuality>) {
                // Show qualities in dialog/spinner (e.g. quality.toDisplayLabel() -> "720p")
            }

            override fun onQualityChanged(selectedQuality: VideoQuality?) {
                // null = Auto adaptive selection
            }
        })

        // Attach surface
        playerView.player = player.exoPlayer

        player.setMediaItems(videoItems) // progressive or HLS (.m3u8)
        player.prepare(playWhenReady = true)

        // Optional: force a quality from getAvailableVideoQualities()
        // player.selectVideoQuality(qualities[0])
        // player.clearVideoQualityOverride() // back to Auto
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
```

## Minimal MediaSession (foreground + notification) example

### 1) Create your service

```kotlin
class AppMediaSessionService : MedXMediaSessionService() {
    override val sessionId: String = "audio_session" // any stable unique id
}
```

### 2) Register in `AndroidManifest.xml`

```xml
<service
    android:name=".domain.service.AppMediaSessionService"
    android:exported="false"
    android:foregroundServiceType="mediaPlayback" />
```

### 3) Connect from Activity / Fragment

```kotlin
val sessionToken = SessionToken(
    applicationContext,
    ComponentName(applicationContext, AppMediaSessionService::class.java)
)
val controllerFuture = MediaController.Builder(applicationContext, sessionToken).buildAsync()
controllerFuture.addListener({
    val controller = controllerFuture.get()
    val servicePlayer = MedXMediaSessionServicePlayer(applicationContext, controller)
    servicePlayer.initialize(object : IMedXMediaSessionListener {})

    // Re-enter UI while service is still playing: restore metadata + position updates.
    if (servicePlayer.hasMediaItems()) {
        servicePlayer.syncPlaybackState()
    } else {
        servicePlayer.setMediaItems(mediaItems)
        servicePlayer.prepare(playWhenReady = true)
    }
}, MoreExecutors.directExecutor())
```

## Public API map (quick)

- **Controls**: `prepare(playWhenReady)`, `play()`, `pause()`, `stop()`, `release()`, `seekTo(...)`, next/previous
- **Queue**: `setMediaItems(...)`, `addMediaItems(...)` (+ video `setMediaSources` / `addMediaSources`)
- **State**: `position`, `duration`, `isPlaying`, `hasNextMediaItem()`, `hasPreviousMediaItem()`
- **Video quality**: `getAvailableVideoQualities()`, `selectVideoQuality(...)`, `clearVideoQualityOverride()`
- **Listeners**: `IMedXPlayerListener`, `IMedXVideoPlayerListener`, `IMedXMediaSessionListener`
- **Utils**: `MedxPlayerUtilities.formatDuration(ms)`, `formatToReadableTime(ms)`

## Where to see full usage

Sample app module `app/`:
- `SimpleAudioPlayerActivity` — audio + queue + seekbar
- `SimpleVideoPlayerActivity` — video + quality picker
- `ForegroundServiceAudioPlayerActivityV2` — MediaSession foreground playback
- `SelectionFeatureActivity` — feature entry list
