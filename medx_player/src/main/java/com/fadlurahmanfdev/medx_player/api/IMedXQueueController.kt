package com.fadlurahmanfdev.medx_player.api

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.source.MediaSource

interface IMedXQueueController {
    fun setMediaItems(mediaItems: List<MediaItem>)
    fun addMediaItems(mediaItems: List<MediaItem>)
}
