package com.fadlurahmanfdev.example.domain.service

import com.fadlurahmanfdev.medx_player.service.MedxMediaSessionService

class AppMediaSessionService : MedxMediaSessionService() {
    override val sessionId: String = "audio_player"
}