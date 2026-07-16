package com.fadlurahmanfdev.medx_player.domain.contract

interface IMedXMediaSessionServicePlayer : IMedXPlayer {
    val isConnected: Boolean
    fun initialize(listener: IMedXMediaSessionListener)
}
