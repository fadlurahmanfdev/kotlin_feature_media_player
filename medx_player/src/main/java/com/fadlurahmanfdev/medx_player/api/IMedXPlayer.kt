package com.fadlurahmanfdev.medx_player.api


interface IMedXPlayer : IMedXPlayerController, IMedXQueueController, IMedXNavigator {
    val position: Long
    val duration: Long
    val isPlaying: Boolean
}