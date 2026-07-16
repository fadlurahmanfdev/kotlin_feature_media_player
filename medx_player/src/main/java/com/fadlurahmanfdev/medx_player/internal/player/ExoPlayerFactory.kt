package com.fadlurahmanfdev.medx_player.internal.player

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer

internal interface ExoPlayerFactory {
    fun create(context: Context): ExoPlayer
}