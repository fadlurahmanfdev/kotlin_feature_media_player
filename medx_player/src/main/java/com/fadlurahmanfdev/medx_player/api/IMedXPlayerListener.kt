package com.fadlurahmanfdev.medx_player.api

import androidx.media3.common.MediaItem
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlaybackAction
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState

/**
 * Base callback contract for player state and queue updates.
 *
 * All functions have default empty implementation, so you can override only what you need.
 */
interface IMedXPlayerListener {
    /**
     * Called when playback state changes.
     *
     * @param state current playback state.
     */
    fun onPlayerStateChanged(state: MedxPlayerState) {}

    /**
     * Called when playback action is triggered by implementation.
     *
     * @param action playback action.
     */
    fun onPlaybackActionChanged(action: MedxPlaybackAction) {}

    /**
     * Called when duration of current media item is available or updated.
     *
     * @param duration duration in milliseconds.
     */
    fun onDurationChanged(duration: Long) {}

    /**
     * Called when playback position changes.
     *
     * @param position position in milliseconds.
     */
    fun onPositionChanged(position: Long) {}

    /**
     * Called when current queue item changes.
     *
     * @param mediaItem active media item, null when not available.
     * @param mediaItemIndex index of active item in queue, can be -1 if unavailable.
     */
    fun onCurrentMediaItemChanged(
        mediaItem: MediaItem?,
        mediaItemIndex: Int,
    ) {}

    /**
     * Called when queue content or current queue index changes.
     *
     * @param mediaItems queue snapshot.
     * @param currentMediaItemIndex current index in queue.
     */
    fun onQueueChanged(
        mediaItems: List<MediaItem>,
        currentMediaItemIndex: Int,
    ) {
    }

    /**
     * Called when playing state changes.
     *
     * @param isPlaying true when actively playing.
     */
    fun onIsPlayingChanged(isPlaying: Boolean) {}
}