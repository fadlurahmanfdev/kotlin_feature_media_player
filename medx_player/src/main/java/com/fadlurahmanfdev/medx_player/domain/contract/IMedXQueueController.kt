package com.fadlurahmanfdev.medx_player.domain.contract

import androidx.media3.common.MediaItem

/**
 * Queue management for [MediaItem]-based playback.
 *
 * Each [MediaItem] should typically include a URI and optional [androidx.media3.common.MediaMetadata]
 * (title, artist, album, artwork) for UI and notification display.
 */
interface IMedXQueueController {
    /**
     * Replaces the entire playback queue with [mediaItems].
     *
     * Clears any previously set items. Call [IMedXPlayerController.prepare] after this
     * to load the new queue.
     *
     * @param mediaItems non-empty preferred list of Media3 [MediaItem]s to play in order.
     * Possible URI fills: `https://...` (network), `file://...` / content URI (local),
     * or `android.resource://...` (raw/asset via resource URI).
     */
    fun setMediaItems(mediaItems: List<MediaItem>)

    /**
     * Appends [mediaItems] to the end of the current queue without clearing existing items.
     *
     * @param mediaItems list of Media3 [MediaItem]s to append.
     * Possible URI fills: same as [setMediaItems] (network, local file/content, resource URI).
     */
    fun addMediaItems(mediaItems: List<MediaItem>)
}
