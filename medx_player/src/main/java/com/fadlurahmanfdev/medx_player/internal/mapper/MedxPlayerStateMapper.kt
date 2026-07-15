package com.fadlurahmanfdev.medx_player.internal.mapper

import androidx.media3.common.Player
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState

object MedxPlayerStateMapper {
    fun fromPlaybackState(@Player.State playbackState: Int): MedxPlayerState {
        return when (playbackState) {
            Player.STATE_IDLE -> MedxPlayerState.IDLE
            Player.STATE_BUFFERING -> MedxPlayerState.BUFFERING
            Player.STATE_READY -> MedxPlayerState.READY
            Player.STATE_ENDED -> MedxPlayerState.ENDED
            else -> MedxPlayerState.IDLE
        }
    }
}