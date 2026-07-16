package com.fadlurahmanfdev.medx_player.api

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.fadlurahmanfdev.medx_player.internal.constant.MedxErrorConstant
import com.fadlurahmanfdev.medx_player.internal.mapper.MedxPlayerStateMapper
import com.fadlurahmanfdev.medx_player.internal.player.MedxPositionUpdateDispatcher
import com.google.common.util.concurrent.MoreExecutors

class MedXMediaMediaSessionServicePlayer(
    private val context: Context,
) : IMedXMediaSessionServicePlayer {

    companion object {
        private const val POSITION_UPDATE_INTERVAL_MS: Long = 500
    }

    override val position: Long
        get() = requireController().currentPosition
    override val duration: Long
        get() = requireController().duration
    override val isPlaying: Boolean
        get() = requireController().isPlaying
    override val isConnected: Boolean
        get() = requireController().isConnected

    private var listener: IMedxMediaSessionListener? = null

    private lateinit var sessionToken: SessionToken
    private lateinit var mediaController: MediaController

    private val positionDispatcher =
        MedxPositionUpdateDispatcher(intervalMs = POSITION_UPDATE_INTERVAL_MS) {
            listener?.onPositionChanged(position)
        }

    override fun startListenPosition() {
        positionDispatcher.start()
    }
    override fun stopListenPosition() {
        positionDispatcher.stop()
    }

    private fun startListenPlayer() {
        requireController().addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                if (playbackState == Player.STATE_READY) {
                    listener?.onDurationChanged(requireController().duration)
                }
                listener?.onPlayerStateChanged(MedxPlayerStateMapper.fromPlaybackState(playbackState))
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                super.onIsPlayingChanged(isPlaying)
                listener?.onIsPlayingChanged(isPlaying)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                super.onMediaItemTransition(mediaItem, reason)
                val currentMediaItemIndex = requireController().currentMediaItemIndex
                listener?.onCurrentMediaItemChanged(
                    mediaItem = mediaItem,
                    mediaItemIndex = currentMediaItemIndex,
                )
                listener?.onQueueChanged(
                    mediaItems = getQueueSnapshot(),
                    currentMediaItemIndex = currentMediaItemIndex,
                )
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                super.onTimelineChanged(timeline, reason)
                listener?.onQueueChanged(
                    mediaItems = getQueueSnapshot(),
                    currentMediaItemIndex = requireController().currentMediaItemIndex,
                )
            }
        })
    }

    override fun <T : MedxMediaSessionService> initialize(
        listener: IMedxMediaSessionListener,
        clazz: Class<T>,
    ) {
        this.listener = listener
        sessionToken = SessionToken(context, ComponentName(context, clazz))
        val mediaControllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

        mediaControllerFuture.addListener({
            mediaController = mediaControllerFuture.get()
            startListenPlayer()
            listener.onMediaControllerReady()
            if (requireController().isPlaying) {
                listener.onIsPlayingChanged(requireController().isPlaying)
                listener.onDurationChanged(requireController().duration)
                listener.onPositionChanged(requireController().currentPosition)
                listener.onPlayerStateChanged(
                    MedxPlayerStateMapper.fromPlaybackState(
                        requireController().playbackState
                    )
                )
                listener.onCurrentMediaItemChanged(
                    requireController().currentMediaItem,
                    requireController().currentMediaItemIndex
                )
                listener.onQueueChanged(
                    getQueueSnapshot(),
                    requireController().currentMediaItemIndex
                )
                startListenPosition()
            }
        }, MoreExecutors.directExecutor())
    }

    @UnstableApi
    override fun setMediaSources(mediaSources: List<MediaSource>) =
        requireController().setMediaItems(mediaSources.map { mediaSource -> mediaSource.mediaItem })

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) =
        requireController().addMediaItems(mediaSources.map { mediaSource -> mediaSource.mediaItem })

    override fun setMediaItems(mediaItems: List<MediaItem>) =
        requireController().setMediaItems(mediaItems)

    override fun addMediaItems(mediaItems: List<MediaItem>) =
        requireController().addMediaItems(mediaItems)

    override fun prepare(playWhenReady: Boolean) {
        requireController().playWhenReady = playWhenReady
        requireController().prepare()

        if (playWhenReady) {
            startListenPosition()
        } else {
            stopListenPosition()
        }
    }

    override fun play() {
        requireController().play()
        startListenPosition()
    }

    override fun pause() {
        requireController().pause()
        stopListenPosition()
    }

    override fun stop() {
        requireController().stop()
        stopListenPosition()
        listener?.onIsPlayingChanged(false)
        seekTo(0)
    }

    override fun seekTo(positionMs: Long) {
        listener?.onPositionChanged(positionMs)
        requireController().seekTo(positionMs)
    }

    override fun seekTo(mediaItemIndex: Int, positionMs: Long) {
        listener?.onPositionChanged(positionMs)
        requireController().seekTo(mediaItemIndex, positionMs)
    }

    override fun hasNextMediaItem(): Boolean = requireController().hasNextMediaItem()

    override fun seekToNextMediaItem() = requireController().seekToNextMediaItem()

    override fun hasPreviousMediaItem(): Boolean = requireController().hasPreviousMediaItem()

    override fun seekToPreviousMediaItem() = requireController().seekToPreviousMediaItem()

    override fun release() {
        if (!::mediaController.isInitialized) return
        stop()
        requireController().release()
    }

    private fun getQueueSnapshot(): List<MediaItem> {
        val controller = requireController()
        val results = arrayListOf<MediaItem>()
        for (index in 0 until controller.mediaItemCount) {
            results.add(controller.getMediaItemAt(index))
        }
        return results
    }

    private fun resolveUniqueIdentifier(
        mediaItem: MediaItem?,
        mediaItemIndex: Int,
    ): String {
        if (mediaItem == null) return "item-$mediaItemIndex"
        if (mediaItem.mediaId.isNotBlank()) return mediaItem.mediaId
        mediaItem.localConfiguration?.uri?.toString()?.let { uri ->
            if (uri.isNotBlank()) return uri
        }
        mediaItem.mediaMetadata.title?.toString()?.let { title ->
            if (title.isNotBlank()) return "${title}-$mediaItemIndex"
        }
        return "item-$mediaItemIndex"
    }

    private fun requireController(): MediaController {
        if (!::mediaController.isInitialized) throw MedxErrorConstant.MEDIA_CONTROLLER_NOT_INITIALIZED
        return mediaController
    }
}