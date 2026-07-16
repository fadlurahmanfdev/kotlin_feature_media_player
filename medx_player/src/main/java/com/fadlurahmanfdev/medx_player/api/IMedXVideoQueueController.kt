package com.fadlurahmanfdev.medx_player.api

import androidx.media3.exoplayer.source.MediaSource

/**
 * Queue operations for video players when you already have [MediaSource].
 */
interface IMedXVideoQueueController {
    /**
     * Replaces current queue with media sources.
     *
     * @param mediaSources new queue of media sources.
     */
    fun setMediaSources(mediaSources: List<MediaSource>)

    /**
     * Appends media sources to current queue.
     *
     * @param mediaSources media sources to append.
     */
    fun addMediaSources(mediaSources: List<MediaSource>)
}
