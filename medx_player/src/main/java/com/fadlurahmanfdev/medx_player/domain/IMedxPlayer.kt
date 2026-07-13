package com.fadlurahmanfdev.medx_player.domain

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource

interface IMedxPlayer {
    var exoPlayer: ExoPlayer

    val position: Long

    val duration: Long
    val isPlaying: Boolean
    fun initialize()
    fun setMediaSources(mediaSources: List<MediaSource>)
    fun addMediaSources(mediaSources: List<MediaSource>)
    fun setMediaItems(mediaItems: List<MediaItem>)
    fun addMediaItems(mediaItems: List<MediaItem>)
    fun prepare(playWhenReady: Boolean)
    fun play()
    fun seekTo(positionMs: Long)
    fun seekTo(mediaItemIndex:Int, positionMs: Long)
    fun pause()
    fun stop()
    fun release()
    fun hasNextMediaItem(): Boolean
    fun seekToNextMediaItem()
    fun hasPreviousMediaItem(): Boolean
    fun seekToPreviousMediaItem()
}