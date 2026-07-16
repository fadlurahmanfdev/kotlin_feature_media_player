package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import com.fadlurahmanfdev.medx_player.internal.player.MedxVideoQualityManager
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality
import com.fadlurahmanfdev.medx_player.internal.player.EnginePlayerListener
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerFactory
import com.fadlurahmanfdev.medx_player.internal.player.MedXPlayerEngine

class MedXVideoPlayer(private val context: Context) : IMedXVideoPlayer {
    lateinit var exoPlayer: ExoPlayer
    private val engine = createExoEngine()
    private val qualityManager = MedxVideoQualityManager()
    internal fun createExoEngine(): MedXPlayerEngine {
        return MedXPlayerEngine(object : MedXPlayerFactory {
            override fun create(context: Context): Player {
                exoPlayer = ExoPlayer.Builder(context).build()
                return exoPlayer
            }
        })
    }

    private var listener: IMedXVideoPlayerListener? = null

    override fun initialize(listener: IMedXVideoPlayerListener) {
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
            ) {
                super.onCurrentMediaItemChanged(mediaItem, mediaItemIndex)
                listener.onCurrentMediaItemChanged(mediaItem, mediaItemIndex)
            }

            override fun onQueueChanged(
                mediaItems: List<MediaItem>,
                currentMediaItemIndex: Int,
            ) {
                super.onQueueChanged(mediaItems, currentMediaItemIndex)
                listener.onQueueChanged(mediaItems, currentMediaItemIndex)
            }

            override fun onTracksChanged(tracks: Tracks) {
                super.onTracksChanged(tracks)
                val videoQualitySelection = qualityManager.onTracksChanged(tracks)
                listener.onQualityTrackChanged(videoQualitySelection.availableQualities)
                listener.onQualityChanged(videoQualitySelection.selectedQuality)
            }
        })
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
        exoPlayer.setMediaSources(mediaSources)

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) =
        exoPlayer.addMediaSources(mediaSources)

    override fun setMediaItems(mediaItems: List<MediaItem>) = engine.setMediaItems(mediaItems)

    override fun addMediaItems(mediaItems: List<MediaItem>) = engine.addMediaItems(mediaItems)
    override fun hasNextMediaItem(): Boolean = engine.hasNextMediaItem()
    override fun hasPreviousMediaItem(): Boolean = engine.hasPreviousMediaItem()

    override fun getAvailableVideoQualities(): List<VideoQuality> = qualityManager.getAvailableQualities()
    override fun getSelectedVideoQuality(): VideoQuality? = qualityManager.getSelectedQuality()
    override fun selectVideoQuality(quality: VideoQuality) {
        val selectedQuality = qualityManager.select(exoPlayer, quality)
        listener?.onQualityChanged(selectedQuality)
    }

    override fun clearVideoQualityOverride() {
        qualityManager.clearSelection(exoPlayer)
        listener?.onQualityChanged(null)
    }
}