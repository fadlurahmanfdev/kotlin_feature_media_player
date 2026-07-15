package com.fadlurahmanfdev.medx_player.internal.media_source

import androidx.media3.common.MediaItem
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.source.MediaSource

fun interface IMedxMediaSourceFactory {
    fun create(
        mediaItem: MediaItem,
        cacheDataSourceFactory: CacheDataSource.Factory,
    ): MediaSource
}
