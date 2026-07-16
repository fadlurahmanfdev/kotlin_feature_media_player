package com.fadlurahmanfdev.medx_player.api

interface IMedXAudioPlayer : IMedXPlayer {
    fun initialize(listener: IMedXPlayerListener)
}