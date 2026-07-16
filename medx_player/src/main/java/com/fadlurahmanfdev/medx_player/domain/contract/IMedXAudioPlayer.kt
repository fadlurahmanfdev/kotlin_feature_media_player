package com.fadlurahmanfdev.medx_player.domain.contract

interface IMedXAudioPlayer : IMedXPlayer {
    fun initialize(listener: IMedXPlayerListener)
}
