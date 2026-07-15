package com.fadlurahmanfdev.medx_player.api

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.source.MediaSource

interface IMedXQueueController {
    fun setMediaSources(mediaSources: List<MediaSource>)
    fun addMediaSources(mediaSources: List<MediaSource>)
    fun setMediaItems(mediaItems: List<MediaItem>)
    fun addMediaItems(mediaItems: List<MediaItem>)
}
