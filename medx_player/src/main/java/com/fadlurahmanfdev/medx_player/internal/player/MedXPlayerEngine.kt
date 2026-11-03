package com.fadlurahmanfdev.medx_player.internal.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import com.fadlurahmanfdev.medx_player.internal.constant.MedxErrorConstant
import com.fadlurahmanfdev.medx_player.internal.mapper.MedXPlayerStateMapper
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger

internal class MedXPlayerEngine(private val exoPlayerFactory: MedXPlayerFactory) {
    companion object {
        private const val POSITION_UPDATE_INTERVAL_MS: Long = 500
    }

    lateinit var exoPlayer: Player
    private var enginePlayerListener: EnginePlayerListener? = null

    private val positionUpdateDispatcher = MedXPositionUpdateDispatcher(
        intervalMs = POSITION_UPDATE_INTERVAL_MS,
        onTick = {
            enginePlayerListener?.onPositionChanged(requirePlayer().currentPosition)
        }
    )

    private fun startListenPosition() {
        positionUpdateDispatcher.start()
    }

    private fun stopListenPosition() {
        positionUpdateDispatcher.stop()
    }

    fun initialize(context: Context, enginePlayerListener: EnginePlayerListener) {
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "initialize engine"
        )
        exoPlayer = exoPlayerFactory.create(context)
        this.enginePlayerListener = enginePlayerListener
        requirePlayer().addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                super.onIsPlayingChanged(isPlaying)
                MedxPlayerLogger.debug(
                    this@MedXPlayerEngine::class.java.simpleName,
                    "onIsPlayingChanged: $isPlaying"
                )
                enginePlayerListener.onIsPlayingChanged(isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)

                if (playbackState == Player.STATE_READY) {
                    MedxPlayerLogger.debug(
                        this@MedXPlayerEngine::class.java.simpleName,
                        "onPlaybackStateChanged: READY duration=${requirePlayer().duration}"
                    )
                    enginePlayerListener.onDurationChanged(requirePlayer().duration)
                }

                enginePlayerListener.onPlayerStateChanged(
                    MedXPlayerStateMapper.fromPlaybackState(
                        playbackState
                    )
                )
            }

            override fun onTracksChanged(tracks: Tracks) {
                super.onTracksChanged(tracks)
                enginePlayerListener.onTracksChanged(tracks)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                super.onMediaItemTransition(mediaItem, reason)
                val currentMediaItemIndex = requirePlayer().currentMediaItemIndex
                MedxPlayerLogger.info(
                    this@MedXPlayerEngine::class.java.simpleName,
                    "onMediaItemTransition index=$currentMediaItemIndex reason=$reason"
                )
                enginePlayerListener.onCurrentMediaItemChanged(
                    mediaItem = mediaItem,
                    mediaItemIndex = currentMediaItemIndex,
                )
                enginePlayerListener.onQueueChanged(
                    mediaItems = getQueueSnapshot(),
                    currentMediaItemIndex = currentMediaItemIndex,
                )
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                super.onTimelineChanged(timeline, reason)
                enginePlayerListener.onQueueChanged(
                    mediaItems = getQueueSnapshot(),
                    currentMediaItemIndex = requirePlayer().currentMediaItemIndex,
                )
            }
        })
    }

    val position: Long
        get() = requirePlayer().currentPosition
    val duration: Long
        get() = requirePlayer().duration
    val isPlaying: Boolean
        get() = requirePlayer().isPlaying

    fun prepare(playWhenReady: Boolean) {
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "prepare playWhenReady=$playWhenReady"
        )
        requirePlayer().playWhenReady = playWhenReady
        requirePlayer().prepare()

        if (playWhenReady) {
            startListenPosition()
        } else {
            stopListenPosition()
        }
    }

    /**
     * Emits the current playback snapshot to [enginePlayerListener].
     *
     * Media3 does not re-dispatch transition/state events for media that is already loaded,
     * so this is required when reconnecting to an active MediaSession controller.
     */
    fun syncPlaybackState() {
        val player = requirePlayer()
        val currentMediaItemIndex = player.currentMediaItemIndex
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "syncPlaybackState index=$currentMediaItemIndex isPlaying=${player.isPlaying}"
        )
        enginePlayerListener?.onCurrentMediaItemChanged(
            mediaItem = player.currentMediaItem,
            mediaItemIndex = currentMediaItemIndex,
        )
        enginePlayerListener?.onQueueChanged(
            mediaItems = getQueueSnapshot(),
            currentMediaItemIndex = currentMediaItemIndex,
        )
        val duration = player.duration
        if (duration > 0) {
            enginePlayerListener?.onDurationChanged(duration)
        }
        enginePlayerListener?.onPositionChanged(player.currentPosition)
        enginePlayerListener?.onIsPlayingChanged(player.isPlaying)
        if (player.isPlaying) {
            startListenPosition()
        } else {
            stopListenPosition()
        }
    }

    fun hasMediaItems(): Boolean = requirePlayer().mediaItemCount > 0

    fun setMediaItems(mediaItems: List<MediaItem>) {
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "setMediaItems size=${mediaItems.size}"
        )
        requirePlayer().setMediaItems(mediaItems)
    }
    fun addMediaItems(mediaItems: List<MediaItem>) {
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "addMediaItems size=${mediaItems.size}"
        )
        requirePlayer().addMediaItems(mediaItems)
    }
    fun play() {
        MedxPlayerLogger.info(this::class.java.simpleName, "play")
        requirePlayer().play()
        startListenPosition()
    }

    fun pause() {
        MedxPlayerLogger.info(this::class.java.simpleName, "pause")
        requirePlayer().pause()
        stopListenPosition()
    }

    fun seekTo(positionMs: Long) = requirePlayer().seekTo(positionMs)
    fun seekTo(mediaItemIndex: Int, positionMs: Long) =
        requirePlayer().seekTo(mediaItemIndex, positionMs)

    fun seekToNextMediaItem() = requirePlayer().seekToNextMediaItem()
    fun seekToPreviousMediaItem() = requirePlayer().seekToPreviousMediaItem()
    fun hasNextMediaItem(): Boolean = requirePlayer().hasNextMediaItem()
    fun hasPreviousMediaItem(): Boolean = requirePlayer().hasPreviousMediaItem()
    fun stop() {
        MedxPlayerLogger.info(this::class.java.simpleName, "stop")
        requirePlayer().stop()
        stopListenPosition()
        seekTo(0, 0)
        enginePlayerListener?.onPositionChanged(0)
    }

    fun release() {
        MedxPlayerLogger.info(this::class.java.simpleName, "release")
        stop()
        requirePlayer().release()
    }

    private fun getQueueSnapshot(): List<MediaItem> =
        QueueSnapshotFactory.fromPlayer(requirePlayer())

    private fun requirePlayer(): Player {
        if (!::exoPlayer.isInitialized) throw MedxErrorConstant.EXOPLAYER_NOT_INITIALIZED
        return exoPlayer
    }
}