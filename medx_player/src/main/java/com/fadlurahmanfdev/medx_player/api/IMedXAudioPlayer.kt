package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer

interface IMedXAudioPlayer : IMedXPlayer {
    fun initialize(listener: IMedXPlayerListener)
}