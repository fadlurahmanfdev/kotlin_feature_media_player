package com.fadlurahmanfdev.medx_player.api

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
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

    private var listener: IMedxMediaSessionListener? = null

    private lateinit var sessionToken: SessionToken
    private lateinit var mediaController: MediaController

    private val positionDispatcher =
        MedxPositionUpdateDispatcher(intervalMs = POSITION_UPDATE_INTERVAL_MS) {
            listener?.onPositionChanged(position)
        }

    private fun startListenPosition() {
        positionDispatcher.start()
    }

    private fun stopListenPosition() {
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
            listener.onReady()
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

    private fun requireController(): MediaController {
        if (!::mediaController.isInitialized) throw MedxErrorConstant.MEDIA_CONTROLLER_NOT_INITIALIZED
        return mediaController
    }
}