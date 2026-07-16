package com.fadlurahmanfdev.medx_player.api

interface IMedXMediaSessionServicePlayer : IMedXPlayer {
    val isConnected: Boolean
    fun <T : MedxMediaSessionService> initialize(
        listener: IMedXMediaSessionListener,
        clazz: Class<T>,
    )
}