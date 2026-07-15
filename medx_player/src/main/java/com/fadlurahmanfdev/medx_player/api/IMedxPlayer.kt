package com.fadlurahmanfdev.medx_player.api

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.source.MediaSource

interface IMedxPlayer : IMedXPlayerController, IMedXQueueController, IMedXNavigator {
    val position: Long
    val duration: Long
    val isPlaying: Boolean
}

interface IMedXPlayerController {
    fun prepare(playWhenReady: Boolean)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun seekTo(mediaItemIndex: Int, positionMs: Long)
    fun seekToNextMediaItem()
    fun seekToPreviousMediaItem()
    fun stop()
    fun release()
}

interface IMedXQueueController {
    fun setMediaSources(mediaSources: List<MediaSource>)
    fun addMediaSources(mediaSources: List<MediaSource>)
    fun setMediaItems(mediaItems: List<MediaItem>)
    fun addMediaItems(mediaItems: List<MediaItem>)
}

interface IMedXNavigator {
    fun hasNextMediaItem(): Boolean
    fun hasPreviousMediaItem(): Boolean
}