package com.fadlurahmanfdev.medx_player.internal.player

internal interface EnginePlayerControllerListener {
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