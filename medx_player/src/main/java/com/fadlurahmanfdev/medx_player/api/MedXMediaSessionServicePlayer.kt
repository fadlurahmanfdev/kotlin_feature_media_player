package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXMediaSessionListener
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXMediaSessionServicePlayer
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerEngine
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerFactory
import com.fadlurahmanfdev.medx_player.internal.player.PublicListenerBridge

/**
 * Player implementation that delegates playback to an existing [MediaController].
 *
 * This is usually used when your playback is hosted in a foreground service via MediaSession.
 *
 * @property context Android context used by internal engine.
 * @property mediaController connected media controller from your service session.
 */
class MedXMediaSessionServicePlayer(
    private val context: Context,
    private val mediaController: MediaController,
) : IMedXMediaSessionServicePlayer {
    private val engine = createEngine()
    internal fun createEngine(): MedXPlayerEngine {
        return MedXPlayerEngine(object : MedXPlayerFactory {
            override fun create(context: Context): Player = mediaController
        })
    }

    private var listener: IMedXMediaSessionListener? = null

    /**
     * Initializes player engine and registers listener callback.
     *
     * @param listener listener that receives playback events from media session controller.
     */
    override fun initialize(listener: IMedXMediaSessionListener) {
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "initialize isConnected=${mediaController.isConnected}"
        )
        this.listener = listener
        engine.initialize(
            context,
            enginePlayerListener = PublicListenerBridge(listener = listener)
        )
    }

    override val isConnected: Boolean get() = mediaController.isConnected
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