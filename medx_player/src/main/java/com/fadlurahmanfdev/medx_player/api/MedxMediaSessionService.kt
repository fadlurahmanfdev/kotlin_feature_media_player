package com.fadlurahmanfdev.medx_player.api

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXPlayerListener
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger

/**
 * Base foreground [MediaSessionService] that hosts an internal [MedXAudioPlayer]
 * and exposes it through a Media3 [MediaSession].
 *
 * Consumer steps:
 * 1. Subclass this service and override [sessionId]
 * 2. Register the subclass in your app `AndroidManifest.xml` with
 *    `android:foregroundServiceType="mediaPlayback"`
 * 3. Connect from UI with `MediaController` + [MedXMediaSessionServicePlayer]
 *
 * See the `app/` module (`AppMediaSessionService`) for a full example.
 */
abstract class MedXMediaSessionService : MediaSessionService() {
    /**
     * Internal audio player owned by this service session.
     *
     * Created in [onCreate]; released in [onDestroy]. Prefer driving playback from the UI
     * through [MedXMediaSessionServicePlayer] rather than calling this directly.
     */
    lateinit var medxPlayer: MedXAudioPlayer

    /**
     * MediaSession exposed to external controllers (notification, system UI,
     * [androidx.media3.session.MediaController]).
     */
    lateinit var mediaSession: MediaSession

    /**
     * Unique session identifier for this service instance.
     *
     * Possible fills: any stable non-empty string for your app, e.g. `"audio_player"`,
     * `"podcast_session"`. Keep it unique if you host multiple sessions.
     */
    abstract val sessionId: String

    override fun onCreate() {
        super.onCreate()
        MedxPlayerLogger.info(this::class.java.simpleName, "onCreate sessionId=$sessionId")
        medxPlayer = MedXAudioPlayer(applicationContext)
        medxPlayer.initialize(object : IMedXPlayerListener {})

        mediaSession = MediaSession.Builder(applicationContext, medxPlayer.exoPlayer)
            .setId(sessionId)
            .build()
    }

    override fun onDestroy() {
        MedxPlayerLogger.info(this::class.java.simpleName, "onDestroy")
        super.onDestroy()
        mediaSession.release()
        medxPlayer.release()
    }

    override fun onGetSession(p0: MediaSession.ControllerInfo): MediaSession {
        return mediaSession
    }
}
