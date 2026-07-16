package com.fadlurahmanfdev.medx_player.internal.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import com.fadlurahmanfdev.medx_player.internal.constant.MedxErrorConstant
import com.fadlurahmanfdev.medx_player.internal.mapper.MedXPlayerStateMapper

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
        exoPlayer = exoPlayerFactory.create(context)
        this.enginePlayerListener = enginePlayerListener
        requirePlayer().addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                super.onIsPlayingChanged(isPlaying)
                enginePlayerListener.onIsPlayingChanged(isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)

                if (playbackState == Player.STATE_READY) {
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
        requirePlayer().playWhenReady = playWhenReady
        requirePlayer().prepare()

        if (playWhenReady) {
            startListenPosition()
        } else {
            stopListenPosition()
        }
    }

    fun setMediaItems(mediaItems: List<MediaItem>) = requirePlayer().setMediaItems(mediaItems)
    fun addMediaItems(mediaItems: List<MediaItem>) = requirePlayer().addMediaItems(mediaItems)
    fun play() {
        requirePlayer().play()
        startListenPosition()
    }

    fun pause() {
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
        requirePlayer().stop()
        stopListenPosition()
        seekTo(0, 0)
        enginePlayerListener?.onPositionChanged(0)
    }

    fun release() {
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