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
 * Simple in-process audio player for local, resource, and network [MediaItem] playback.
 *
 * Lifecycle:
 * 1. Construct with an Android [Context]
 * 2. Call [initialize] with an [IMedXPlayerListener]
 * 3. [setMediaItems] / [addMediaItems] then [prepare]
 * 4. Control with [play], [pause], seek APIs
 * 5. Call [release] in `onDestroy` (or equivalent)
 *
 * For foreground-service + notification playback, prefer
 * [MedXMediaSessionService] + [MedXMediaSessionServicePlayer] instead.
 *
 * @param context Android context used to build the ExoPlayer engine
 * (Activity / Application context are both valid; Application avoids leaks if retained longer).
 */
class MedXAudioPlayer(private val context: Context) : IMedXAudioPlayer {
    /**
     * Backing ExoPlayer instance created during [initialize].
     *
     * Prefer the [IMedXAudioPlayer] APIs for control. Access this only when you need a
     * Media3-specific integration that MedX does not wrap.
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
     * Initializes the player engine and registers [listener].
     *
     * @param listener receives playback events.
     * Possible fill: Activity/Fragment implementing [IMedXPlayerListener], or
     * `object : IMedXPlayerListener { ... }` overriding only needed callbacks.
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
