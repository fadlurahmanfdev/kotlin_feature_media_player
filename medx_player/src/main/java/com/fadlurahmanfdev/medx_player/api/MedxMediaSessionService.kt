package com.fadlurahmanfdev.medx_player.api

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

abstract class MedxMediaSessionService: MediaSessionService() {

    lateinit var medxPlayer: MedxAudioPlayer
    lateinit var mediaSession: MediaSession

    abstract val sessionId:String

    override fun onCreate() {
        super.onCreate()
        medxPlayer = MedxAudioPlayer(applicationContext)
        medxPlayer.initialize(object : IMedxPlayerListener {})

        mediaSession = MediaSession.Builder(applicationContext, medxPlayer.exoPlayer)
            .setId(sessionId)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaSession.release()
        medxPlayer.release()
    }

    override fun onGetSession(p0: MediaSession.ControllerInfo): MediaSession {
        return mediaSession
    }
}