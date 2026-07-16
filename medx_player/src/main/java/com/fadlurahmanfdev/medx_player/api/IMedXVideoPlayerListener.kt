package com.fadlurahmanfdev.medx_player.api

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

/**
 * Listener for video playback events including quality updates.
 */
interface IMedXVideoPlayerListener : IMedXPlayerListener {
    /**
     * Called when player detects available quality tracks.
     *
     * @param qualities available quality options.
     */
    fun onQualityTrackChanged(qualities: List<VideoQuality>)

    /**
     * Called when selected quality changes.
     *
     * @param selectedQuality selected quality, null for auto mode.
     */
    fun onQualityChanged(selectedQuality: VideoQuality?)
}