package com.fadlurahmanfdev.medx_player.base

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.internal.media_source.IMedxResourceManager

interface IMedxPlayer {
    val medxResourceManager: IMedxResourceManager

    var exoPlayer: ExoPlayer
    var _duration: Long
    val duration: Long
        get() = _duration
    var _position: Long
    val position: Long
        get() = _position

    var _medxPlayerState: MedxPlayerState
    val medxPlayerState: MedxPlayerState
        get() = _medxPlayerState

    var listener: IMedxPlayerListener?


    fun initialize()
    fun addListener(listener: IMedxPlayerListener)

    fun removeListener()

    fun setMediaItems(mediaItems: List<MediaItem>)
    fun prepare(playWhenReady: Boolean)
    fun play()
    fun pause()
    fun resume()
    fun stop()
    fun hasPreviousMediaItem(): Boolean
    fun skipToPreviousMediaItem()
    fun hasNextMediaItem(): Boolean
    fun skipToNextMediaItem()
    fun seekToPosition(position: Long)
    fun release()

    fun onPlayerStateChanged(state: MedxPlayerState)
}