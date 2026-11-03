package com.fadlurahmanfdev.medx_player.domain.contract

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

/**
 * Contract for video playback with optional adaptive quality detection and manual selection.
 *
 * Use [com.fadlurahmanfdev.medx_player.api.MedXVideoPlayer] as the default implementation.
 * Supports progressive media and adaptive streams (e.g. HLS `.m3u8`) where quality tracks
 * are available.
 *
 * Attach [com.fadlurahmanfdev.medx_player.api.MedXVideoPlayer.exoPlayer] to a Media3
 * `PlayerView` for rendering.
 */
interface IMedXVideoPlayer : IMedXPlayer, IMedXVideoQueueController {
    /**
     * Initializes the underlying ExoPlayer engine, media-source helpers, and quality tracking.
     *
     * Must be called once before setting media or controlling playback.
     *
     * @param listener receives playback events plus quality track / selection callbacks.
     * Possible fill: implement [IMedXVideoPlayerListener] or pass
     * `object : IMedXVideoPlayerListener { ... }` (you must override quality callbacks;
     * base [IMedXPlayerListener] methods remain optional).
     */
    fun initialize(listener: IMedXVideoPlayerListener)

    /**
     * Returns video quality options discovered from the current tracks (e.g. HLS variants).
     *
     * @return list of [VideoQuality]; empty when tracks are not ready or the media has no
     * selectable video qualities (e.g. progressive single-quality file).
     */
    fun getAvailableVideoQualities(): List<VideoQuality>

    /**
     * Returns the currently selected manual quality override, if any.
     *
     * @return selected [VideoQuality], or `null` when using automatic adaptive selection (Auto).
     */
    fun getSelectedVideoQuality(): VideoQuality?

    /**
     * Forces playback to a specific video quality from [getAvailableVideoQualities].
     *
     * @param quality one of the items previously returned by [getAvailableVideoQualities]
     * or delivered via [IMedXVideoPlayerListener.onQualityTrackChanged].
     * Possible fill: pick by height label via [VideoQuality.toDisplayLabel] (e.g. `"720p"`, `"1080p"`).
     */
    fun selectVideoQuality(quality: VideoQuality)

    /**
     * Clears a manual quality override and returns to automatic adaptive selection (Auto).
     *
     * After this call, [getSelectedVideoQuality] returns `null` and
     * [IMedXVideoPlayerListener.onQualityChanged] is invoked with `null`.
     */
    fun clearVideoQualityOverride()
}
