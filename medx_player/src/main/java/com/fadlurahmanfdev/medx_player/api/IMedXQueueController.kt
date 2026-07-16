package com.fadlurahmanfdev.medx_player.api

import androidx.media3.common.MediaItem

/**
 * Queue operations for [MediaItem]-based playback.
 */
interface IMedXQueueController {
    /**
     * Replaces the whole queue with new media items.
     *
     * @param mediaItems new queue items.
     */
    fun setMediaItems(mediaItems: List<MediaItem>)

    /**
     * Appends media items to the existing queue.
     *
     * @param mediaItems items that will be appended.
     */
    fun addMediaItems(mediaItems: List<MediaItem>)
}
