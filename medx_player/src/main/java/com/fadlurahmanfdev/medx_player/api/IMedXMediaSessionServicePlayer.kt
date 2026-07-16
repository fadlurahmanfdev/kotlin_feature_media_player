package com.fadlurahmanfdev.medx_player.api

interface IMedXMediaSessionServicePlayer : IMedXPlayer {
    val isConnected: Boolean
    fun <T : MedxMediaSessionService> initialize(
        listener: IMedxMediaSessionListener,
        clazz: Class<T>,
    )

    fun startListenPosition()
    fun stopListenPosition()
}