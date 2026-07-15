package com.fadlurahmanfdev.medx_player.api

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.source.MediaSource

interface IMedxPlayer<T: IMedxPlayerListener> {
    val position: Long
    val duration: Long
    val isPlaying: Boolean

    fun initialize(listener: T)
    fun setMediaSources(mediaSources: List<MediaSource>)
    fun addMediaSources(mediaSources: List<MediaSource>)
    fun setMediaItems(mediaItems: List<MediaItem>)
    fun addMediaItems(mediaItems: List<MediaItem>)
    fun prepare(playWhenReady: Boolean)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(positionMs: Long)
    fun seekTo(mediaItemIndex: Int, positionMs: Long)
    fun hasNextMediaItem(): Boolean
    fun seekToNextMediaItem()
    fun hasPreviousMediaItem(): Boolean
    fun seekToPreviousMediaItem()
    fun release()
}