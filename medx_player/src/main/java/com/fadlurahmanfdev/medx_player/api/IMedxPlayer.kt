package com.fadlurahmanfdev.medx_player.api

interface IMedxPlayer : IMedXPlayerController, IMedXQueueController, IMedXNavigator {
    val position: Long
    val duration: Long
    val isPlaying: Boolean
}