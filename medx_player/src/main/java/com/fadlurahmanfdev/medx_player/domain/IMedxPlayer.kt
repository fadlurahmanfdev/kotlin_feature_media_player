package com.fadlurahmanfdev.medx_player.domain

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

interface IMedxPlayer {
    var exoPlayer: ExoPlayer
    fun initialize(playWhenReady: Boolean)
    fun initialize(playWhenReady: Boolean, mediaItems: List<MediaItem>)
    fun prepare()
    fun play()
    fun seekTo(position: Long)
    fun pause()
    fun stop()
    fun seekToNextAudio()
    fun seekToPreviousAudio()
}