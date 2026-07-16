package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer

interface IMedXAudioPlayer : IMedXPlayer {
    val exoPlayer: ExoPlayer
    fun initialize(listener: IMedXPlayerListener)
}