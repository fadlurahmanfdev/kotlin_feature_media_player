package com.fadlurahmanfdev.medx_player.domain.contract

import androidx.media3.common.MediaItem

interface IMedXQueueController {
    fun setMediaItems(mediaItems: List<MediaItem>)
    fun addMediaItems(mediaItems: List<MediaItem>)
}
