package com.fadlurahmanfdev.medx_player.domain.contract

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
