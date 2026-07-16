package com.fadlurahmanfdev.medx_player.api

import androidx.media3.exoplayer.ExoPlayer


interface IMedXPlayer : IMedXPlayerController, IMedXQueueController, IMedXNavigator {
    val position: Long
    val duration: Long
    val isPlaying: Boolean
}