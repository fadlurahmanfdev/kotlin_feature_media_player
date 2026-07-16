package com.fadlurahmanfdev.medx_player.internal.player

import android.content.Context
import androidx.media3.common.Player

internal interface MedXPlayerFactory {
    fun create(context: Context): Player
}