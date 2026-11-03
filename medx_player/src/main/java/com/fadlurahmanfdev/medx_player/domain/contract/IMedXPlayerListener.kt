package com.fadlurahmanfdev.medx_player.domain.contract

import androidx.media3.common.MediaItem
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlaybackAction
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState

/**
 * Callback surface for playback events from MedX audio / media-session players.
 *
 * All methods have empty default implementations — override only what you need.
 */
interface IMedXPlayerListener {
    /**
     * Called when the player state changes.
     *
     * @param state new player state.
     * Possible values: [MedxPlayerState.IDLE], [MedxPlayerState.BUFFERING],
     * [MedxPlayerState.READY], [MedxPlayerState.ENDED].
     */
    fun onPlayerStateChanged(state: MedxPlayerState) {}

    /**
     * Called when a high-level playback action is performed.
     *
     * @param action the action that was triggered.
     * Possible values: [MedxPlaybackAction.PREPARE], [MedxPlaybackAction.PLAY],
     * [MedxPlaybackAction.PAUSE], [MedxPlaybackAction.STOP].
     */
    fun onPlaybackActionChanged(action: MedxPlaybackAction) {}

    /**
     * Called when the duration of the current media item becomes known or changes.
     *
     * @param duration duration in milliseconds.
     * Possible values: `> 0` when known; may be `0` while still resolving.
     */
    fun onDurationChanged(duration: Long) {}

    /**
     * Called periodically (and on seeks) with the current playback position.
     *
     * Useful for updating a seek bar or time label.
     *
     * @param position current position in milliseconds.
     * Possible values: `0` .. current media duration.
     */
    fun onPositionChanged(position: Long) {}

    /**
     * Called when the active media item in the queue changes.
     *
     * @param mediaItem the new current item, or `null` if the queue is cleared / empty.
     * @param mediaItemIndex zero-based index of [mediaItem] in the queue, or `-1` / invalid
     * when there is no current item.
     */
    fun onCurrentMediaItemChanged(
        mediaItem: MediaItem?,
        mediaItemIndex: Int,
    ) {}

    /**
     * Called when the queue contents or the current index change.
     *
     * @param mediaItems full current queue snapshot.
     * @param currentMediaItemIndex zero-based index of the playing item within [mediaItems].
     * Possible values: `0` .. `mediaItems.size - 1`, or invalid when the queue is empty.
     */
    fun onQueueChanged(
        mediaItems: List<MediaItem>,
        currentMediaItemIndex: Int,
    ) {
    }

    /**
     * Called when play/pause state changes.
     *
     * @param isPlaying `true` if media is advancing; `false` if paused, stopped, or idle.
     */
    fun onIsPlayingChanged(isPlaying: Boolean) {}
}
