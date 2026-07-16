package com.fadlurahmanfdev.medx_player.domain.contract

interface IMedXPlayer : IMedXPlayerController, IMedXQueueController, IMedXNavigator {
    val position: Long
    val duration: Long
    val isPlaying: Boolean
}
