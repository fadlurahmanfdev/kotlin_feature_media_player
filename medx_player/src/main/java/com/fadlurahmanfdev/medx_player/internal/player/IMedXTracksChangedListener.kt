package com.fadlurahmanfdev.medx_player.internal.player

import androidx.media3.common.Tracks

interface IMedXTracksChangedListener {
    fun onTracksChanged(tracks: Tracks)
}