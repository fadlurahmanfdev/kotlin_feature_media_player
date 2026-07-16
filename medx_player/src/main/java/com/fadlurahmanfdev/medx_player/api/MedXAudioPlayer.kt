package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.internal.player.EnginePlayerListener
import com.fadlurahmanfdev.medx_player.internal.player.ExoPlayerFactory
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerEngineV2

class MedXAudioPlayer(private val context: Context) : IMedXAudioPlayer {
    private val engine = createEngine()
    internal fun createEngine(): MedXPlayerEngineV2 {
        return MedXPlayerEngineV2(object : ExoPlayerFactory {
            override fun create(context: Context): ExoPlayer {
                return ExoPlayer.Builder(context).build()
            }
        })
    }
    private var listener: IMedXPlayerListener? = null

    override fun initialize(listener: IMedXPlayerListener) {
        this.listener = listener
        engine.initialize(context, enginePlayerListener = object : EnginePlayerListener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                super.onIsPlayingChanged(isPlaying)
                listener.onIsPlayingChanged(isPlaying)
            }

            override fun onPositionChanged(position: Long) {
                super.onPositionChanged(position)
                listener.onPositionChanged(position)
            }

            override fun onDurationChanged(duration: Long) {
                super.onDurationChanged(duration)
                listener.onDurationChanged(duration)
            }

            override fun onCurrentMediaItemChanged(
                mediaItem: MediaItem?,
                mediaItemIndex: Int,
                uniqueIdentifier: String,
            ) {
                super.onCurrentMediaItemChanged(mediaItem, mediaItemIndex, uniqueIdentifier)
                listener.onCurrentMediaItemChanged(mediaItem, mediaItemIndex, uniqueIdentifier)
            }

            override fun onQueueChanged(
                mediaItems: List<MediaItem>,
                currentMediaItemIndex: Int,
            ) {
                super.onQueueChanged(mediaItems, currentMediaItemIndex)
                listener.onQueueChanged(mediaItems, currentMediaItemIndex)
            }

            override fun onPlayerStateChanged(state: MedxPlayerState) {
                super.onPlayerStateChanged(state)
                listener.onPlayerStateChanged(state)
            }
        })
    }

    override val exoPlayer: ExoPlayer
        get() = engine.exoPlayer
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
        engine.setMediaSources(mediaSources)

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) =
        engine.addMediaSources(mediaSources)

    override fun setMediaItems(mediaItems: List<MediaItem>) = engine.setMediaItems(mediaItems)

    override fun addMediaItems(mediaItems: List<MediaItem>) = engine.addMediaItems(mediaItems)

    override fun hasNextMediaItem(): Boolean = engine.hasNextMediaItem()

    override fun hasPreviousMediaItem(): Boolean = engine.hasPreviousMediaItem()
}