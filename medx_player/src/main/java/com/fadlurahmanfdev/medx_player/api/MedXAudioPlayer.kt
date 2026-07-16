package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.internal.player.EnginePlayerListener
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerEngine
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerFactory
import com.fadlurahmanfdev.medx_player.internal.player.PublicListenerBridge

class MedXAudioPlayer(private val context: Context) : IMedXAudioPlayer {
    lateinit var exoPlayer: ExoPlayer
    private val engine = createEngine()
    internal fun createEngine(): MedXPlayerEngine {
        return MedXPlayerEngine(object : MedXPlayerFactory {
            override fun create(context: Context): Player {
                exoPlayer = ExoPlayer.Builder(context).build()
                return exoPlayer
            }
        })
    }

    private var listener: IMedXPlayerListener? = null

    override fun initialize(listener: IMedXPlayerListener) {
        this.listener = listener
        engine.initialize(
            context,
            enginePlayerListener = PublicListenerBridge(listener = listener)
        )
    }

    override val position: Long
        get() = engine.position
    override val duration: Long
        get() = engine.duration
    override val isPlaying: Boolean
        get() = engine.isPlaying

    override fun prepare(playWhenReady: Boolean) = engine.prepare(playWhenReady)
    override fun play() = engine.play()
    override fun pause() = engine.pause()
    override fun seekTo(positionMs: Long) = engine.seekTo(positionMs)
    override fun seekTo(mediaItemIndex: Int, positionMs: Long) =
        engine.seekTo(mediaItemIndex, positionMs)

    override fun seekToNextMediaItem() = engine.seekToNextMediaItem()
    override fun seekToPreviousMediaItem() = engine.seekToPreviousMediaItem()
    override fun stop() = engine.stop()
    override fun release() = engine.release()

    override fun setMediaItems(mediaItems: List<MediaItem>) = engine.setMediaItems(mediaItems)

    override fun addMediaItems(mediaItems: List<MediaItem>) = engine.addMediaItems(mediaItems)

    override fun hasNextMediaItem(): Boolean = engine.hasNextMediaItem()

    override fun hasPreviousMediaItem(): Boolean = engine.hasPreviousMediaItem()
}