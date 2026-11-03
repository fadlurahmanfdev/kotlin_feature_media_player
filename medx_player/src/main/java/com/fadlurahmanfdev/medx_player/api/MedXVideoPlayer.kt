package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXVideoPlayer
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXVideoPlayerListener
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger
import com.fadlurahmanfdev.medx_player.internal.media_source.MedXResourceManager
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerFactory
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerEngine
import com.fadlurahmanfdev.medx_player.internal.player.MedXVideoQualityManager
import com.fadlurahmanfdev.medx_player.internal.player.PublicListenerBridge

/**
 * Video player with queue support and optional quality detection / manual quality selection.
 *
 * Supports progressive files and adaptive streams (e.g. HLS `.m3u8`). Attach [exoPlayer]
 * to a Media3 `PlayerView` after [initialize].
 *
 * Lifecycle:
 * 1. Construct with an Android [Context]
 * 2. Call [initialize] with an [IMedXVideoPlayerListener]
 * 3. `playerView.player = exoPlayer`
 * 4. [setMediaItems] / [setMediaSources] then [prepare]
 * 5. Optionally [selectVideoQuality] / [clearVideoQualityOverride]
 * 6. Call [release] when done
 *
 * @param context Android context used by the player and media-source manager.
 */
class MedXVideoPlayer(private val context: Context) : IMedXVideoPlayer {
    /**
     * Backing ExoPlayer instance used for video rendering.
     *
     * Assign to Media3 `PlayerView.player` after [initialize].
     */
    lateinit var exoPlayer: ExoPlayer
    private val engine = createExoEngine()
    private val qualityManager = MedXVideoQualityManager()
    private val medxResourceManager = MedXResourceManager()
    internal fun createExoEngine(): MedXPlayerEngine {
        return MedXPlayerEngine(object : MedXPlayerFactory {
            override fun create(context: Context): Player {
                exoPlayer = ExoPlayer.Builder(context).build()
                return exoPlayer
            }
        })
    }

    private var listener: IMedXVideoPlayerListener? = null

    @UnstableApi
    /**
     * Initializes the player engine, media-source helpers, and quality tracking.
     *
     * @param listener receives playback and quality events.
     * Possible fill: `object : IMedXVideoPlayerListener { ... }` (quality callbacks are required;
     * base playback callbacks are optional).
     */
    override fun initialize(listener: IMedXVideoPlayerListener) {
        MedxPlayerLogger.info(this::class.java.simpleName, "initialize")
        this.listener = listener
        medxResourceManager.initialize()
        engine.initialize(
            context,
            enginePlayerListener = PublicListenerBridge(
                listener = listener,
                onTracksChangedExtra = { tracks ->
                    val videoQualitySelection = qualityManager.onTracksChanged(tracks)
                    listener.onQualityTrackChanged(videoQualitySelection.availableQualities)
                    listener.onQualityChanged(videoQualitySelection.selectedQuality)
                }
            )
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

    @UnstableApi
    override fun setMediaSources(mediaSources: List<MediaSource>) =
        exoPlayer.setMediaSources(mediaSources).also {
            MedxPlayerLogger.info(
                this::class.java.simpleName,
                "setMediaSources size=${mediaSources.size}"
            )
        }

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) =
        exoPlayer.addMediaSources(mediaSources).also {
            MedxPlayerLogger.info(
                this::class.java.simpleName,
                "addMediaSources size=${mediaSources.size}"
            )
        }

    @UnstableApi
    override fun setMediaItems(mediaItems: List<MediaItem>) =
        setMediaSources(mediaItems.map { mediaItem ->
            medxResourceManager.convertMediaItemToMediaSource(
                context,
                mediaItem
            )
        })

    @UnstableApi
    override fun addMediaItems(mediaItems: List<MediaItem>) =
        addMediaSources(mediaItems.map { mediaItem ->
            medxResourceManager.convertMediaItemToMediaSource(
                context,
                mediaItem
            )
        })

    override fun hasNextMediaItem(): Boolean = engine.hasNextMediaItem()
    override fun hasPreviousMediaItem(): Boolean = engine.hasPreviousMediaItem()

    override fun getAvailableVideoQualities(): List<VideoQuality> =
        qualityManager.getAvailableQualities()

    override fun getSelectedVideoQuality(): VideoQuality? = qualityManager.getSelectedQuality()
    override fun selectVideoQuality(quality: VideoQuality) {
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "selectVideoQuality label=${quality.toDisplayLabel()}"
        )
        val selectedQuality = qualityManager.select(exoPlayer, quality)
        listener?.onQualityChanged(selectedQuality)
    }

    override fun clearVideoQualityOverride() {
        MedxPlayerLogger.info(this::class.java.simpleName, "clearVideoQualityOverride")
        qualityManager.clearSelection(exoPlayer)
        listener?.onQualityChanged(null)
    }
}
