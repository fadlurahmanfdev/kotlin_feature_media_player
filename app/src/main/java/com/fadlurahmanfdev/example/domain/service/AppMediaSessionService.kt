package com.fadlurahmanfdev.example.domain.service

import com.fadlurahmanfdev.medx_player.api.MedXMediaSessionService

class AppMediaSessionService : MedXMediaSessionService() {
    override val sessionId: String = "audio_player"
}