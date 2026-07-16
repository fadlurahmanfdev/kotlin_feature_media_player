package com.fadlurahmanfdev.medx_player.internal.player

import androidx.media3.common.MediaItem
import androidx.media3.common.Tracks
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXPlayerListener
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState

internal class PublicListenerBridge(
    private val listener: IMedXPlayerListener,
    private val onTracksChangedExtra: ((Tracks) -> Unit)? = null,
) : EnginePlayerListener {

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        listener.onIsPlayingChanged(isPlaying)
    }

    override fun onPositionChanged(position: Long) {
        listener.onPositionChanged(position)
    }

    override fun onDurationChanged(duration: Long) {
        listener.onDurationChanged(duration)
    }

    override fun onCurrentMediaItemChanged(mediaItem: MediaItem?, mediaItemIndex: Int) {
        listener.onCurrentMediaItemChanged(mediaItem, mediaItemIndex)
    }

    override fun onQueueChanged(mediaItems: List<MediaItem>, currentMediaItemIndex: Int) {
        listener.onQueueChanged(mediaItems, currentMediaItemIndex)
    }

    override fun onPlayerStateChanged(state: MedxPlayerState) {
        listener.onPlayerStateChanged(state)
    }

    override fun onTracksChanged(tracks: Tracks) {
        onTracksChangedExtra?.invoke(tracks)
    }
}