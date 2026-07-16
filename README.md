# MedX Player Library

`medx_player` is an Android Kotlin library for beginner-friendly audio and video playback.

It is built on top of AndroidX Media3 and supports:
- Audio playback with queue
- Video playback with queue
- Video quality detection and manual quality selection
- Playback through `MediaSession` service

## Requirements

- Android `minSdk = 23`
- Kotlin `2.4.0` (project setting)
- Java/Kotlin target `17`

## Installation

```kotlin
implementation("com.fadlurahmanfdev:medx_player:1.0.0")
```

## Basic concept

You always work with `MediaItem` first.

```kotlin
val mediaItems = listOf(
    MediaItem.Builder()
        .setMediaId("song-1")
        .setUri("https://example.com/audio.mp3")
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
        player.prepare(playWhenReady = true)
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        // Update play/pause UI
    }

    override fun onPositionChanged(position: Long) {
        // Update seek bar
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
```

## Minimal video example

```kotlin
class VideoActivity : AppCompatActivity(), IMedXVideoPlayerListener {
    private lateinit var player: MedXVideoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        player = MedXVideoPlayer(this)
        player.initialize(this)

        // Attach player.exoPlayer to PlayerView
        // playerView.player = player.exoPlayer

        player.setMediaItems(videoItems)
        player.prepare(playWhenReady = true)
    }

    override fun onQualityTrackChanged(qualities: List<VideoQuality>) {
        // Show qualities in dialog/spinner
    }

    override fun onQualityChanged(selectedQuality: VideoQuality?) {
        // selectedQuality == null means Auto
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
```

## Minimal MediaSession service example

### 1) Create your service

```kotlin
class AppMediaSessionService : MedXMediaSessionService() {
    override val sessionId: String = "audio_session"
}
```

### 2) Register service in your app `AndroidManifest.xml`

```xml
<service
    android:name=".domain.service.AppMediaSessionService"
    android:exported="false"
    android:foregroundServiceType="mediaPlayback" />
```

### 3) Create controller-based player in Activity/Fragment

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
    servicePlayer.setMediaItems(mediaItems)
    servicePlayer.prepare(playWhenReady = true)
}, MoreExecutors.directExecutor())
```

## Where to see full usage

For complete examples (UI, queue, metadata, seekbar, quality selection), check the `app/` module:
- `SimpleAudioPlayerActivity`
- `SimpleVideoPlayerActivity`
- `ForegroundServiceAudioPlayerActivityV2`