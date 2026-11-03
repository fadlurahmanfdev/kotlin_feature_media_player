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
 * UI-side player that delegates playback to an existing Media3 [MediaController]
 * connected to a [MedXMediaSessionService] (or subclass).
 *
 * Use this when audio must continue in a foreground service with a system notification.
 *
 * Typical flow after building a connected [MediaController]:
 * 1. Construct this player with [context] + [mediaController]
 * 2. [initialize] with an [IMedXMediaSessionListener]
 * 3. If [hasMediaItems] is true (re-entering UI), call [syncPlaybackState];
 *    otherwise [setMediaItems] + [prepare]
 * 4. Control playback with the usual play/pause/seek APIs
 *
 * @param context Android context used by the internal engine.
 * @param mediaController connected controller obtained from
 * `MediaController.Builder(context, sessionToken).buildAsync()`.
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
     * Initializes the player engine and registers [listener].
     *
     * If the controller already has media loaded, [syncPlaybackState] is called automatically
     * so the UI can restore metadata and position updates.
     *
     * @param listener receives playback events from the media session controller.
     * Possible fill: `object : IMedXMediaSessionListener { ... }` or a class implementing it.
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
        if (engine.hasMediaItems()) {
            engine.syncPlaybackState()
        }
    }

    override val isConnected: Boolean get() = mediaController.isConnected
    override val position: Long
        get() = engine.position
    override val duration: Long
        get() = engine.duration
    override val isPlaying: Boolean
        get() = engine.isPlaying

    override fun hasMediaItems(): Boolean = engine.hasMediaItems()

    override fun syncPlaybackState() = engine.syncPlaybackState()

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
