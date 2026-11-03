package com.fadlurahmanfdev.medx_player.domain.contract

import androidx.media3.exoplayer.source.MediaSource

/**
 * Queue management for advanced video setups that already build Media3 [MediaSource]s
 * (HLS, DASH, progressive, etc.).
 *
 * Prefer [IMedXQueueController.setMediaItems] / [IMedXQueueController.addMediaItems] for
 * most apps; use these methods when you need full control over the media source factory.
 */
interface IMedXVideoQueueController {
    /**
     * Replaces the entire playback queue with pre-built [mediaSources].
     *
     * @param mediaSources list of Media3 [MediaSource] instances (HLS, DASH, progressive, …).
     * Possible fills: sources from Media3 `HlsMediaSource.Factory`, `DashMediaSource.Factory`,
     * `ProgressiveMediaSource.Factory`, or library conversion from [androidx.media3.common.MediaItem].
     */
    fun setMediaSources(mediaSources: List<MediaSource>)

    /**
     * Appends pre-built [mediaSources] to the end of the current queue.
     *
     * @param mediaSources list of Media3 [MediaSource] instances to append.
     * Possible fills: same as [setMediaSources].
     */
    fun addMediaSources(mediaSources: List<MediaSource>)
}
