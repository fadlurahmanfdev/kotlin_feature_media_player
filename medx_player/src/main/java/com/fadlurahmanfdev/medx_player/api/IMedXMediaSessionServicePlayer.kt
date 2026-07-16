package com.fadlurahmanfdev.medx_player.api

interface IMedXMediaSessionServicePlayer : IMedXPlayer {
    fun <T : MedxMediaSessionService> initialize(
        listener: IMedxMediaSessionListener,
        clazz: Class<T>,
    )
}