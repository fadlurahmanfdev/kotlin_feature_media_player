package com.fadlurahmanfdev.medx_player.service

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.fadlurahmanfdev.medx_player.MedxPlayer

abstract class MedxMediaSessionService: MediaSessionService() {

    lateinit var medxPlayer: MedxPlayer
    lateinit var mediaSession: MediaSession

    abstract val sessionId:String

    override fun onCreate() {
        super.onCreate()
        medxPlayer = MedxPlayer(applicationContext)
        medxPlayer.initialize()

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