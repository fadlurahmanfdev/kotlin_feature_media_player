package com.fadlurahmanfdev.medx_player.domain.contract

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

/**
 * Listener for video playback events, including adaptive quality track updates.
 *
 * Extends [IMedXPlayerListener]; quality callbacks must be implemented by the consumer.
 */
interface IMedXVideoPlayerListener : IMedXPlayerListener {
    /**
     * Called when available video quality tracks are discovered or refreshed
     * (e.g. after HLS variants load).
     *
     * @param qualities selectable qualities for the current media.
     * Possible values: empty list (no selectable tracks) or one-or-more [VideoQuality]
     * entries such as 360p / 720p / 1080p (see [VideoQuality.toDisplayLabel]).
     */
    fun onQualityTrackChanged(qualities: List<VideoQuality>)

    /**
     * Called when the selected quality changes (manual pick or Auto).
     *
     * @param selectedQuality the forced quality, or `null` when automatic adaptive
     * selection (Auto) is active after [IMedXVideoPlayer.clearVideoQualityOverride]
     * or before any manual selection.
     */
    fun onQualityChanged(selectedQuality: VideoQuality?)
}
