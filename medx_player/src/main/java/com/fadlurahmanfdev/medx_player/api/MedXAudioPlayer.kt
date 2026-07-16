package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXAudioPlayer
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXPlayerListener
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerEngine
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerFactory
import com.fadlurahmanfdev.medx_player.internal.player.PublicListenerBridge

/**
 * Audio player implementation for local/resource/network [MediaItem] playback.
 *
 * @property context Android context used to initialize player engine.
 */
class MedXAudioPlayer(private val context: Context) : IMedXAudioPlayer {
    /**
     * Backing ExoPlayer instance.
     *
     * You can assign this into a custom integration if needed, but prefer using public APIs
     * in [IMedXAudioPlayer] for playback control.
     */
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

    /**
     * Initializes player engine and registers listener callback.
     *
     * @param listener listener that receives playback events.
     */
    override fun initialize(listener: IMedXPlayerListener) {
        MedxPlayerLogger.info(this::class.java.simpleName, "initialize")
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