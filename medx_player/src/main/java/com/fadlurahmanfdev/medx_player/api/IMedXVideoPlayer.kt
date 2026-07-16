package com.fadlurahmanfdev.medx_player.api

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

/**
 * Video player API with optional quality selection support.
 */
interface IMedXVideoPlayer : IMedXPlayer, IMedXVideoQueueController {
    /**
     * Initializes internal engine and starts sending player callbacks.
     *
     * @param listener callback receiver for playback and quality events.
     */
    fun initialize(listener: IMedXVideoPlayerListener)

    /**
     * Returns currently available video qualities discovered from active tracks.
     */
    fun getAvailableVideoQualities(): List<VideoQuality>

    /**
     * Returns selected video quality. Null means auto quality mode.
     */
    fun getSelectedVideoQuality(): VideoQuality?

    /**
     * Selects one quality from available quality tracks.
     *
     * @param quality quality to force for playback.
     */
    fun selectVideoQuality(quality: VideoQuality)

    /** Clears manual quality selection and goes back to auto mode. */
    fun clearVideoQualityOverride()
}