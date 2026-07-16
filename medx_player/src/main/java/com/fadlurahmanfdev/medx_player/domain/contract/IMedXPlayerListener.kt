package com.fadlurahmanfdev.medx_player.domain.contract

import androidx.media3.common.MediaItem
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlaybackAction
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState

interface IMedXPlayerListener {
    fun onPlayerStateChanged(state: MedxPlayerState) {}
    fun onPlaybackActionChanged(action: MedxPlaybackAction) {}
    fun onDurationChanged(duration: Long) {}
    fun onPositionChanged(position: Long) {}
    fun onCurrentMediaItemChanged(
        mediaItem: MediaItem?,
        mediaItemIndex: Int,
    ) {}
    fun onQueueChanged(
        mediaItems: List<MediaItem>,
        currentMediaItemIndex: Int,
    ) {
    }

    fun onIsPlayingChanged(isPlaying: Boolean) {}
}
