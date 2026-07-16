package com.fadlurahmanfdev.medx_player.api

interface IMedXMediaSessionServicePlayer : IMedXPlayer {
    val isConnected: Boolean
    fun initialize(listener: IMedXMediaSessionListener)
}