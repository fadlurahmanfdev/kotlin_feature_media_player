package com.fadlurahmanfdev.medx_player.api

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger

/**
 * Base service for foreground playback using MediaSession.
 *
 * Extend this service in your app module, provide [sessionId], then register the subclass
 * in your app manifest.
 */
abstract class MedxMediaSessionService : MediaSessionService() {
    /** Internal audio player used by this service session. */
    lateinit var medxPlayer: MedXAudioPlayer
    /** MediaSession exposed to external controllers. */
    lateinit var mediaSession: MediaSession

    /**
     * Unique session identifier for this service.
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

/**
 * Alias for [MedxMediaSessionService] with MedX naming style.
 */
typealias MedXMediaSessionService = MedxMediaSessionService