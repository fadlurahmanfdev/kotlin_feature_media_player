package com.fadlurahmanfdev.medx_player.domain.contract

import androidx.media3.exoplayer.source.MediaSource

interface IMedXVideoQueueController {
    fun setMediaSources(mediaSources: List<MediaSource>)
    fun addMediaSources(mediaSources: List<MediaSource>)
}
