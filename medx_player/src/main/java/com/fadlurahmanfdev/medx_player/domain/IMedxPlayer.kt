package com.fadlurahmanfdev.medx_player.domain

import androidx.media3.exoplayer.ExoPlayer

interface IMedxPlayer {
    var exoPlayer: ExoPlayer

    val position: Long

    val duration: Long
    val isPlaying: Boolean
    fun initialize()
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